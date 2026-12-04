package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.GpsFetchResult
import com.example.data.location.LocationRepository
import com.example.data.location.SavedLocationsSnapshot
import com.example.domain.location.GeoPointData
import com.example.domain.location.HomeServiceCategory
import com.example.domain.location.LocationPlace
import com.example.domain.location.PopularIndiaCorridor
import com.example.domain.location.RoadRoutePreview
import com.example.domain.location.SavedAddressLabel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SearchTarget {
    data object Pickup : SearchTarget
    data object Destination : SearchTarget
    data object AddStop : SearchTarget
    data class ReplaceStop(val index: Int) : SearchTarget
    data class SaveLabeledAddress(val label: SavedAddressLabel) : SearchTarget
}

enum class MainNavTab {
    HOME,
    BOOKINGS,
    OFFERS,
    REWARDS,
    PROFILE,
}

data class HomeUiState(
    val selectedTab: MainNavTab = MainNavTab.HOME,
    val pickupLocation: LocationPlace,
    val isPickupConfirmed: Boolean = false,
    val stops: List<LocationPlace> = emptyList(),
    val destinationLocation: LocationPlace? = null,
    val routePreview: RoadRoutePreview? = null,
    val isCalculatingRoute: Boolean = false,
    val isLocatingGps: Boolean = false,
    val isReverseGeocodingPin: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val gpsStatusMessage: String? = null,
    val isMapExpanded: Boolean = false,
    val isPickupPinDragActive: Boolean = true,
    val cameraCenterTarget: GeoPointData? = null,
    val cameraMoveSequence: Int = 0,
    val activeSearchTarget: SearchTarget? = null,
    val searchQuery: String = "",
    val searchResults: List<LocationPlace> = emptyList(),
    val isSearching: Boolean = false,
    val savedLocations: SavedLocationsSnapshot = SavedLocationsSnapshot(),
    val popularCorridors: List<PopularIndiaCorridor> = emptyList(),
    val showManualAddressSheet: Boolean = false,
    val showNotificationsSheet: Boolean = false,
    val selectedServicePreview: HomeServiceCategory? = null,
) {
    val canAddMoreStops: Boolean
        get() = stops.size < 3
}

