package com.quix.solmyr.network

import com.quix.solmyr.model.ChecklistItem
import com.quix.solmyr.network.models.DeviceRegistrationRequest
import com.quix.solmyr.network.models.DeviceResponse
import com.quix.solmyr.network.models.TaskCompletionResult
import com.quix.solmyr.network.models.TaskResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Device endpoints
    @POST("/api/devices/register")
    suspend fun registerDevice(@Body request: DeviceRegistrationRequest): Response<DeviceResponse>

    @GET("/api/devices/{deviceId}/tasks")
    suspend fun getDeviceTasks(@Path("deviceId") deviceId: String): Response<List<TaskResponse>>

    @POST("/api/devices/{deviceId}/tasks/{taskId}/complete")
    suspend fun completeTask(
        @Path("deviceId") deviceId: String,
        @Path("taskId") taskId: Int
    ): Response<TaskCompletionResult>

    @POST("/api/devices/{deviceId}/tasks/{taskId}/uncomplete")
    suspend fun uncompleteTask(
        @Path("deviceId") deviceId: String,
        @Path("taskId") taskId: Int
    ): Response<TaskCompletionResult>

    @GET("/api/health")
    suspend fun healthCheck(): Response<Map<String, String>>
}
