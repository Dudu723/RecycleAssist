package com.dadu.recyclingassist.presentation.camera

import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadu.recyclingassist.data.ml.RecyclingModelInterpreter
import com.dadu.recyclingassist.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class CameraViewModel @Inject constructor(
    private val modelInterpreter: RecyclingModelInterpreter,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _detectionState = MutableStateFlow<DetectionState>(DetectionState.Idle)
    val detectionState: StateFlow<DetectionState> = _detectionState
    fun processImage(imageBytes: ByteArray) {
        viewModelScope.launch {
            try {
                _detectionState.value = DetectionState.Loading

                // Process locally using the ONNX model
                val result = withContext(Dispatchers.Default) {
                    // Convert byte array to bitmap
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                    // Use the model interpreter to detect objects
                    modelInterpreter.detectObject(bitmap)
                }

                _detectionState.value = DetectionState.Success(result)

                // Update user stats when successful detection
                if (result.recyclingCategory != "Unknown" && result.confidence > 0.5f) {
                    authRepository.updateUserStats(result.recyclingCategory)
                }

            } catch (e: Exception) {
                _detectionState.value = DetectionState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetState() {
        _detectionState.value = DetectionState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up resources
        try {
            modelInterpreter.close()
        } catch (e: Exception) {
            // Log error if needed
        }
    }
}