package com.example.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.data.model.PrayerLocation
import com.example.data.remote.IslamicLiveServices
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.TimeZone

/**
 * Foreground-only device location helper for accurate prayer times, Qibla direction,
 * and syncing real GPS coordinates to the Muumini Admin Panel when the user is signed in.
 */
object DeviceLocationHelper {

    val LOCATION_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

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

    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun fetchRealLocation(
        context: Context,
        scope: CoroutineScope,
        onSuccess: (PrayerLocation) -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        if (!hasLocationPermission(context)) {
            onUnavailable()
            return
        }
        val appContext = context.applicationContext
        val client = LocationServices.getFusedLocationProviderClient(appContext)
        val priority = if (hasFineLocationPermission(appContext)) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val cts = CancellationTokenSource()

        fun resolveAndDeliver(lat: Double, lon: Double) {
            scope.launch {
                val (cityName, countryName) = IslamicLiveServices.reverseGeocodeCity(appContext, lat, lon)
                val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
                val roundedLat = String.format(Locale.US, "%.3f", lat)
                val roundedLon = String.format(Locale.US, "%.3f", lon)
                val loc = PrayerLocation(
                    id = "gps_${roundedLat}_${roundedLon}".replace('.', '_').replace('-', 'm'),
                    name = cityName,
                    country = countryName,
                    latitude = lat,
                    longitude = lon,
                    utcOffsetHours = tzHours
                )
                onSuccess(loc)
            }
        }

        fun tryLastLocation() {
            client.lastLocation
                .addOnSuccessListener { last ->
                    if (last != null) {
                        resolveAndDeliver(last.latitude, last.longitude)
                    } else {
                        onUnavailable()
                    }
                }
                .addOnFailureListener {
                    onUnavailable()
                }
        }

        client.getCurrentLocation(priority, cts.token)
            .addOnSuccessListener { current ->
                if (current != null) {
                    resolveAndDeliver(current.latitude, current.longitude)
                } else {
                    tryLastLocation()
                }
            }
            .addOnFailureListener {
                tryLastLocation()
            }
    }
}
