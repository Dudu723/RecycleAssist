package com.dadu.recyclingassist.presentation.camera

import com.dadu.recyclingassist.domain.model.DetectionResult

sealed class DetectionState {
    data object Idle : DetectionState()
    data object Loading : DetectionState()
    data class Success(val result: DetectionResult) : DetectionState()
    data class Error(val message: String) : DetectionState()
}