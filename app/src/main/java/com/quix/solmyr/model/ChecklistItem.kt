package com.quix.solmyr.model

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class representing a single checklist item
 *
 * @property id Unique identifier for the item
 * @property title Display text for the task
 * @property icon Icon to display for the task
 * @property isCompleted Whether the task has been approved by parent
 * @property pendingApproval Whether the task is waiting for parent approval
 */
data class ChecklistItem(
    val id: Int,
    val title: String,
    val icon: ImageVector,
    val isCompleted: Boolean,
    val pendingApproval: Boolean = false
)
