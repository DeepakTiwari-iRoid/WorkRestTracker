package com.deepakRtiwari.workresttracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit

@Composable
fun TrackerScreen(
    uiState: TimeTrackerUiState,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        
        // Progress Circle
        Box(contentAlignment = Alignment.Center) {
            val progress = if (uiState.targetMinutes > 0) {
                (uiState.workedTimeMillis.toFloat() / (uiState.targetMinutes * 60 * 1000L)).coerceIn(0f, 1f)
            } else 0f
            
            // Extract colors from Composable scope
            val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
            val primaryColor = MaterialTheme.colorScheme.primary
            val secondaryColor = MaterialTheme.colorScheme.secondary
            val targetReached = uiState.targetReached
            
            // Background Circle
            Canvas(modifier = Modifier.size(300.dp)) {
                drawCircle(
                    color = surfaceVariant,
                    style = Stroke(width = 20.dp.toPx())
                )
            }
            
            // Progress Arc
            Canvas(modifier = Modifier.size(300.dp)) {
                drawArc(
                    color = if (targetReached) primaryColor else secondaryColor,
                    startAngle = -90f,
                    sweepAngle = 360 * progress,
                    useCenter = false,
                    style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val workedHours = TimeUnit.MILLISECONDS.toHours(uiState.workedTimeMillis)
                val workedMinutes = TimeUnit.MILLISECONDS.toMinutes(uiState.workedTimeMillis) % 60
                val workedSeconds = TimeUnit.MILLISECONDS.toSeconds(uiState.workedTimeMillis) % 60
                
                Text(
                    text = String.format("%02d:%02d:%02d", workedHours, workedMinutes, workedSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Worked Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Target Info
        val targetHours = uiState.targetMinutes / 60
        val targetMins = uiState.targetMinutes % 60
        Text(
            text = "Target: ${String.format("%02dh %02dm", targetHours, targetMins)}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        if (uiState.targetReached) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Goal Reached!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary, // Neon Green
                fontWeight = FontWeight.Bold
            )
        }

         Spacer(modifier = Modifier.height(32.dp))

         Button(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth(0.6f).height(50.dp),
             colors = ButtonDefaults.buttonColors(
                 containerColor = MaterialTheme.colorScheme.surfaceVariant,
                 contentColor = MaterialTheme.colorScheme.onSurfaceVariant
             )
        ) {
            Text("EDIT SCHEDULE")
        }
    }
}

fun formatTime(millis: Long): String {
    val hours = TimeUnit.MILLISECONDS.toHours(millis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
    return String.format("%02d:%02d", hours, minutes)
}
