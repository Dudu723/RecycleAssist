package com.dadu.recyclingassist.presentation.map

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadu.recyclingassist.data.repository.RecyclingStationRepository
import com.dadu.recyclingassist.domain.model.RecyclingStation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "MapViewModel"

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationClient: FusedLocationProviderClient,
    private val recyclingStationRepository: RecyclingStationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var locationCallback: LocationCallback? = null
    private var locationInitialized = false

    init {
        fetchRecyclingStations()
    }

    // This function should be called when location permission is granted
    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (locationInitialized) return

        try {
            Log.d(TAG, "Starting location updates")

            // Get last known location first for immediate UI update
            locationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    Log.d(TAG, "Last known location: ${it.latitude}, ${it.longitude}")
                    val currentLatLng = LatLng(it.latitude, it.longitude)
                    _uiState.update { state ->
                        state.copy(currentLocation = currentLatLng)
                    }
                } ?: Log.d(TAG, "Last known location is null")
            }

            // Set up continuous location updates
            val locationRequest = LocationRequest.Builder(10000) // Update every 10 seconds
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let { location ->
                        Log.d(TAG, "Location update: ${location.latitude}, ${location.longitude}")
                        val currentLatLng = LatLng(location.latitude, location.longitude)
                        _uiState.update { state ->
                            state.copy(currentLocation = currentLatLng)
                        }
                    }
                }
            }

            locationCallback?.let { callback ->
                locationClient.requestLocationUpdates(
                    locationRequest,
                    callback,
                    Looper.getMainLooper()
                )
                locationInitialized = true
                Log.d(TAG, "Location updates registered")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission error: ${e.message}")
            _uiState.update { state ->
                state.copy(
                    error = "Location permission not granted",
                    // Default to a fallback location if permission not granted
                    currentLocation = LatLng(46.7694, 23.5910) // Cluj-Napoca coordinates
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up location: ${e.message}")
            _uiState.update { state ->
                state.copy(error = "Error: ${e.message}")
            }
        }
    }

    private fun fetchRecyclingStations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Collect recycling stations from the repository
            recyclingStationRepository.getAllStations().collect { stations ->
                _uiState.update { state ->
                    state.copy(
                        recyclingStations = stations,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun selectStation(station: RecyclingStation) {
        _uiState.update { state ->
            state.copy(selectedStation = station)
        }
    }

    fun navigateToStation(station: RecyclingStation) {
        val uri = Uri.parse("google.navigation:q=${station.location.latitude},${station.location.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }
        mapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(mapIntent)
    }

    override fun onCleared() {
        super.onCleared()
        // Remove location updates when ViewModel is cleared
        locationCallback?.let {
            Log.d(TAG, "Removing location updates")
            locationClient.removeLocationUpdates(it)
        }
    }
}