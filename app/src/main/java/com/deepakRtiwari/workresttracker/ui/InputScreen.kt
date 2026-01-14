package com.deepakRtiwari.workresttracker.ui

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepakRtiwari.workresttracker.data.BreakInterval
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Calendar
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    uiState: TimeTrackerUiState,
    onStartTimeChanged: (Long) -> Unit,
    onTargetTimeChanged: (Int) -> Unit,
    onBreakAdded: (Long, Long?, String) -> Unit,
    onBreakRemoved: (BreakInterval) -> Unit,
    onNavigateToTracker: () -> Unit
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Handle permission result */ }
    )
    
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {

            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                if (!alarmManager.canScheduleExactAlarms()) {
                     Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("⚠️ Permission Needed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                            Text("Please allow 'Alarms & Reminders' to set precise alarms.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val intent = android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = android.net.Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) { Text("Allow") }
                        }
                    }
                }
            }
        
            Text(
                text = "Plan Your Day",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }

        item {
            SectionTitle("Start Time")
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    val startTimeText = if (uiState.startTime != null && uiState.startTime > 0) {
                        Instant.ofEpochMilli(uiState.startTime)
                            .atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("hh:mm a"))
                    } else {
                        "Tap to set start time"
                    }
                    
                    Button(
                        onClick = { showTimePicker(context) { h, m ->
                            val calendar = Calendar.getInstance()
                            calendar.set(Calendar.HOUR_OF_DAY, h)
                            calendar.set(Calendar.MINUTE, m)
                            calendar.set(Calendar.SECOND, 0)
                            calendar.set(Calendar.MILLISECOND, 0)
                            onStartTimeChanged(calendar.timeInMillis)
                        }},
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text(startTimeText, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        item {
            SectionTitle("Target Work Duration")
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    var hoursStr by remember { mutableStateOf((uiState.targetMinutes / 60).toString()) }
                    var minutesStr by remember { mutableStateOf((uiState.targetMinutes % 60).toString()) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = hoursStr,
                            onValueChange = { 
                                hoursStr = it.filter { char -> char.isDigit() }
                                val h = hoursStr.toIntOrNull() ?: 0
                                val m = minutesStr.toIntOrNull() ?: 0
                                onTargetTimeChanged(h * 60 + m)
                            },
                            label = { Text("Hours") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        Text(":", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))

                        OutlinedTextField(
                            value = minutesStr,
                            onValueChange = { 
                                minutesStr = it.filter { char -> char.isDigit() }
                                val h = hoursStr.toIntOrNull() ?: 0
                                val m = minutesStr.toIntOrNull() ?: 0
                                onTargetTimeChanged(h * 60 + m)
                            },
                            label = { Text("Minutes") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }
        }

        item {
             SectionTitle("Breaks")
        }

        items(uiState.breakIntervals) { interval ->
            BreakItem(interval, onRemove = { onBreakRemoved(interval) })
        }

        item {
            var showBreakDialog by remember { mutableStateOf(false) }
            
            if (showBreakDialog) {
                AddBreakDialog(
                    onDismiss = { showBreakDialog = false },
                    onConfirm = { title, startH, startM, endH, endM ->
                        val now = Calendar.getInstance()
                        val startCal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, startH); set(Calendar.MINUTE, startM)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                            if (before(now) && (now.timeInMillis - timeInMillis > 86400000)) {
                                // optional: handle past date logic if needed, currently assumes today
                            }
                        }
                        val endCal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, endH); set(Calendar.MINUTE, endM)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        
                        if (endCal.timeInMillis > startCal.timeInMillis) {
                             onBreakAdded(startCal.timeInMillis, endCal.timeInMillis, title)
                        }
                        showBreakDialog = false
                    }
                )
            }

            Button(
                onClick = { showBreakDialog = true },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Break")
                Spacer(Modifier.width(8.dp))
                Text("Add Break", style = MaterialTheme.typography.titleMedium)
            }
        }

        item {
            // Service Status Banner


            Spacer(Modifier.height(32.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        // Stop any existing service before stating new tracking
                        if (com.deepakRtiwari.workresttracker.receiver.AlarmService.isRunning.value) {
                             val stopIntent = android.content.Intent(context, com.deepakRtiwari.workresttracker.receiver.AlarmService::class.java).apply {
                                action = "STOP"
                            }
                            context.startService(stopIntent)
                        }
                        onNavigateToTracker()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("START TRACKING", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp, start = 4.dp)
    )
}

@Composable
fun BreakItem(interval: BreakInterval, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                interval.title?.ifEmpty { "Break" }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val formatter = DateTimeFormatter.ofPattern("hh:mm a")
                val start = Instant.ofEpochMilli(interval.startTime).atZone(ZoneId.systemDefault()).format(formatter)
                val end = interval.endTime?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(formatter) } ?: "Ongoing"
                Text(
                    text = "$start - $end", 
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete, 
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBreakDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int, Int, Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var endTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    
    // Formatting helper (AM/PM)
    fun formatTime(p: Pair<Int, Int>?): String {
        return p?.let { (h, m) ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
            }
            val zoneId = ZoneId.systemDefault()
            Instant.ofEpochMilli(cal.timeInMillis).atZone(zoneId).format(DateTimeFormatter.ofPattern("hh:mm a"))
        } ?: "Select"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Break") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Lunch)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(), 
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Start:", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { 
                        showTimePicker(context) { h, m -> startTime = h to m }
                    }) {
                        Text(formatTime(startTime), style = MaterialTheme.typography.titleMedium)
                    }
                }
                
                Row(
                   modifier = Modifier.fillMaxWidth(), 
                   horizontalArrangement = Arrangement.SpaceBetween,
                   verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("End:", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { 
                        showTimePicker(context) { h, m -> endTime = h to m }
                    }) {
                        Text(formatTime(endTime), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (startTime != null && endTime != null) {
                        onConfirm(title, startTime!!.first, startTime!!.second, endTime!!.first, endTime!!.second)
                    }
                },
                enabled = startTime != null && endTime != null
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun showTimePicker(context: Context, onTimeSelected: (Int, Int) -> Unit) {
    val cal = Calendar.getInstance()
    TimePickerDialog(
        context,
        { _, h, m -> onTimeSelected(h, m) },
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
        false
    ).show()
}
