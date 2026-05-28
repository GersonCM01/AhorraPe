package com.gerson.appahorrape.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

data class UserCoordinates(
    val latitude: Double,
    val longitude: Double
)

object LocationHelper {

    private const val LOCATION_MAX_AGE_MILLIS = 60_000L
    private const val LOCATION_TIMEOUT_MILLIS = 8_000L

    suspend fun getCurrentLocationOrNull(context: Context): UserCoordinates? {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFineLocation && !hasCoarseLocation) {
            return null
        }

        return getCurrentLocationSafely(context)
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocationSafely(context: Context): UserCoordinates? {
        return try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)

            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(LOCATION_MAX_AGE_MILLIS)
                .setDurationMillis(LOCATION_TIMEOUT_MILLIS)
                .build()

            val currentLocation = fusedClient.getCurrentLocation(
                request,
                null
            ).await()

            if (currentLocation != null) {
                UserCoordinates(
                    latitude = currentLocation.latitude,
                    longitude = currentLocation.longitude
                )
            } else {
                val lastLocation = fusedClient.lastLocation.await()

                if (lastLocation != null) {
                    UserCoordinates(
                        latitude = lastLocation.latitude,
                        longitude = lastLocation.longitude
                    )
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
