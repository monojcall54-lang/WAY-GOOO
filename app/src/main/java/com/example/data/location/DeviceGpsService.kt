package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.domain.location.GeoPointData
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed interface GpsFetchResult {
    data class Success(val point: GeoPointData) : GpsFetchResult
    data object PermissionDenied : GpsFetchResult
    data class Unavailable(val reason: String) : GpsFetchResult
}

class DeviceGpsService(private val context: Context) {

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): GpsFetchResult {
        if (!hasLocationPermission()) return GpsFetchResult.PermissionDenied

        val fresh = requestFreshFix()
        if (fresh != null) return GpsFetchResult.Success(fresh)

        val cached = requestLastKnownFix()
        if (cached != null) return GpsFetchResult.Success(cached)

        return GpsFetchResult.Unavailable(
            "GPS signal unavailable right now. Drag the map pin or search your pickup location.",
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshFix(): GeoPointData? =
        suspendCancellableCoroutine { continuation ->
            val cts = CancellationTokenSource()
            continuation.invokeOnCancellation { cts.cancel() }

            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { location ->
                    if (continuation.isActive) {
                        val point = location?.let { GeoPointData(it.latitude, it.longitude) }
                        continuation.resume(point)
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(null)
                }
        }

    @SuppressLint("MissingPermission")
    private suspend fun requestLastKnownFix(): GeoPointData? =
        suspendCancellableCoroutine { continuation ->
            fusedClient.lastLocation
                .addOnSuccessListener { location ->
                    if (continuation.isActive) {
                        val point = location?.let { GeoPointData(it.latitude, it.longitude) }
                        continuation.resume(point)
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(null)
                }
        }
}
