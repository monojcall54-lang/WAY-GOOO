package com.example.data.location

import com.example.domain.location.GeoPointData
import com.example.domain.location.LocationPlace
import com.example.domain.location.PopularIndiaCorridor
import com.example.domain.location.RoadRoutePreview
import com.example.domain.location.SavedAddressLabel
import kotlinx.coroutines.flow.Flow

class LocationRepository(
    private val networkService: LocationNetworkService,
    private val gpsService: DeviceGpsService,
    private val savedLocationsStore: SavedLocationsStore,
) {
    val savedLocationsFlow: Flow<SavedLocationsSnapshot> = savedLocationsStore.snapshotFlow

    val popularCorridors: List<PopularIndiaCorridor> = IndiaLocationsCatalog.popularCorridors

    fun hasLocationPermission(): Boolean = gpsService.hasLocationPermission()

    fun defaultIndiaPickup(): LocationPlace = IndiaLocationsCatalog.defaultBengaluruHub

    suspend fun searchIndia(query: String): List<LocationPlace> =
        networkService.searchIndiaPlaces(query)

    suspend fun reverseGeocode(point: GeoPointData): LocationPlace =
        networkService.reverseGeocode(point.latitude, point.longitude)

    suspend fun detectCurrentGpsLocation(): Pair<GpsFetchResult, LocationPlace?> {
        return when (val gps = gpsService.fetchCurrentLocation()) {
            is GpsFetchResult.Success -> {
                val place = networkService.reverseGeocode(gps.point.latitude, gps.point.longitude)
                gps to place
            }
            else -> gps to null
        }
    }

    suspend fun computeRoadRoute(
        pickup: LocationPlace,
        stops: List<LocationPlace>,
        destination: LocationPlace,
    ): RoadRoutePreview {
        val waypoints = buildList {
            add(pickup.point)
            stops.forEach { add(it.point) }
            add(destination.point)
        }
        val isInterstate = pickup.state.isNotBlank() &&
            destination.state.isNotBlank() &&
            !pickup.state.equals(destination.state, ignoreCase = true)
        return networkService.fetchRoadRoute(waypoints = waypoints, isInterstate = isInterstate)
    }

    suspend fun recordRecentSearch(place: LocationPlace) =
        savedLocationsStore.addRecentSearch(place)

    suspend fun saveAddress(place: LocationPlace, label: SavedAddressLabel) =
        savedLocationsStore.saveLabeledAddress(place, label)

    suspend fun removeSavedAddress(label: SavedAddressLabel) =
        savedLocationsStore.removeSavedAddress(label)

    suspend fun toggleFavourite(place: LocationPlace) =
        savedLocationsStore.toggleFavourite(place)
}
