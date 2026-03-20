package com.watermarkcamera.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.watermarkcamera.data.model.LocationState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class LocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) {
    private val _locationState = MutableStateFlow<LocationState>(LocationState.Loading)
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    suspend fun refreshLocation() {
        if (!hasLocationPermission()) {
            _locationState.value = LocationState.Unavailable
            return
        }
        _locationState.value = LocationState.Loading
        try {
            val location = getCurrentLocation()
            if (location != null) {
                val address = reverseGeocode(location.first, location.second)
                _locationState.value = LocationState.Success(
                    lat = location.first,
                    lng = location.second,
                    address = address
                )
            } else {
                _locationState.value = LocationState.Error("无法获取位置")
            }
        } catch (e: Exception) {
            _locationState.value = LocationState.Error(e.message ?: "位置获取失败")
        }
    }

    private suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return suspendCancellableCoroutine { cont ->
            try {
                val cts = CancellationTokenSource()
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cts.token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        cont.resume(Pair(location.latitude, location.longitude))
                    } else {
                        // Fallback to lastLocation only if getCurrentLocation returns null
                        fusedLocationClient.lastLocation
                            .addOnSuccessListener { lastLoc ->
                                if (lastLoc != null) {
                                    cont.resume(Pair(lastLoc.latitude, lastLoc.longitude))
                                } else {
                                    cont.resume(null)
                                }
                            }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }.addOnFailureListener {
                    cont.resume(null)
                }
                cont.invokeOnCancellation { cts.cancel() }
            } catch (e: SecurityException) {
                cont.resume(null)
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(lat: Double, lng: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lng, 1) { addresses ->
                            cont.resume(addresses.firstOrNull()?.let { addr ->
                                buildString {
                                    addr.locality?.let { append(it) }
                                    addr.subLocality?.let { append(" $it") }
                                    addr.thoroughfare?.let { append(" $it") }
                                }.ifEmpty { "${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)}" }
                            })
                        }
                    }
                } else {
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    addresses?.firstOrNull()?.let { addr ->
                        buildString {
                            addr.locality?.let { append(it) }
                            addr.subLocality?.let { append(" $it") }
                            addr.thoroughfare?.let { append(" $it") }
                        }.ifEmpty { "${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)}" }
                    }
                }
            } catch (e: Exception) {
                "${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)}"
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
