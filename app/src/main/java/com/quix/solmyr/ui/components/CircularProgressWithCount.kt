package com.quix.solmyr.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Circular progress indicator showing task completion
 *
 * @param progress Progress value between 0.0 and 1.0
 * @param completedCount Number of completed tasks
 * @param totalCount Total number of tasks
 */
@Composable
fun CircularProgressWithCount(
    progress: Float,
    completedCount: Int,
    totalCount: Int
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(80.dp)
    ) {
        // Background circle
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier.size(80.dp),
            color = Color.White.copy(alpha = 0.3f),
            strokeWidth = 8.dp,
        )

        // Progress circle
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(80.dp),
            color = Color.White,
            strokeWidth = 8.dp,
        )

        // Center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "$completedCount/$totalCount",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
