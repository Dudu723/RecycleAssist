package com.dadu.recyclingassist.domain.model

data class User(
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val profileImageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val totalScans: Int = 0,
    val totalRecycledItems: Int = 0,
    val streakDays: Int = 0,
    val lastScanDate: Long = 0,
    val favoriteStations: List<String> = emptyList(),
    val materialStats: Map<String, Int> = emptyMap() // material type -> count
)
