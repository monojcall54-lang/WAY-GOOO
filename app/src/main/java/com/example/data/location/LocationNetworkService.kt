package com.example.data.location

import android.content.Context
import android.location.Geocoder
import com.example.domain.location.GeoPointData
import com.example.domain.location.LocationPlace
import com.example.domain.location.RoadRoutePreview
import com.example.domain.location.RouteDistanceSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Free, zero-API-key India geocoding & road routing service backed by:
 * - OpenStreetMap Nominatim (restricted to countrycodes=in) for city, state, street, area & PIN search.
 * - OSRM Public Driving Router for real road distance, road duration & highway polyline preview.
 * Falls back transparently to local India directory & highway-factor estimate when offline.
 */
class LocationNetworkService(
    private val context: Context? = null,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build(),
) {

    companion object {
        private const val USER_AGENT = "WayGooo-Android/1.0 (India Mobility Super-App)"
        private const val INDIA_ROAD_WINDING_FACTOR = 1.28
        private const val AVERAGE_HIGHWAY_KMH = 48.0
        private const val AVERAGE_CITY_KMH = 26.0
    }

    suspend fun searchIndiaPlaces(query: String): List<LocationPlace> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val localMatches = IndiaLocationsCatalog.searchLocal(trimmed)
        if (trimmed.length < 2) return@withContext localMatches

        val remoteMatches = runCatching { fetchNominatimSearch(trimmed) }.getOrDefault(emptyList())
        if (remoteMatches.isEmpty()) return@withContext localMatches

        // Merge local instant matches + live Nominatim street/area/PIN matches without duplicates
        val merged = LinkedHashMap<String, LocationPlace>()
        localMatches.take(4).forEach { place ->
            merged["${place.name.lowercase()}_${place.city.lowercase()}"] = place
        }
        remoteMatches.forEach { place ->
            val key = "${place.name.lowercase()}_${place.city.lowercase()}"
            if (!merged.containsKey(key)) {
                merged[key] = place
            }
        }
        merged.values.take(12)
    }

    suspend fun reverseGeocode(lat: Double, lon: Double): LocationPlace = withContext(Dispatchers.IO) {
        // 1. Try OpenStreetMap Nominatim reverse geocoding
        val remote = runCatching { fetchNominatimReverse(lat, lon) }.getOrNull()
        if (remote != null) return@withContext remote

        // 2. Try Android platform Geocoder if context is present
        val androidGeocoded = runCatching { reverseWithAndroidGeocoder(lat, lon) }.getOrNull()
        if (androidGeocoded != null) return@withContext androidGeocoded

        // 3. Offline fallback referencing nearest Indian hub + exact pinned coordinates
        val nearest = IndiaLocationsCatalog.nearestLocalHub(lat, lon)
        LocationPlace(
            id = "pin_${String.format(Locale.US, "%.5f_%.5f", lat, lon)}",
            name = "Pinned near ${nearest.city}",
            addressLine = "Lat ${String.format(Locale.US, "%.4f", lat)}, Lon ${String.format(Locale.US, "%.4f", lon)}",
            city = nearest.city,
            state = nearest.state,
            pinCode = nearest.pinCode,
            point = GeoPointData(lat, lon),
        )
    }

    suspend fun fetchRoadRoute(
        waypoints: List<GeoPointData>,
        isInterstate: Boolean,
    ): RoadRoutePreview = withContext(Dispatchers.IO) {
        require(waypoints.size >= 2) { "At least pickup and destination waypoints are required." }

        val liveRoute = runCatching { fetchOsrmDrivingRoute(waypoints, isInterstate) }.getOrNull()
        if (liveRoute != null) return@withContext liveRoute

        buildOfflineRoadEstimate(waypoints, isInterstate)
    }

    private fun fetchNominatimSearch(query: String): List<LocationPlace> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://nominatim.openstreetmap.org/search" +
            "?format=jsonv2&countrycodes=in&addressdetails=1&limit=8&q=$encoded"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-IN,en")
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            return parseNominatimArray(body)
        }
    }

    private fun fetchNominatimReverse(lat: Double, lon: Double): LocationPlace? {
        val url = String.format(
            Locale.US,
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&addressdetails=1&lat=%.6f&lon=%.6f",
            lat,
            lon,
        )
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "en-IN,en")
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return null
            return parseNominatimObject(JSONObject(body), fallbackLat = lat, fallbackLon = lon)
        }
    }

    private fun fetchOsrmDrivingRoute(
        waypoints: List<GeoPointData>,
        isInterstate: Boolean,
    ): RoadRoutePreview? {
        val coordsParam = waypoints.joinToString(";") { point ->
            String.format(Locale.US, "%.6f,%.6f", point.longitude, point.latitude)
        }
        val url = "https://router.project-osrm.org/route/v1/driving/$coordsParam" +
            "?overview=simplified&geometries=geojson&steps=false"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return null
            return parseOsrmRouteJson(body, waypoints, isInterstate)
        }
    }

    internal fun parseNominatimArray(jsonText: String): List<LocationPlace> {
        val array = JSONArray(jsonText)
        val results = mutableListOf<LocationPlace>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val parsed = parseNominatimObject(item)
            if (parsed != null) results.add(parsed)
        }
        return results
    }

    internal fun parseNominatimObject(
        obj: JSONObject,
        fallbackLat: Double? = null,
        fallbackLon: Double? = null,
    ): LocationPlace? {
        val lat = obj.optString("lat").toDoubleOrNull() ?: fallbackLat ?: return null
        val lon = obj.optString("lon").toDoubleOrNull() ?: fallbackLon ?: return null
        val address = obj.optJSONObject("address")
        val displayName = obj.optString("display_name")

        val road = address?.optString("road").orEmpty()
        val suburb = address?.optString("suburb").orEmpty()
            .ifBlank { address?.optString("neighbourhood").orEmpty() }
            .ifBlank { address?.optString("city_district").orEmpty() }
        val city = address?.optString("city").orEmpty()
            .ifBlank { address?.optString("town").orEmpty() }
            .ifBlank { address?.optString("village").orEmpty() }
            .ifBlank { address?.optString("state_district").orEmpty() }
        val state = address?.optString("state").orEmpty()
        val pinCode = address?.optString("postcode").orEmpty()

        val rawName = obj.optString("name").ifBlank {
            listOf(road, suburb, city).firstOrNull { it.isNotBlank() }
                ?: displayName.substringBefore(",").trim()
        }
        val cleanAddress = listOf(road, suburb).filter { it.isNotBlank() }.distinct().joinToString(", ")
            .ifBlank { displayName.split(",").take(2).joinToString(", ").trim() }

        return LocationPlace(
            id = "osm_${obj.optString("place_id", "${lat}_${lon}")}",
            name = rawName.ifBlank { "Selected Location" },
            addressLine = cleanAddress,
            city = city,
            state = state,
            pinCode = pinCode,
            point = GeoPointData(lat, lon),
        )
    }

    internal fun parseOsrmRouteJson(
        jsonText: String,
        waypoints: List<GeoPointData>,
        isInterstate: Boolean,
    ): RoadRoutePreview? {
        val root = JSONObject(jsonText)
        if (root.optString("code") != "Ok") return null
        val routes = root.optJSONArray("routes") ?: return null
        if (routes.length() == 0) return null
        val route = routes.getJSONObject(0)

        val distanceMeters = route.optDouble("distance", -1.0)
        val durationSeconds = route.optDouble("duration", -1.0)
        if (distanceMeters <= 0.0 || durationSeconds <= 0.0) return null

        val polyline = mutableListOf<GeoPointData>()
        val coords = route.optJSONObject("geometry")?.optJSONArray("coordinates")
        if (coords != null) {
            for (i in 0 until coords.length()) {
                val pair = coords.optJSONArray(i) ?: continue
                if (pair.length() >= 2) {
                    polyline.add(GeoPointData(latitude = pair.getDouble(1), longitude = pair.getDouble(0)))
                }
            }
        }

        return RoadRoutePreview(
            waypoints = waypoints,
            roadDistanceKm = (distanceMeters / 1000.0).coerceAtLeast(0.1),
            estimatedDurationMinutes = (durationSeconds / 60.0).roundToInt().coerceAtLeast(1),
            polylinePoints = if (polyline.size >= 2) polyline else waypoints,
            source = RouteDistanceSource.OSRM_LIVE_ROAD,
            isInterstate = isInterstate,
        )
    }

    internal fun buildOfflineRoadEstimate(
        waypoints: List<GeoPointData>,
        isInterstate: Boolean,
    ): RoadRoutePreview {
        var totalStraightKm = 0.0
        for (i in 0 until waypoints.lastIndex) {
            totalStraightKm += haversineKm(waypoints[i], waypoints[i + 1])
        }
        val estimatedRoadKm = (totalStraightKm * INDIA_ROAD_WINDING_FACTOR).coerceAtLeast(0.5)
        val avgSpeed = if (estimatedRoadKm > 60.0) AVERAGE_HIGHWAY_KMH else AVERAGE_CITY_KMH
        val estimatedMinutes = ((estimatedRoadKm / avgSpeed) * 60.0).roundToInt().coerceAtLeast(3)

        return RoadRoutePreview(
            waypoints = waypoints,
            roadDistanceKm = estimatedRoadKm,
            estimatedDurationMinutes = estimatedMinutes,
            polylinePoints = waypoints,
            source = RouteDistanceSource.OFFLINE_HIGHWAY_ESTIMATE,
            isInterstate = isInterstate,
        )
    }

    @Suppress("DEPRECATION")
    private fun reverseWithAndroidGeocoder(lat: Double, lon: Double): LocationPlace? {
        val appContext = context ?: return null
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale("en", "IN"))
        val addresses = geocoder.getFromLocation(lat, lon, 1) ?: return null
        val addr = addresses.firstOrNull() ?: return null
        val title = addr.featureName?.takeIf { it.length > 2 }
            ?: addr.subLocality
            ?: addr.thoroughfare
            ?: addr.locality
            ?: "Pinned Location"
        val line = listOfNotNull(addr.thoroughfare, addr.subLocality)
            .distinct()
            .joinToString(", ")
            .ifBlank { addr.getAddressLine(0).orEmpty() }
        return LocationPlace(
            id = "geo_${String.format(Locale.US, "%.5f_%.5f", lat, lon)}",
            name = title,
            addressLine = line,
            city = addr.locality ?: addr.subAdminArea.orEmpty(),
            state = addr.adminArea.orEmpty(),
            pinCode = addr.postalCode.orEmpty(),
            point = GeoPointData(lat, lon),
        )
    }

    internal fun haversineKm(a: GeoPointData, b: GeoPointData): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val sinDLat = sin(dLat / 2.0)
        val sinDLon = sin(dLon / 2.0)
        val h = sinDLat * sinDLat + cos(lat1) * cos(lat2) * sinDLon * sinDLon
        return 2.0 * earthRadiusKm * atan2(sqrt(h), sqrt(1.0 - h))
    }
}
