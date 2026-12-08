package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BackgroundTheme
import com.example.data.model.FocusSession
import com.example.data.model.PersistedTimerSnapshot
import com.example.data.model.PuppyAccessory
import com.example.data.model.PuppyOutfit
import com.example.data.model.RoomDecoration
import com.example.data.model.SessionRewardSummary
import com.example.data.model.SessionType
import com.example.data.model.SoundChoice
import com.example.data.model.StudyRoom
import com.example.data.model.TaskCategory
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.data.model.UserPreferences
import com.example.data.repository.LocalPawFocusRepository
import com.example.data.repository.PawFocusRepository
import com.example.util.SoundAndHapticPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PuppyActivity {
    IDLE,
    WALKING,
    READING,
    STUDY_DESK,
    SLEEPING,
    PLAYING,
    STRETCHING,
    CELEBRATING,
}

data class TimerUiState(
    val sessionType: SessionType = SessionType.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val hasStarted: Boolean = false,
    val targetEndEpochMillis: Long = 0L,
    val completedFocusInCycle: Int = 0,
    val selectedTaskId: Long = 0L,
    val celebrationSummary: SessionRewardSummary? = null,
    val petReactionTick: Int = 0,
    val motivationalNote: String = "Let's study cozily together!",
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

data class DailyChartPoint(
    val label: String,
    val dateKey: String,
    val focusMinutes: Int,
    val sessionsCount: Int,
)

data class ProductivityStats(
    val todayFocusMinutes: Int = 0,
    val todaySessionsCount: Int = 0,
    val weekFocusMinutes: Int = 0,
    val monthFocusMinutes: Int = 0,
    val totalSessions: Int = 0,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val mostProductiveDayLabel: String = "—",
    val weeklyPoints: List<DailyChartPoint> = emptyList(),
    val monthlyWeeks: List<DailyChartPoint> = emptyList(),
)

class PawFocusViewModel(
    private val repository: PawFocusRepository,
    private val appContext: Context,
) : ViewModel() {

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null

    val preferencesState: StateFlow<UserPreferences> = repository.observePreferences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserPreferences(),
        )

    val onboardingCompletedState: StateFlow<Boolean?> = repository.observeOnboardingCompleted()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null,
        )

    val tasksState: StateFlow<List<TaskItem>> = repository.observeTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    val sessionsState: StateFlow<List<FocusSession>> = repository.observeSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    val statsState: StateFlow<ProductivityStats> = combine(preferencesState, sessionsState) { prefs, sessions ->
        computeStats(prefs, sessions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ProductivityStats(),
    )

    val puppyActivity: StateFlow<PuppyActivity> = _timerState.map { timer ->
        when {
            timer.celebrationSummary != null -> PuppyActivity.CELEBRATING
            timer.sessionType == SessionType.FOCUS && timer.isRunning -> {
                val elapsed = (timer.totalSeconds - timer.remainingSeconds).coerceAtLeast(0)
                when ((elapsed / 10) % 3) {
                    0 -> PuppyActivity.WALKING
                    1 -> PuppyActivity.READING
                    else -> PuppyActivity.STUDY_DESK
                }
            }
            timer.sessionType == SessionType.FOCUS -> PuppyActivity.IDLE
            timer.isRunning -> {
                val elapsed = (timer.totalSeconds - timer.remainingSeconds).coerceAtLeast(0)
                when ((elapsed / 9) % 3) {
                    0 -> PuppyActivity.SLEEPING
                    1 -> PuppyActivity.PLAYING
                    else -> PuppyActivity.STRETCHING
                }
            }
            else -> PuppyActivity.SLEEPING
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PuppyActivity.IDLE,
    )

    init {
        restoreTimerFromStorage()
    }

    private fun restoreTimerFromStorage() {
        viewModelScope.launch {
            val prefs = repository.observePreferences().first()
            val saved = repository.getTimerSnapshot()
            if (saved.isRunning && saved.targetEndEpochMillis > 0L) {
                val secsLeft = ((saved.targetEndEpochMillis - System.currentTimeMillis()) / 1000L).toInt()
                if (secsLeft <= 0) {
                    _timerState.value = TimerUiState(
                        sessionType = saved.sessionType,
                        totalSeconds = saved.totalSeconds,
                        remainingSeconds = 0,
                        isRunning = false,
                        hasStarted = false,
                        completedFocusInCycle = saved.completedFocusInCycle,
                        selectedTaskId = saved.selectedTaskId,
                    )
                    onTimerFinished()
                } else {
                    _timerState.value = TimerUiState(
                        sessionType = saved.sessionType,
                        totalSeconds = saved.totalSeconds,
                        remainingSeconds = secsLeft,
                        isRunning = true,
                        hasStarted = true,
                        targetEndEpochMillis = saved.targetEndEpochMillis,
                        completedFocusInCycle = saved.completedFocusInCycle,
                        selectedTaskId = saved.selectedTaskId,
                        motivationalNote = quoteFor(saved.sessionType, prefs.puppyName),
                    )
                    launchTicker(saved.targetEndEpochMillis)
                }
            } else {
                val fallbackTotal = durationFor(saved.sessionType, prefs) * 60
                val total = if (saved.hasStarted) saved.totalSeconds else fallbackTotal
                val remaining = if (saved.hasStarted) saved.remainingSeconds.coerceIn(1, total) else fallbackTotal
                _timerState.value = TimerUiState(
                    sessionType = saved.sessionType,
                    totalSeconds = total,
                    remainingSeconds = remaining,
                    isRunning = false,
                    hasStarted = saved.hasStarted,
                    completedFocusInCycle = saved.completedFocusInCycle,
                    selectedTaskId = saved.selectedTaskId,
                    motivationalNote = quoteFor(saved.sessionType, prefs.puppyName),
                )
            }
        }
    }

    private fun durationFor(type: SessionType, prefs: UserPreferences): Int {
        return when (type) {
            SessionType.FOCUS -> prefs.focusMinutes.coerceIn(5, 120)
            SessionType.SHORT_BREAK -> prefs.shortBreakMinutes.coerceIn(1, 30)
            SessionType.LONG_BREAK -> prefs.longBreakMinutes.coerceIn(5, 60)
        }
    }

    fun selectSessionType(type: SessionType) {
        timerJob?.cancel()
        val prefs = preferencesState.value
        val secs = durationFor(type, prefs) * 60
        _timerState.update {
            it.copy(
                sessionType = type,
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false,
                hasStarted = false,
                targetEndEpochMillis = 0L,
                celebrationSummary = null,
                motivationalNote = quoteFor(type, prefs.puppyName),
            )
        }
        persistCurrentTimer()
    }

    fun startOrResumeTimer() {
        val current = _timerState.value
        if (current.isRunning) return
        val prefs = preferencesState.value
        val remaining = current.remainingSeconds.coerceAtLeast(1)
        val endEpoch = System.currentTimeMillis() + remaining * 1000L
        _timerState.update {
            it.copy(
                isRunning = true,
                hasStarted = true,
                targetEndEpochMillis = endEpoch,
                celebrationSummary = null,
                motivationalNote = quoteFor(it.sessionType, prefs.puppyName),
            )
        }
        persistCurrentTimer()
        launchTicker(endEpoch)
    }

    private fun launchTicker(endEpochMillis: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.isRunning) {
                val secsLeft = ((endEpochMillis - System.currentTimeMillis() + 500L) / 1000L).toInt()
                if (secsLeft <= 0) {
                    _timerState.update {
                        it.copy(remainingSeconds = 0, isRunning = false, targetEndEpochMillis = 0L)
                    }
                    onTimerFinished()
                    break
                } else {
                    _timerState.update { it.copy(remainingSeconds = secsLeft) }
                }
                delay(500L)
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        val current = _timerState.value
        val accurateLeft = if (current.targetEndEpochMillis > 0L) {
            ((current.targetEndEpochMillis - System.currentTimeMillis() + 500L) / 1000L)
                .toInt()
                .coerceIn(1, current.totalSeconds)
        } else {
            current.remainingSeconds
        }
        _timerState.update {
            it.copy(isRunning = false, remainingSeconds = accurateLeft, targetEndEpochMillis = 0L)
        }
        persistCurrentTimer()
    }

    fun resetTimer() {
        timerJob?.cancel()
        val prefs = preferencesState.value
        val type = _timerState.value.sessionType
        val secs = durationFor(type, prefs) * 60
        _timerState.update {
            it.copy(
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false,
                hasStarted = false,
                targetEndEpochMillis = 0L,
                celebrationSummary = null,
                motivationalNote = quoteFor(type, prefs.puppyName),
            )
        }
        persistCurrentTimer()
    }

    fun selectActiveTask(taskId: Long) {
        _timerState.update {
            it.copy(selectedTaskId = if (it.selectedTaskId == taskId) 0L else taskId)
        }
        persistCurrentTimer()
    }

    fun petPuppy() {
        val prefs = preferencesState.value
        val phrases = listOf(
            "${prefs.puppyName} wags happily for you!",
            "Soft headpats! Keep going, you've got this!",
            "One cozy session at a time with ${prefs.puppyName}!",
            "${prefs.puppyName} left a little star in your notebook!",
        )
        _timerState.update {
            it.copy(
                petReactionTick = it.petReactionTick + 1,
                motivationalNote = phrases[it.petReactionTick % phrases.size],
            )
        }
    }

    fun dismissCelebration() {
        _timerState.update { it.copy(celebrationSummary = null) }
    }

    private suspend fun onTimerFinished() {
        val prefs = preferencesState.value
        val current = _timerState.value
        val finishedType = current.sessionType
        val durationMins = (current.totalSeconds / 60).coerceAtLeast(1)
        val activeTask = tasksState.value.firstOrNull { it.id == current.selectedTaskId }
        val todayAfter = if (finishedType == SessionType.FOCUS) {
            statsState.value.todayFocusMinutes + durationMins
        } else {
            statsState.value.todayFocusMinutes
        }

        SoundAndHapticPlayer.playCompletionFeedback(
            context = appContext,
            soundChoice = prefs.selectedSound,
            soundEnabled = prefs.soundEnabled,
        )

        val summary = repository.recordCompletedSession(
            sessionType = finishedType,
            durationMinutes = durationMins,
            activeTask = activeTask,
            todayFocusMinutesAfterSession = todayAfter,
        )

        val nextFocusCycle = if (finishedType == SessionType.FOCUS) {
            current.completedFocusInCycle + 1
        } else {
            current.completedFocusInCycle
        }

        val threshold = prefs.sessionsUntilLongBreak.coerceIn(2, 8)
        val nextType = when (finishedType) {
            SessionType.FOCUS -> if (nextFocusCycle % threshold == 0) SessionType.LONG_BREAK else SessionType.SHORT_BREAK
            SessionType.SHORT_BREAK, SessionType.LONG_BREAK -> SessionType.FOCUS
        }
        val nextSecs = durationFor(nextType, prefs) * 60

        _timerState.update {
            it.copy(
                sessionType = nextType,
                totalSeconds = nextSecs,
                remainingSeconds = nextSecs,
                isRunning = false,
                hasStarted = false,
                targetEndEpochMillis = 0L,
                completedFocusInCycle = nextFocusCycle,
                celebrationSummary = summary,
                motivationalNote = summary.encouragingMessage,
            )
        }
        persistCurrentTimer()
    }

    private fun persistCurrentTimer() {
        val t = _timerState.value
        viewModelScope.launch {
            repository.saveTimerSnapshot(
                PersistedTimerSnapshot(
                    sessionType = t.sessionType,
                    totalSeconds = t.totalSeconds,
                    remainingSeconds = t.remainingSeconds,
                    isRunning = t.isRunning,
                    hasStarted = t.hasStarted,
                    targetEndEpochMillis = t.targetEndEpochMillis,
                    completedFocusInCycle = t.completedFocusInCycle,
                    selectedTaskId = t.selectedTaskId,
                )
            )
        }
    }

    fun addTask(
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
    ) {
        viewModelScope.launch {
            repository.addTask(title, notes, priority, category, estimatedPomodoros)
            _snackbarMessage.value = "Added to your study journal!"
        }
    }

    fun updateTask(
        task: TaskItem,
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
    ) {
        viewModelScope.launch {
            repository.updateTask(
                taskId = task.id,
                title = title,
                notes = notes,
                priority = priority,
                category = category,
                estimatedPomodoros = estimatedPomodoros,
                completed = task.completed,
                completedPomodoros = task.completedPomodoros,
                createdAtMillis = task.createdAtMillis,
            )
            _snackbarMessage.value = "Task updated!"
        }
    }

    fun toggleTaskCompleted(task: TaskItem) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            if (_timerState.value.selectedTaskId == taskId) {
                _timerState.update { it.copy(selectedTaskId = 0L) }
                persistCurrentTimer()
            }
            _snackbarMessage.value = "Task removed"
        }
    }

    fun unlockOrEquipAccessory(accessory: PuppyAccessory) {
        viewModelScope.launch {
            val res = repository.unlockOrEquipAccessory(accessory)
            _snackbarMessage.value = res.getOrElse { it.localizedMessage ?: "Not enough treats!" }
        }
    }

    fun unlockOrEquipOutfit(outfit: PuppyOutfit) {
        viewModelScope.launch {
            val res = repository.unlockOrEquipOutfit(outfit)
            _snackbarMessage.value = res.getOrElse { it.localizedMessage ?: "Not enough treats!" }
        }
    }

    fun unlockOrToggleDecoration(decoration: RoomDecoration) {
        viewModelScope.launch {
            val res = repository.unlockOrToggleDecoration(decoration)
            _snackbarMessage.value = res.getOrElse { it.localizedMessage ?: "Not enough treats!" }
        }
    }

    fun unlockOrEquipRoom(room: StudyRoom) {
        viewModelScope.launch {
            val res = repository.unlockOrEquipRoom(room)
            _snackbarMessage.value = res.getOrElse { it.localizedMessage ?: "Not enough treats!" }
        }
    }

    fun updateSettings(
        greetingName: String,
        puppyName: String,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        sessionsUntilLongBreak: Int,
        dailyGoalMinutes: Int,
        soundEnabled: Boolean,
        selectedSound: SoundChoice,
        backgroundTheme: BackgroundTheme,
    ) {
        viewModelScope.launch {
            repository.updateSettings(
                greetingName = greetingName,
                puppyName = puppyName,
                focusMinutes = focusMinutes,
                shortBreakMinutes = shortBreakMinutes,
                longBreakMinutes = longBreakMinutes,
                sessionsUntilLongBreak = sessionsUntilLongBreak,
                dailyGoalMinutes = dailyGoalMinutes,
                soundEnabled = soundEnabled,
                selectedSound = selectedSound,
                backgroundTheme = backgroundTheme,
            )
            val current = _timerState.value
            if (!current.isRunning && !current.hasStarted) {
                val nextSecs = when (current.sessionType) {
                    SessionType.FOCUS -> focusMinutes
                    SessionType.SHORT_BREAK -> shortBreakMinutes
                    SessionType.LONG_BREAK -> longBreakMinutes
                }.coerceIn(1, 120) * 60
                _timerState.update {
                    it.copy(
                        totalSeconds = nextSecs,
                        remainingSeconds = nextSecs,
                        motivationalNote = quoteFor(it.sessionType, puppyName),
                    )
                }
                persistCurrentTimer()
            }
            _snackbarMessage.value = "Saved preferences!"
        }
    }

    fun previewSound(soundChoice: SoundChoice) {
        SoundAndHapticPlayer.playSound(soundChoice)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.completeOnboarding()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun quoteFor(type: SessionType, puppyName: String): String {
        return when (type) {
            SessionType.FOCUS -> "Let's study cozily with $puppyName!"
            SessionType.SHORT_BREAK -> "Time for a soft pillow stretch with $puppyName!"
            SessionType.LONG_BREAK -> "Long break! Enjoy warm tea and rest with $puppyName!"
        }
    }

    private fun computeStats(prefs: UserPreferences, sessions: List<FocusSession>): ProductivityStats {
        val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }
        val todayKey = LocalPawFocusRepository.formatDateKey(Date())
        val todaySessions = focusSessions.filter { it.dateKey == todayKey }
        val todayMins = todaySessions.sumOf { it.durationMinutes }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabelFormat = SimpleDateFormat("EEE", Locale.US)

        val last7Days = (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = dateFormat.format(cal.time)
            val label = dayLabelFormat.format(cal.time)
            val daySess = focusSessions.filter { it.dateKey == key }
            DailyChartPoint(
                label = label,
                dateKey = key,
                focusMinutes = daySess.sumOf { it.durationMinutes },
                sessionsCount = daySess.size,
            )
        }

        val last4Weeks = (3 downTo 0).map { weekOffset ->
            val startCal = Calendar.getInstance()
            startCal.add(Calendar.DAY_OF_YEAR, -(weekOffset * 7 + 6))
            val keys = (0..6).map { d ->
                val c = (startCal.clone() as Calendar)
                c.add(Calendar.DAY_OF_YEAR, d)
                dateFormat.format(c.time)
            }.toSet()
            val weekSess = focusSessions.filter { it.dateKey in keys }
            val label = if (weekOffset == 0) "This Wk" else "W-$weekOffset"
            DailyChartPoint(
                label = label,
                dateKey = keys.firstOrNull() ?: "",
                focusMinutes = weekSess.sumOf { it.durationMinutes },
                sessionsCount = weekSess.size,
            )
        }

        val bestDay = focusSessions
            .groupBy { it.dateKey }
            .maxByOrNull { (_, list) -> list.sumOf { it.durationMinutes } }
        val bestDayLabel = bestDay?.let { (key, list) ->
            val mins = list.sumOf { it.durationMinutes }
            try {
                val parsed = dateFormat.parse(key)
                val nice = if (parsed != null) SimpleDateFormat("MMM d", Locale.US).format(parsed) else key
                "$nice (${mins}m)"
            } catch (_: Exception) {
                "$key (${mins}m)"
            }
        } ?: "Ready for Day 1"

        return ProductivityStats(
            todayFocusMinutes = todayMins,
            todaySessionsCount = todaySessions.size,
            weekFocusMinutes = last7Days.sumOf { it.focusMinutes },
            monthFocusMinutes = last4Weeks.sumOf { it.focusMinutes },
            totalSessions = prefs.totalCompletedSessions.coerceAtLeast(focusSessions.size),
            currentStreakDays = prefs.currentStreakDays,
            bestStreakDays = prefs.bestStreakDays,
            mostProductiveDayLabel = bestDayLabel,
            weeklyPoints = last7Days,
            monthlyWeeks = last4Weeks,
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
