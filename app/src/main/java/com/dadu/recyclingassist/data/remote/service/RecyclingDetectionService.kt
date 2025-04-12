package com.dadu.recyclingassist.data.remote.service

import com.dadu.recyclingassist.presentation.camera.DetectionResult
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

class RecyclingDetectionService {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://your-backend-url.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(RecyclingApi::class.java)

    suspend fun detectObject(imageBytes: ByteArray): DetectionResult {
        val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull(), 0, imageBytes.size)
        return api.detectObject(requestBody)
    }

    interface RecyclingApi {
        @POST("detect")
        suspend fun detectObject(@Body image: RequestBody): DetectionResult
    }
}