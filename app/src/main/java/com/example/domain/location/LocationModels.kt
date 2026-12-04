package com.example.domain.location

enum class SavedAddressLabel(val displayName: String) {
    HOME("Home"),
    WORK("Work"),
    OTHER("Saved"),
}

data class GeoPointData(
    val latitude: Double,
    val longitude: Double,
)

data class LocationPlace(
    val id: String,
    val name: String,
    val addressLine: String,
    val city: String,
    val state: String,
    val pinCode: String = "",
    val point: GeoPointData,
    val savedLabel: SavedAddressLabel? = null,
    val isFavourite: Boolean = false,
) {
    val shortTitle: String
        get() = name.ifBlank { city.ifBlank { addressLine } }

    val formattedSubtitle: String
        get() = buildList {
            if (addressLine.isNotBlank() && !addressLine.equals(name, ignoreCase = true)) {
                add(addressLine)
            }
            if (city.isNotBlank() && !addressLine.contains(city, ignoreCase = true)) {
                add(city)
            }
            if (state.isNotBlank() && !addressLine.contains(state, ignoreCase = true)) {
                add(state)
            }
            if (pinCode.isNotBlank() && !addressLine.contains(pinCode)) {
                add(pinCode)
            }
        }.joinToString(", ")

    val compactCityState: String
        get() = listOf(city, state).filter { it.isNotBlank() }.distinct().joinToString(", ")
}

enum class RouteDistanceSource {
    OSRM_LIVE_ROAD,
    OFFLINE_HIGHWAY_ESTIMATE,
}

data class RoadRoutePreview(
    val waypoints: List<GeoPointData>,
    val roadDistanceKm: Double,
    val estimatedDurationMinutes: Int,
    val polylinePoints: List<GeoPointData>,
    val source: RouteDistanceSource,
    val isInterstate: Boolean,
) {
    val formattedDistance: String
        get() = if (roadDistanceKm >= 100.0) {
            "${roadDistanceKm.toInt()} km"
        } else {
            String.format(java.util.Locale.US, "%.1f km", roadDistanceKm)
        }

    val formattedDuration: String
        get() {
            val hours = estimatedDurationMinutes / 60
            val mins = estimatedDurationMinutes % 60
            return when {
                hours > 0 && mins > 0 -> "${hours}h ${mins}m"
                hours > 0 -> "${hours}h"
                else -> "${mins.coerceAtLeast(1)} min"
            }
        }
}

data class PopularIndiaCorridor(
    val id: String,
    val title: String,
    val origin: LocationPlace,
    val destination: LocationPlace,
)

enum class HomeServiceCategory(
    val id: String,
    val targetStage: Int,
) {
    BOOK_A_RIDE("book_a_ride", 3),
    SEND_A_PARCEL("send_a_parcel", 4),
    GOODS_TRANSPORTATION("goods_transportation", 5),
    HOUSE_SHIFTING("house_shifting", 6),
    OFFERS("offers", 9),
    REWARDS("rewards", 9),
}
