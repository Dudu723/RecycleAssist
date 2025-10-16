package com.dadu.recyclingassist.domain.model

data class UserStats(
    val totalScans: Int = 0,
    val totalRecycledItems: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val materialBreakdown: Map<String, Int> = emptyMap(),
    val thisWeekScans: Int = 0,
    val thisMonthScans: Int = 0,
    val co2SavedKg: Double = 0.0, // Estimated CO2 saved
    val treesEquivalent: Int = 0 // Trees equivalent saved
)