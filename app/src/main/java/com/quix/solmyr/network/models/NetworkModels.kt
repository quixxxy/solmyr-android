package com.quix.solmyr.network.models

data class DeviceRegistrationRequest(
    val deviceId: String,
    val deviceName: String
)

data class DeviceResponse(
    val id: String,
    val name: String,
    val last_seen: String,
    val is_locked: Boolean
)

data class TaskResponse(
    val id: Int,
    val title: String,
    val icon: String,
    val order_index: Int,
    val is_completed: Boolean,
    val pending_approval: Boolean = false
)

data class TaskCompletionResult(
    val success: Boolean,
    val allCompleted: Boolean
)
