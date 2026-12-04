package com.example

import com.example.data.location.IndiaLocationsCatalog
import com.example.data.location.LocationNetworkService
import com.example.domain.location.GeoPointData
import com.example.domain.location.RouteDistanceSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StageTwoLocationAndRoutingUnitTest {

    private val networkService = LocationNetworkService()

    @Test
    fun `india catalog covers all 28 states and 8 union territories`() {
        val distinctStatesAndUts = IndiaLocationsCatalog.allIndiaPlaces
            .map { it.state }
            .filter { it.isNotBlank() }
            .toSet()

        assertEquals(36, distinctStatesAndUts.size)
        assertTrue(distinctStatesAndUts.contains("Karnataka"))
        assertTrue(distinctStatesAndUts.contains("Andhra Pradesh"))
        assertTrue(distinctStatesAndUts.contains("Telangana"))
        assertTrue(distinctStatesAndUts.contains("Ladakh"))
        assertTrue(distinctStatesAndUts.contains("Puducherry"))
    }

    @Test
    fun `india catalog matches city state and pincode queries`() {
        val pinMatch = IndiaLocationsCatalog.searchLocal("520010")
        assertTrue(pinMatch.any { it.city == "Vijayawada" })

        val stateMatch = IndiaLocationsCatalog.searchLocal("Kerala")
        assertTrue(stateMatch.any { it.city == "Kochi" })

        val areaMatch = IndiaLocationsCatalog.searchLocal("Koramangala")
        assertTrue(areaMatch.any { it.pinCode == "560034" })
    }

    @Test
    fun `popular corridors include all seven India benchmark routes`() {
        val titles = IndiaLocationsCatalog.popularCorridors.map { it.title }
        assertEquals(7, titles.size)
        assertTrue(titles.contains("Bengaluru → Vijayawada"))
        assertTrue(titles.contains("Bengaluru → Hyderabad"))
        assertTrue(titles.contains("Bengaluru → Chennai"))
        assertTrue(titles.contains("Bengaluru → Mumbai"))
        assertTrue(titles.contains("Bengaluru → Delhi"))
        assertTrue(titles.contains("Hyderabad → Kolkata"))
        assertTrue(titles.contains("Chennai → Pune"))
    }

    @Test
    fun `nominatim json array parser extracts indian address and pincode`() {
        val sampleJson = """
            [
              {
                "place_id": "99123",
                "lat": "16.5062",
                "lon": "80.6480",
                "name": "MG Road",
                "display_name": "MG Road, Labbipet, Vijayawada, Andhra Pradesh, 520010, India",
                "address": {
                  "road": "MG Road",
                  "suburb": "Labbipet",
                  "city": "Vijayawada",
                  "state": "Andhra Pradesh",
                  "postcode": "520010"
                }
              }
            ]
        """.trimIndent()

        val parsed = networkService.parseNominatimArray(sampleJson)
        assertEquals(1, parsed.size)
        val place = parsed.first()
        assertEquals("MG Road", place.name)
        assertEquals("Vijayawada", place.city)
        assertEquals("Andhra Pradesh", place.state)
        assertEquals("520010", place.pinCode)
        assertEquals(16.5062, place.point.latitude, 0.0001)
    }

    @Test
    fun `osrm json parser returns road distance duration and geojson polyline`() {
        val sampleOsrm = """
            {
              "code": "Ok",
              "routes": [
                {
                  "distance": 661800.0,
                  "duration": 38400.0,
                  "geometry": {
                    "type": "LineString",
                    "coordinates": [
                      [77.6066, 12.9756],
                      [78.4867, 15.8281],
                      [80.6566, 16.4971]
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val waypoints = listOf(GeoPointData(12.9756, 77.6066), GeoPointData(16.4971, 80.6566))
        val preview = networkService.parseOsrmRouteJson(sampleOsrm, waypoints, isInterstate = true)
        assertNotNull(preview)
        assertEquals(RouteDistanceSource.OSRM_LIVE_ROAD, preview!!.source)
        assertEquals(661.8, preview.roadDistanceKm, 0.1)
        assertEquals(640, preview.estimatedDurationMinutes)
        assertEquals(3, preview.polylinePoints.size)
        assertTrue(preview.isInterstate)
    }

    @Test
    fun `offline highway fallback exceeds straight line haversine distance`() {
        val blr = GeoPointData(12.9756, 77.6066)
        val vja = GeoPointData(16.4971, 80.6566)
        val straightKm = networkService.haversineKm(blr, vja)
        val estimate = networkService.buildOfflineRoadEstimate(listOf(blr, vja), isInterstate = true)

        assertEquals(RouteDistanceSource.OFFLINE_HIGHWAY_ESTIMATE, estimate.source)
        assertTrue(estimate.roadDistanceKm > straightKm * 1.2)
        assertTrue(estimate.estimatedDurationMinutes > 300)
    }
}
