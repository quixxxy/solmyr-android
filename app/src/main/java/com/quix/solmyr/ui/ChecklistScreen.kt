package com.quix.solmyr.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quix.solmyr.model.ChecklistItem
import com.quix.solmyr.ui.components.CircularProgressWithCount
import com.quix.solmyr.ui.components.ModernChecklistItemRow
import com.quix.solmyr.ui.components.ParentPinDialog

/**
 * Main checklist screen UI
 *
 * @param items List of checklist items
 * @param onItemCheckedChange Callback when an item is checked/unchecked
 * @param onParentOverride Callback when parent PIN is entered correctly
 * @param parentPin The expected parent PIN
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChecklistScreen(
    items: List<ChecklistItem>,
    onItemCheckedChange: (Int, Boolean) -> Unit,
    onParentOverride: () -> Unit,
    parentPin: String
) {
    // State for parent PIN dialog
    var showPinDialog by remember { mutableStateOf(false) }

    // Calculate progress
    val completedCount = items.count { it.isCompleted }
    val totalCount = items.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val allCompleted = items.all { it.isCompleted }

    // Animated progress
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progress"
    )

    // Background gradient
    val gradientColors = if (allCompleted) {
        listOf(Color(0xFF667eea), Color(0xFF764ba2))
    } else {
        listOf(Color(0xFFf093fb), Color(0xFFf5576c))
    }

    // Parent PIN Dialog
    if (showPinDialog) {
        ParentPinDialog(
            onDismiss = { showPinDialog = false },
            onCorrectPin = {
                showPinDialog = false
                onParentOverride()
            },
            correctPin = parentPin
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = gradientColors
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Title and Progress in a row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title with long-press backdoor for parent override
                Text(
                    text = "Daily Tasks",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier
                        .combinedClickable(
                            onClick = { /* Normal click does nothing */ },
                            onLongClick = {
                                // Secret parent override - long press on title
                                showPinDialog = true
                            }
                        )
                )

                // Progress indicator with count
                CircularProgressWithCount(
                    progress = animatedProgress,
                    completedCount = completedCount,
                    totalCount = totalCount
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Checklist items
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(items) { index, item ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(
                                animationSpec = tween(
                                    durationMillis = 300,
                                    delayMillis = index * 50
                                )
                            ) + slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(
                                    durationMillis = 300,
                                    delayMillis = index * 50
                                )
                            )
                        ) {
                            ModernChecklistItemRow(
                                item = item,
                                onCheckedChange = { isChecked ->
                                    onItemCheckedChange(item.id, isChecked)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status message
            AnimatedVisibility(
                visible = allCompleted,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "All done! Great job!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }
        }
    }
}
