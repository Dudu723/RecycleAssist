package com.dadu.recyclingassist.data.remote.api

import com.dadu.recyclingassist.domain.model.DetectionResult
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.POST

interface RecyclingApi {
    @POST("detect")
    suspend fun detectObject(@Body image: RequestBody): DetectionResult
}
