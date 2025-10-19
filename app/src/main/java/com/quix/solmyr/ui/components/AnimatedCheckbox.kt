package com.quix.solmyr.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Animated checkbox with smooth scale transitions
 *
 * @param checked Whether the checkbox is checked
 * @param isPending Whether the task is pending approval
 * @param onCheckedChange Callback when checkbox state changes
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    isPending: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    val checkboxScale by animateFloatAsState(
        targetValue = if (checked) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "checkboxScale"
    )

    // Choose color based on pending/completed state
    val backgroundColor = when {
        isPending -> Color(0xFFFB8C00) // Orange for pending
        checked -> Color(0xFF4CAF50)   // Green for completed
        else -> Color.Transparent      // Transparent for unchecked
    }

    // Choose icon based on pending/completed state
    val icon = if (isPending) Icons.Filled.Schedule else Icons.Filled.Check

    Surface(
        shape = CircleShape,
        color = backgroundColor,
        border = if (!checked) {
            BorderStroke(2.dp, Color(0xFFBDBDBD))
        } else null,
        modifier = Modifier
            .size(32.dp)
            .scale(checkboxScale)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = { onCheckedChange(!checked) }
                )
        ) {
            AnimatedVisibility(
                visible = checked,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
