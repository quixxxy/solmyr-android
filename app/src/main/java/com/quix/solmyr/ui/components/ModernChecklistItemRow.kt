package com.quix.solmyr.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quix.solmyr.model.ChecklistItem

/**
 * Modern checklist item row with icon and animations
 *
 * @param item The checklist item to display
 * @param onCheckedChange Callback when item is checked/unchecked
 */
@Composable
fun ModernChecklistItemRow(
    item: ChecklistItem,
    onCheckedChange: (Boolean) -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (item.isCompleted || item.pendingApproval) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    val containerColor = when {
        item.isCompleted -> Color(0xFFE8F5E9) // Green for approved
        item.pendingApproval -> Color(0xFFFFF3E0) // Orange for pending
        else -> Color(0xFFF5F5F5) // Gray for not done
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (item.isCompleted || item.pendingApproval) 2.dp else 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            val iconBackgroundColor = when {
                item.isCompleted -> Color(0xFF4CAF50) // Green for approved
                item.pendingApproval -> Color(0xFFFB8C00) // Orange for pending
                else -> Color(0xFF9E9E9E).copy(alpha = 0.3f) // Gray for not done
            }

            val iconTint = when {
                item.isCompleted || item.pendingApproval -> Color.White
                else -> Color(0xFF757575)
            }

            // Use hourglass icon for pending approval, otherwise use task icon
            val displayIcon = when {
                item.pendingApproval -> Icons.Filled.HourglassEmpty
                else -> item.icon
            }

            Surface(
                shape = CircleShape,
                color = iconBackgroundColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = displayIcon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title and status
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = when {
                        item.isCompleted -> Color(0xFF757575) // Muted for approved
                        item.pendingApproval -> Color(0xFFE65100) // Dark orange for pending
                        else -> Color(0xFF212121) // Black for not done
                    }
                )

                // Show status message for pending approval
                if (item.pendingApproval) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⏳ Waiting for parent approval",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFFB8C00) // Orange
                    )
                }
            }

            // Checkbox - show pending or completed state
            AnimatedCheckbox(
                checked = item.isCompleted || item.pendingApproval,
                isPending = item.pendingApproval,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
