package com.dadu.recyclingassist.presentation.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadu.recyclingassist.data.remote.service.RecyclingDetectionService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val detectionService: RecyclingDetectionService
) : ViewModel() {

    private val _detectionState = MutableStateFlow<DetectionState>(DetectionState.Idle)
    val detectionState: StateFlow<DetectionState> = _detectionState

    fun processImage(imageBytes: ByteArray) {
        viewModelScope.launch {
            try {
                _detectionState.value = DetectionState.Loading

                // Compress the image before sending to reduce bandwidth usage
                val compressedBytes = compressImage(imageBytes)

                // Send to backend
                val result = detectionService.detectObject(compressedBytes)

                _detectionState.value = DetectionState.Success(result)

            } catch (e: Exception) {
                _detectionState.value = DetectionState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetState() {
        _detectionState.value = DetectionState.Idle
    }

    private fun compressImage(imageBytes: ByteArray): ByteArray {
        // In a real implementation, you would compress the image here
        // For example, using Bitmap and ByteArrayOutputStream with JPEG compression
        // This is a placeholder - implement actual compression logic
        return imageBytes
    }
}

