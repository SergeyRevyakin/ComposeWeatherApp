package ru.serg.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import ru.serg.model.Coordinates
import kotlin.time.Duration.Companion.seconds

class LocationDataSource(
    private val appContext: Context
) : LocationService {

    private var locationManager: LocationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    override fun isLocationAvailable(): Boolean {
        if (!appContext.hasLocationPermission()) {
            return false
        }

        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

        val isNetworkEnabled =
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        return (isGpsEnabled || isNetworkEnabled)
    }

    @SuppressLint("MissingPermission")
    override fun getLocationUpdate(
        isOneTimeRequest: Boolean,
        updateFrequency: Long
    ): Flow<Coordinates> {
        return callbackFlow {
            if (!appContext.hasLocationPermission()) {
                throw LocationService.LocationException(message = "No location permission")
            }

            val locationManager =
                appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

            val isNetworkEnabled =
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

            if (!isGpsEnabled && !isNetworkEnabled) {
                throw LocationService.LocationException(message = "GPS is disabled")
            }

            // Balanced priority relies on network location and doesn't turn GPS on, so it can wait
            // forever when network location is disabled or has no fix. High accuracy uses both.
            val priority = if (appContext.hasFineLocationPermission()) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            val request = LocationRequest.Builder(
                priority,
                1L
            )
                .setWaitForAccurateLocation(false)
                .apply { if (isOneTimeRequest) setMaxUpdates(1) }
                .build()

            Log.e(this::class.simpleName, "Passed to location callback")
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    Log.e(this::class.simpleName, "Entered callback")
                    super.onLocationResult(result)
                    val location = result.lastLocation
                    if (location == null) {
                        close(LocationService.LocationException(message = "No location data"))
                        return
                    }
                    Log.e(this::class.simpleName, "Got location $location")
                    trySend(Coordinates(location.latitude, location.longitude))
                    if (isOneTimeRequest) close()
                    Log.e(this::class.simpleName, "Finished callback")
                }
            }

            client.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            ).addOnFailureListener {
                Log.e(this::class.simpleName, "Failed")
                close(it)
            }.addOnSuccessListener {
                Log.e(this::class.simpleName, "Success")
            }.addOnCompleteListener {
                Log.e(this::class.simpleName, "Completed")
            }

            if (isOneTimeRequest) {
                launch {
                    delay(ONE_TIME_REQUEST_TIMEOUT)
                    Log.e(this::class.simpleName, "Timed out, using last known location")
                    client.lastLocation
                        .addOnSuccessListener { location: Location? ->
                            if (location == null) {
                                close(LocationService.LocationException(message = "No location data"))
                            } else {
                                trySend(Coordinates(location.latitude, location.longitude))
                                close()
                            }
                        }
                        .addOnFailureListener { close(it) }
                }
            }

            awaitClose {
                Log.e(this::class.simpleName, "Closed")
                client.removeLocationUpdates(locationCallback)
            }
        }.flowOn(Dispatchers.IO)
    }

    private companion object {
        val ONE_TIME_REQUEST_TIMEOUT = 15.seconds
    }
}

private fun Context.hasFineLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

fun Context.hasLocationPermission(): Boolean {
    return (ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
            (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED)
            )
}
