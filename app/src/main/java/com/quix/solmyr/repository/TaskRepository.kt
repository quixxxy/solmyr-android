package com.quix.solmyr.repository

import android.content.Context
import android.provider.Settings
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.quix.solmyr.model.ChecklistItem
import com.quix.solmyr.network.RetrofitClient
import com.quix.solmyr.network.SocketManager
import com.quix.solmyr.network.models.DeviceRegistrationRequest
import com.quix.solmyr.network.models.TaskResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(
    private val context: Context,
    private val onTasksUpdated: () -> Unit
) {
    private val apiService = RetrofitClient.apiService
    private val socketManager = SocketManager { onTasksUpdated() }
    private val TAG = "TaskRepository"

    private val deviceId: String by lazy {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    private val deviceName: String by lazy {
        "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
    }

    init {
        socketManager.connect()
    }

    suspend fun registerDevice(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.registerDevice(
                DeviceRegistrationRequest(deviceId, deviceName)
            )
            if (response.isSuccessful) {
                socketManager.registerDevice(deviceId, deviceName)
                Log.d(TAG, "Device registered successfully")
                true
            } else {
                Log.e(TAG, "Failed to register device: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error registering device", e)
            false
        }
    }

    suspend fun fetchTasks(): List<ChecklistItem> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDeviceTasks(deviceId)
            if (response.isSuccessful) {
                val tasks = response.body()?.map { it.toChecklistItem() } ?: emptyList()
                Log.d(TAG, "Fetched ${tasks.size} tasks")
                tasks
            } else {
                Log.e(TAG, "Failed to fetch tasks: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching tasks", e)
            emptyList()
        }
    }

    suspend fun completeTask(taskId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.completeTask(deviceId, taskId)
            if (response.isSuccessful) {
                socketManager.emitTaskCompleted(deviceId, taskId)
                Log.d(TAG, "Task $taskId completed")
                true
            } else {
                Log.e(TAG, "Failed to complete task: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error completing task", e)
            false
        }
    }

    suspend fun uncompleteTask(taskId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.uncompleteTask(deviceId, taskId)
            if (response.isSuccessful) {
                socketManager.emitTaskUncompleted(deviceId, taskId)
                Log.d(TAG, "Task $taskId uncompleted")
                true
            } else {
                Log.e(TAG, "Failed to uncomplete task: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error uncompleting task", e)
            false
        }
    }

    suspend fun checkHealth(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.healthCheck()
            val isHealthy = response.isSuccessful
            Log.d(TAG, "Health check: $isHealthy")
            isHealthy
        } catch (e: Exception) {
            Log.e(TAG, "Health check failed", e)
            false
        }
    }

    fun isConnected(): Boolean = socketManager.isConnected()

    fun disconnect() {
        socketManager.disconnect()
    }

    private fun TaskResponse.toChecklistItem(): ChecklistItem {
        return ChecklistItem(
            id = this.id,
            title = this.title,
            icon = mapIconStringToVector(this.icon),
            isCompleted = this.is_completed,
            pendingApproval = this.pending_approval
        )
    }

    private fun mapIconStringToVector(iconString: String): ImageVector {
        return when (iconString) {
            "clean_hands" -> Icons.Outlined.CleanHands
            "brush" -> Icons.Outlined.Brush
            "menu_book" -> Icons.Outlined.MenuBook
            "school" -> Icons.Outlined.School
            "pets" -> Icons.Outlined.Pets
            "cleaning_services" -> Icons.Outlined.CleaningServices
            "piano" -> Icons.Outlined.Piano
            "sports_esports" -> Icons.Outlined.SportsEsports
            "local_library" -> Icons.Outlined.LocalLibrary
            "fitness_center" -> Icons.Outlined.FitnessCenter
            "check_circle" -> Icons.Outlined.CheckCircle
            else -> Icons.Outlined.CheckCircle
        }
    }
}