class HomeViewModel(
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val defaultPickup = locationRepository.defaultIndiaPickup()

    private val _uiState = MutableStateFlow(
        HomeUiState(
            pickupLocation = defaultPickup,
            hasLocationPermission = locationRepository.hasLocationPermission(),
            cameraCenterTarget = defaultPickup.point,
            cameraMoveSequence = 1,
            popularCorridors = locationRepository.popularCorridors,
        ),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var pinReverseJob: Job? = null
    private var routeJob: Job? = null

    init {
        viewModelScope.launch {
            locationRepository.savedLocationsFlow.collect { snapshot ->
                _uiState.update { it.copy(savedLocations = snapshot) }
            }
        }
        viewModelScope.launch {
            val initialResults = locationRepository.searchIndia("")
            _uiState.update { it.copy(searchResults = initialResults) }
        }
    }

    fun selectTab(tab: MainNavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                hasLocationPermission = granted,
                gpsStatusMessage = if (!granted) {
                    "Location permission not granted. You can drag the map pin or search anywhere in India."
                } else {
                    null
                },
            )
        }
        if (granted) {
            fetchCurrentGpsForPickup()
        }
    }

    fun fetchCurrentGpsForPickup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, gpsStatusMessage = null) }
            val (result, resolvedPlace) = locationRepository.detectCurrentGpsLocation()
            when (result) {
                is GpsFetchResult.Success -> {
                    val place = resolvedPlace ?: _uiState.value.pickupLocation.copy(point = result.point)
                    _uiState.update { state ->
                        state.copy(
                            isLocatingGps = false,
                            hasLocationPermission = true,
                            pickupLocation = place,
                            isPickupConfirmed = false,
                            cameraCenterTarget = place.point,
                            cameraMoveSequence = state.cameraMoveSequence + 1,
                            gpsStatusMessage = null,
                        )
                    }
                    recalculateRouteIfReady()
                }
                GpsFetchResult.PermissionDenied -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            hasLocationPermission = false,
                            gpsStatusMessage = "Allow location access to detect your GPS pickup point.",
                        )
                    }
                }
                is GpsFetchResult.Unavailable -> {
                    _uiState.update {
                        it.copy(
                            isLocatingGps = false,
                            gpsStatusMessage = result.reason,
                        )
                    }
                }
            }
        }
    }

    fun onMapDraggedToPickupPoint(point: GeoPointData) {
        val current = _uiState.value
        if (!current.isPickupPinDragActive) return
        pinReverseJob?.cancel()
        pinReverseJob = viewModelScope.launch {
            delay(480L)
            _uiState.update { it.copy(isReverseGeocodingPin = true) }
            val resolved = locationRepository.reverseGeocode(point)
            _uiState.update { state ->
                state.copy(
                    isReverseGeocodingPin = false,
                    pickupLocation = resolved,
                    isPickupConfirmed = false,
                )
            }
            recalculateRouteIfReady()
        }
    }

    fun confirmPickup() {
        _uiState.update {
            it.copy(
                isPickupConfirmed = true,
                isPickupPinDragActive = false,
            )
        }
    }

    fun enablePickupPinDrag() {
        _uiState.update {
            it.copy(
                isPickupConfirmed = false,
                isPickupPinDragActive = true,
                cameraCenterTarget = it.pickupLocation.point,
                cameraMoveSequence = it.cameraMoveSequence + 1,
            )
        }
    }

    fun toggleMapExpanded() {
        _uiState.update { it.copy(isMapExpanded = !it.isMapExpanded) }
    }

    fun openLocationSearch(target: SearchTarget) {
        _uiState.update {
            it.copy(
                activeSearchTarget = target,
                searchQuery = "",
            )
        }
        onSearchQueryChanged("")
    }

    fun closeLocationSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(activeSearchTarget = null, isSearching = false) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, isSearching = true) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (query.trim().length >= 2) {
                delay(320L)
            }
            val matches = locationRepository.searchIndia(query)
            _uiState.update { it.copy(searchResults = matches, isSearching = false) }
        }
    }

    fun selectPlaceForActiveTarget(place: LocationPlace) {
        val target = _uiState.value.activeSearchTarget ?: return
        viewModelScope.launch {
            locationRepository.recordRecentSearch(place)
        }
        when (target) {
            SearchTarget.Pickup -> {
                _uiState.update { state ->
                    state.copy(
                        pickupLocation = place,
                        isPickupConfirmed = true,
                        isPickupPinDragActive = false,
                        activeSearchTarget = null,
                        cameraCenterTarget = place.point,
                        cameraMoveSequence = state.cameraMoveSequence + 1,
                    )
                }
                recalculateRouteIfReady()
            }
            SearchTarget.Destination -> {
                _uiState.update { state ->
                    state.copy(
                        destinationLocation = place,
                        isPickupPinDragActive = false,
                        activeSearchTarget = null,
                    )
                }
                recalculateRouteIfReady()
            }
            SearchTarget.AddStop -> {
                _uiState.update { state ->
                    val updatedStops = (state.stops + place).take(3)
                    state.copy(
                        stops = updatedStops,
                        activeSearchTarget = null,
                    )
                }
                recalculateRouteIfReady()
            }
            is SearchTarget.ReplaceStop -> {
                _uiState.update { state ->
                    val mutable = state.stops.toMutableList()
                    if (target.index in mutable.indices) {
                        mutable[target.index] = place
                    }
                    state.copy(
                        stops = mutable,
                        activeSearchTarget = null,
                    )
                }
                recalculateRouteIfReady()
            }
            is SearchTarget.SaveLabeledAddress -> {
                viewModelScope.launch {
                    locationRepository.saveAddress(place, target.label)
                }
                _uiState.update { it.copy(activeSearchTarget = null) }
            }
        }
    }

    fun selectPopularCorridor(corridor: PopularIndiaCorridor) {
        _uiState.update { state ->
            state.copy(
                pickupLocation = corridor.origin,
                isPickupConfirmed = true,
                isPickupPinDragActive = false,
                stops = emptyList(),
                destinationLocation = corridor.destination,
                activeSearchTarget = null,
            )
        }
        viewModelScope.launch {
            locationRepository.recordRecentSearch(corridor.destination)
        }
        recalculateRouteIfReady()
    }

    fun removeStop(index: Int) {
        _uiState.update { state ->
            val updated = state.stops.filterIndexed { i, _ -> i != index }
            state.copy(stops = updated)
        }
        recalculateRouteIfReady()
    }

    fun clearRoute() {
        routeJob?.cancel()
        _uiState.update { state ->
            state.copy(
                stops = emptyList(),
                destinationLocation = null,
                routePreview = null,
                isCalculatingRoute = false,
                isPickupPinDragActive = true,
                cameraCenterTarget = state.pickupLocation.point,
                cameraMoveSequence = state.cameraMoveSequence + 1,
            )
        }
    }

    fun openManualAddressSheet() {
        _uiState.update { it.copy(showManualAddressSheet = true) }
    }

    fun closeManualAddressSheet() {
        _uiState.update { it.copy(showManualAddressSheet = false) }
    }

    fun saveManualPickupCorrection(
        addressLine: String,
        landmark: String,
        cityState: String,
        pinCode: String,
    ) {
        val current = _uiState.value.pickupLocation
        val cleanLine = addressLine.trim().ifBlank { current.addressLine }
        val fullAddress = listOf(cleanLine, landmark.trim()).filter { it.isNotBlank() }.joinToString(", ")
        val parts = cityState.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val updatedCity = parts.getOrNull(0) ?: current.city
        val updatedState = parts.getOrNull(1) ?: current.state
        val updatedPin = pinCode.filter { it.isDigit() }.take(6).ifBlank { current.pinCode }

        val updatedPickup = current.copy(
            name = cleanLine,
            addressLine = fullAddress,
            city = updatedCity,
            state = updatedState,
            pinCode = updatedPin,
        )
        _uiState.update {
            it.copy(
                pickupLocation = updatedPickup,
                isPickupConfirmed = true,
                isPickupPinDragActive = false,
                showManualAddressSheet = false,
            )
        }
        recalculateRouteIfReady()
    }

    fun toggleFavourite(place: LocationPlace) {
        viewModelScope.launch {
            locationRepository.toggleFavourite(place)
        }
    }

    fun saveAddressLabel(place: LocationPlace, label: SavedAddressLabel) {
        viewModelScope.launch {
            locationRepository.saveAddress(place, label)
        }
    }

    fun removeSavedAddress(label: SavedAddressLabel) {
        viewModelScope.launch {
            locationRepository.removeSavedAddress(label)
        }
    }

    fun openNotificationsSheet() {
        _uiState.update { it.copy(showNotificationsSheet = true) }
    }

    fun closeNotificationsSheet() {
        _uiState.update { it.copy(showNotificationsSheet = false) }
    }

    fun onServiceCategorySelected(category: HomeServiceCategory) {
        when (category) {
            HomeServiceCategory.OFFERS -> selectTab(MainNavTab.OFFERS)
            HomeServiceCategory.REWARDS -> selectTab(MainNavTab.REWARDS)
            else -> _uiState.update { it.copy(selectedServicePreview = category) }
        }
    }

    fun dismissServicePreview() {
        _uiState.update { it.copy(selectedServicePreview = null) }
    }

    private fun recalculateRouteIfReady() {
        val state = _uiState.value
        val dest = state.destinationLocation ?: run {
            _uiState.update { it.copy(routePreview = null, isCalculatingRoute = false) }
            return
        }
        routeJob?.cancel()
        routeJob = viewModelScope.launch {
            _uiState.update { it.copy(isCalculatingRoute = true) }
            val preview = locationRepository.computeRoadRoute(
                pickup = state.pickupLocation,
                stops = state.stops,
                destination = dest,
            )
            _uiState.update { current ->
                current.copy(
                    routePreview = preview,
                    isCalculatingRoute = false,
                    cameraMoveSequence = current.cameraMoveSequence + 1,
                )
            }
        }
    }
}
