package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.example.data.prayer.CityCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

sealed interface DeviceLocationResult {
    data class Success(
        val name: String,
        val country: String,
        val latitude: Double,
        val longitude: Double,
        val timeZoneId: String
    ) : DeviceLocationResult

    data object PermissionDenied : DeviceLocationResult

    data class Unavailable(val reason: String) : DeviceLocationResult
}

object DeviceLocationResolver {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    suspend fun resolveCurrentLocation(context: Context): DeviceLocationResult {
        if (!hasLocationPermission(context)) {
            return DeviceLocationResult.PermissionDenied
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return DeviceLocationResult.Unavailable("Location service is unavailable on this device.")

        val location = fetchBestLocation(context, locationManager)
            ?: return DeviceLocationResult.Unavailable(
                "Unable to get GPS coordinates right now. Choose a city or enter coordinates manually."
            )

        val (cityName, countryName, timeZoneId) = reverseGeocodeOrFallback(
            context = context,
            latitude = location.latitude,
            longitude = location.longitude
        )

        return DeviceLocationResult.Success(
            name = cityName,
            country = countryName,
            latitude = location.latitude,
            longitude = location.longitude,
            timeZoneId = timeZoneId
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchBestLocation(
        context: Context,
        locationManager: LocationManager
    ): Location? {
        val lastKnown = getBestLastKnownLocation(locationManager)
        val isRecentLastKnown = lastKnown != null &&
            (System.currentTimeMillis() - lastKnown.time) in 0L..(10 * 60 * 1000L)
        if (isRecentLastKnown) {
            return lastKnown
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val providers = buildList {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    isProviderAvailable(locationManager, LocationManager.FUSED_PROVIDER)
                ) {
                    add(LocationManager.FUSED_PROVIDER)
                }
                if (isProviderAvailable(locationManager, LocationManager.NETWORK_PROVIDER)) {
                    add(LocationManager.NETWORK_PROVIDER)
                }
                if (isProviderAvailable(locationManager, LocationManager.GPS_PROVIDER)) {
                    add(LocationManager.GPS_PROVIDER)
                }
            }

            for (provider in providers) {
                val fresh = withTimeoutOrNull(3500L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        val signal = CancellationSignal()
                        cont.invokeOnCancellation { signal.cancel() }
                        try {
                            locationManager.getCurrentLocation(
                                provider,
                                signal,
                                ContextCompat.getMainExecutor(context)
                            ) { loc ->
                                if (cont.isActive) cont.resume(loc)
                            }
                        } catch (_: Throwable) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
                if (fresh != null) {
                    return fresh
                }
            }
        }

        return lastKnown ?: getBestLastKnownLocation(locationManager)
    }

    private fun isProviderAvailable(locationManager: LocationManager, provider: String): Boolean {
        return try {
            locationManager.allProviders.contains(provider) && locationManager.isProviderEnabled(provider)
        } catch (_: Throwable) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(locationManager: LocationManager): Location? {
        val candidates = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: Throwable) {
                null
            }
        }
        return candidates.maxByOrNull { it.time }
    }

    private suspend fun reverseGeocodeOrFallback(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val deviceTzId = TimeZone.getDefault().id
        val (nearestCity, distanceKm) = CityCatalog.findNearestCity(latitude, longitude)

        val geocodedAddress: Address? = if (Geocoder.isPresent()) {
            try {
                val geocoder = Geocoder(context, Locale.ENGLISH)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(2500L) {
                        suspendCancellableCoroutine { cont ->
                            try {
                                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }
                            } catch (_: Throwable) {
                                if (cont.isActive) cont.resume(null)
                            }
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }

        val geocodedCity = geocodedAddress?.let { addr ->
            addr.locality
                ?.takeIf { it.isNotBlank() }
                ?: addr.subAdminArea?.takeIf { it.isNotBlank() }
                ?: addr.adminArea?.takeIf { it.isNotBlank() }
        }
        val geocodedCountry = geocodedAddress?.countryName?.takeIf { it.isNotBlank() }

        when {
            !geocodedCity.isNullOrBlank() -> {
                Triple(
                    geocodedCity,
                    geocodedCountry ?: nearestCity.country,
                    deviceTzId
                )
            }
            distanceKm <= 60.0 -> {
                Triple(nearestCity.name, nearestCity.country, deviceTzId)
            }
            else -> {
                val coordsLabel = String.format(Locale.ENGLISH, "%.2f°, %.2f°", latitude, longitude)
                Triple("Current Location", coordsLabel, deviceTzId)
            }
        }
    }
}
