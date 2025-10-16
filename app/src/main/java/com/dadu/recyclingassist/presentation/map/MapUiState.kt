package com.dadu.recyclingassist.presentation.map

import com.dadu.recyclingassist.domain.model.RecyclingStation
import com.google.android.gms.maps.model.LatLng

data class MapUiState(
    val currentLocation: LatLng? = null,
    val recyclingStations: List<RecyclingStation> = emptyList(),
    val selectedStation: RecyclingStation? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)