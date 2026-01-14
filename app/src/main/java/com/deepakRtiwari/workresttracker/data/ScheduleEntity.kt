package com.deepakRtiwari.workresttracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey val date: String, // Format: YYYY-MM-DD
    val startTime: Long, // Epoch millis
    val targetMinutes: Int,
    val breaks: List<BreakInterval>,
    val timeZoneId: String // e.g., "Asia/Kolkata"
)

data class BreakInterval(
    val startTime: Long,
    val endTime: Long?, // Null if currently ongoing
    val timeZoneId: String,
    val title: String? = "Break"
)
