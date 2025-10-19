package com.quix.solmyr.viewmodel

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quix.solmyr.model.ChecklistItem
import com.quix.solmyr.repository.TaskRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for managing checklist state with backend sync
 */
class ChecklistViewModel(context: Context) : ViewModel() {

    // Repository for backend communication
    private val repository = TaskRepository(context) {
        // Callback when tasks are updated via WebSocket
        refreshTasks()
    }

    // Checklist items state
    val checklistItems = mutableStateListOf<ChecklistItem>()

    // Network state
    val isLoading = mutableStateOf(false)
    val isConnected = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    init {
        // Start with empty list - will load from backend
        // Register device and fetch tasks from backend
        viewModelScope.launch {
            initializeBackend()
        }
    }

    /**
     * Initialize backend connection
     */
    private suspend fun initializeBackend() {
        isLoading.value = true

        // Register device
        val registered = repository.registerDevice()
        if (!registered) {
            errorMessage.value = "Failed to register device"
        }

        // Check server health
        val healthy = repository.checkHealth()
        isConnected.value = healthy

        if (healthy) {
            // Fetch tasks from backend
            refreshTasks()
        } else {
            errorMessage.value = "Cannot connect to server"
        }

        isLoading.value = false
    }

    /**
     * Refresh tasks from backend
     */
    fun refreshTasks() {
        viewModelScope.launch {
            isLoading.value = true
            val tasks = repository.fetchTasks()
            if (tasks.isNotEmpty()) {
                checklistItems.clear()
                checklistItems.addAll(tasks)
                errorMessage.value = null
            }
            isConnected.value = repository.isConnected()
            isLoading.value = false
        }
    }

    /**
     * Get the number of completed tasks
     */
    fun getCompletedCount(): Int = checklistItems.count { it.isCompleted }

    /**
     * Get the total number of tasks
     */
    fun getTotalCount(): Int = checklistItems.size

    /**
     * Get the completion progress (0.0 to 1.0)
     */
    fun getProgress(): Float {
        val total = getTotalCount()
        return if (total > 0) {
            getCompletedCount().toFloat() / total.toFloat()
        } else {
            0f
        }
    }

    /**
     * Check if all tasks are completed
     */
    fun areAllCompleted(): Boolean = checklistItems.all { it.isCompleted }

    /**
     * Update a specific checklist item (with backend sync)
     */
    fun updateItem(itemId: Int, isCompleted: Boolean) {
        val index = checklistItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            // Optimistic update
            checklistItems[index] = checklistItems[index].copy(isCompleted = isCompleted)

            // Sync with backend
            viewModelScope.launch {
                val success = if (isCompleted) {
                    repository.completeTask(itemId)
                } else {
                    repository.uncompleteTask(itemId)
                }

                if (!success) {
                    // Revert on failure
                    checklistItems[index] = checklistItems[index].copy(isCompleted = !isCompleted)
                    errorMessage.value = "Failed to sync with server"
                } else {
                    errorMessage.value = null
                    // Refresh to get latest state
                    refreshTasks()
                }
            }
        }
    }

    /**
     * Reset all checklist items to uncompleted
     */
    fun resetAll() {
        for (i in checklistItems.indices) {
            val item = checklistItems[i]
            if (item.isCompleted) {
                updateItem(item.id, false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.disconnect()
    }
}
