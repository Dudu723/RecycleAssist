package com.dadu.recyclingassist.domain.model

data class DetectionResult(
    val objectType: String,
    val recyclingCategory: String,
    val confidence: Float,
    val recyclingInstructions: String
)
