package com.dadu.recyclingassist.domain.model

import com.google.android.gms.maps.model.LatLng

data class RecyclingStation(
    val id: String,
    val name: String,
    val description: String,
    val location: LatLng,
    val materialsAccepted: List<String>,
    val openingHours: String? = null,
    val isOpen24Hours: Boolean = false,
    val contactInfo: String? = null,
    val imageUrl: String? = null
)