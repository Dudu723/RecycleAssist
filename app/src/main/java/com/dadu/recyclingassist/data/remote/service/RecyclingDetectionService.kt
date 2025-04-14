package com.dadu.recyclingassist.data.remote.service

import com.dadu.recyclingassist.data.remote.api.RecyclingApi
import com.dadu.recyclingassist.domain.model.DetectionResult
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class RecyclingDetectionService @Inject constructor(
    private val recyclingApi: RecyclingApi
) {
    suspend fun detectObject(imageBytes: ByteArray): DetectionResult {
        val requestBody =
            imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull(), 0, imageBytes.size)
        return recyclingApi.detectObject(requestBody)
    }

}
