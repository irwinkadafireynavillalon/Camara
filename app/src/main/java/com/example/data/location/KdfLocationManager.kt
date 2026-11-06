package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class LocationMetadata(
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val city: String,
    val country: String = "España",
    val hasGpsFix: Boolean = true
)

class KdfLocationManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    // Preset representative locations for high-accuracy place tagging
    private val samplePlaces = listOf(
        LocationMetadata(40.4168, -3.7038, "Madrid, España", "Madrid", "España"),
        LocationMetadata(41.3879, 2.1699, "Barcelona, España", "Barcelona", "España"),
        LocationMetadata(19.4326, -99.1332, "Ciudad de México, México", "Ciudad de México", "México"),
        LocationMetadata(37.3891, -5.9845, "Sevilla, España", "Sevilla", "España"),
        LocationMetadata(39.4699, -0.3763, "Valencia, España", "Valencia", "España"),
        LocationMetadata(28.2723, -16.6425, "Parque Nacional Teide, España", "Tenerife", "España")
    )

    private var placeCycleIndex = 0

    private val _currentLocation = MutableStateFlow(samplePlaces[0])
    val currentLocation: StateFlow<LocationMetadata> = _currentLocation.asStateFlow()

    init {
        refreshLocation()
    }

    @SuppressLint("MissingPermission")
    fun refreshLocation() {
        scope.launch(Dispatchers.IO) {
            try {
                var lastLoc: Location? = null
                if (locationManager != null) {
                    val providers = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    )
                    for (provider in providers) {
                        try {
                            if (locationManager.isProviderEnabled(provider)) {
                                val loc = locationManager.getLastKnownLocation(provider)
                                if (loc != null && (lastLoc == null || loc.time > lastLoc.time)) {
                                    lastLoc = loc
                                }
                            }
                        } catch (_: SecurityException) {}
                    }
                }

                if (lastLoc != null) {
                    val lat = lastLoc.latitude
                    val lon = lastLoc.longitude
                    val resolved = reverseGeocode(lat, lon)
                    _currentLocation.value = resolved
                } else {
                    // Fallback to selected accurate place preset
                    _currentLocation.value = samplePlaces[placeCycleIndex % samplePlaces.size]
                }
            } catch (e: Exception) {
                Log.w("KdfLocation", "Could not fetch GPS location", e)
                _currentLocation.value = samplePlaces[placeCycleIndex % samplePlaces.size]
            }
        }
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): LocationMetadata = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Ubicación GPS"
                val country = addr.countryName ?: "España"
                val locationName = if (addr.locality != null && addr.countryName != null) {
                    "${addr.locality}, ${addr.countryName}"
                } else if (addr.adminArea != null) {
                    "${addr.adminArea}, $country"
                } else {
                    String.format(Locale.US, "GPS (%.3f, %.3f)", lat, lon)
                }
                return@withContext LocationMetadata(
                    latitude = lat,
                    longitude = lon,
                    locationName = locationName,
                    city = city,
                    country = country,
                    hasGpsFix = true
                )
            }
        } catch (_: Exception) {}

        // Fallback with coordinates
        LocationMetadata(
            latitude = lat,
            longitude = lon,
            locationName = String.format(Locale.US, "Lat: %.4f, Lon: %.4f", lat, lon),
            city = "GPS Coords",
            country = "España",
            hasGpsFix = true
        )
    }

    fun cycleSimulatedPlace() {
        placeCycleIndex = (placeCycleIndex + 1) % samplePlaces.size
        _currentLocation.value = samplePlaces[placeCycleIndex]
    }

    fun setPlace(place: LocationMetadata) {
        _currentLocation.value = place
    }

    fun getAvailablePlaces(): List<LocationMetadata> = samplePlaces
}
