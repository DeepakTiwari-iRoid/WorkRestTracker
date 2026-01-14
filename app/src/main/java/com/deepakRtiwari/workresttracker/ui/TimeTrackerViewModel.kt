package com.deepakRtiwari.workresttracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deepakRtiwari.workresttracker.WorkRestTrackerApp
import com.deepakRtiwari.workresttracker.data.BreakInterval
import com.deepakRtiwari.workresttracker.data.ScheduleDao
import com.deepakRtiwari.workresttracker.data.ScheduleEntity
import com.deepakRtiwari.workresttracker.receiver.AlarmScheduler
import com.deepakRtiwari.workresttracker.receiver.AndroidAlarmScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class TimeTrackerViewModel(
    private val scheduleDao: ScheduleDao,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimeTrackerUiState())
    val uiState: StateFlow<TimeTrackerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadTodaySchedule()
        startTimer()
    }

    private fun loadTodaySchedule() {
        val today = LocalDate.now().toString()
        viewModelScope.launch {
            scheduleDao.getSchedule(today).collect { entity ->
                if (entity != null) {
                    _uiState.value = _uiState.value.copy(
                        startTime = entity.startTime,
                        targetMinutes = entity.targetMinutes,
                        breakIntervals = entity.breaks,
                        targetReached = false 
                    )
                    updateAlarm() // Reschedule alarm on load
                }
            }
        }
    }

    fun setStartTime(epochMillis: Long) {
        _uiState.value = _uiState.value.copy(startTime = epochMillis)
        saveSchedule()
        updateAlarm()
    }

    fun setTargetTime(minutes: Int) {
        _uiState.value = _uiState.value.copy(targetMinutes = minutes)
        saveSchedule()
        updateAlarm()
    }

    fun addBreak(start: Long, end: Long?, title: String = "Break") {
        val currentBreaks = _uiState.value.breakIntervals.toMutableList()
        currentBreaks.add(BreakInterval(start, end, ZoneId.systemDefault().id, title))
        _uiState.value = _uiState.value.copy(breakIntervals = currentBreaks)
        saveSchedule()
        updateAlarm()
    }
    
    fun updateBreak(old: BreakInterval, new: BreakInterval) {
         val currentBreaks = _uiState.value.breakIntervals.toMutableList()
         val index = currentBreaks.indexOf(old)
         if (index != -1) {
             currentBreaks[index] = new
             _uiState.value = _uiState.value.copy(breakIntervals = currentBreaks)
             saveSchedule()
             updateAlarm()
         }
    }

    fun removeBreak(interval: BreakInterval) {
        val currentBreaks = _uiState.value.breakIntervals.toMutableList()
        currentBreaks.remove(interval)
        _uiState.value = _uiState.value.copy(breakIntervals = currentBreaks)
        saveSchedule()
        updateAlarm()
    }

    private fun saveSchedule() {
        val today = LocalDate.now().toString()
        val state = _uiState.value
        val entity = ScheduleEntity(
            date = today,
            startTime = state.startTime ?: 0L,
            targetMinutes = state.targetMinutes,
            breaks = state.breakIntervals,
            timeZoneId = ZoneId.systemDefault().id
        )
        viewModelScope.launch {
            scheduleDao.insertSchedule(entity)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                calculateWorkedTime()
                delay(1000L)
            }
        }
    }

    private fun calculateWorkedTime() {
        val start = _uiState.value.startTime ?: return
        if (start == 0L) return

        val now = System.currentTimeMillis()
        var totalBreakMillis = 0L

        _uiState.value.breakIntervals.forEach { interval ->
            val breakStart = interval.startTime
            val breakEnd = interval.endTime ?: now
            if (breakEnd > breakStart) {
                totalBreakMillis += (breakEnd - breakStart)
            }
        }

        val elapsed = now - start
        val worked = (elapsed - totalBreakMillis).coerceAtLeast(0L)

        val targetMillis = _uiState.value.targetMinutes * 60 * 1000L
        val isTargetReached = targetMillis > 0 && worked >= targetMillis

        _uiState.value = _uiState.value.copy(
            workedTimeMillis = worked,
            targetReached = isTargetReached
        )
    }

    private fun updateAlarm() {
        val state = _uiState.value
        val start = state.startTime ?: return
        if (start == 0L) {
             alarmScheduler.cancel()
             return
        }
        
        val targetMillis = state.targetMinutes * 60 * 1000L
        val now = System.currentTimeMillis()
        
        // If currently on break, alarm logic is tricky as end time is indefinite.
        // We cancel alarm if on break.
        val isOnBreak = state.breakIntervals.any { it.endTime == null }
        if (isOnBreak) {
            alarmScheduler.cancel()
            return
        }

        var totalBreakMillis = 0L
        state.breakIntervals.forEach { interval ->
             val breakStart = interval.startTime
             val breakEnd = interval.endTime ?: now
             if (breakEnd > breakStart) {
                 totalBreakMillis += (breakEnd - breakStart)
             }
        }
             
        val triggerTime = start + totalBreakMillis + targetMillis
        if (triggerTime > now) {
             alarmScheduler.schedule(triggerTime)
        } else {
            // Already passed?
            alarmScheduler.cancel()
        }
    }
}

data class TimeTrackerUiState(
    val startTime: Long? = null,
    val targetMinutes: Int = 480,
    val breakIntervals: List<BreakInterval> = emptyList(),
    val workedTimeMillis: Long = 0L,
    val targetReached: Boolean = false
)

class TimeTrackerViewModelFactory(private val application: WorkRestTrackerApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimeTrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimeTrackerViewModel(
                application.database.scheduleDao(),
                AndroidAlarmScheduler(application)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
