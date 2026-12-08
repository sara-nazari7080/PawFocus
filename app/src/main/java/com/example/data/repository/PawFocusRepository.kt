package com.example.data.repository

import com.example.data.local.FocusSessionDao
import com.example.data.local.FocusSessionEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import com.example.data.model.BackgroundTheme
import com.example.data.model.FocusSession
import com.example.data.model.PersistedTimerSnapshot
import com.example.data.model.PuppyAccessory
import com.example.data.model.PuppyAchievement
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
import com.example.data.model.enumValueOrDefault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Abstract repository interface so local persistence can later be paired with
 * optional cloud synchronization without altering ViewModels or UI.
 */
interface PawFocusRepository {
    fun observePreferences(): Flow<UserPreferences>
    fun observeOnboardingCompleted(): Flow<Boolean>
    fun observeTimerSnapshot(): Flow<PersistedTimerSnapshot>
    fun observeTasks(): Flow<List<TaskItem>>
    fun observeSessions(): Flow<List<FocusSession>>

    suspend fun completeOnboarding()
    suspend fun getTimerSnapshot(): PersistedTimerSnapshot
    suspend fun saveTimerSnapshot(snapshot: PersistedTimerSnapshot)

    suspend fun addTask(
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
    )

    suspend fun updateTask(
        taskId: Long,
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
        completed: Boolean,
        completedPomodoros: Int,
        createdAtMillis: Long,
    )

    suspend fun toggleTaskCompleted(taskId: Long, completed: Boolean)
    suspend fun deleteTask(taskId: Long)

    suspend fun updateSettings(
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
    )

    suspend fun unlockOrEquipAccessory(accessory: PuppyAccessory): Result<String>
    suspend fun unlockOrEquipOutfit(outfit: PuppyOutfit): Result<String>
    suspend fun unlockOrToggleDecoration(decoration: RoomDecoration): Result<String>
    suspend fun unlockOrEquipRoom(room: StudyRoom): Result<String>

    suspend fun recordCompletedSession(
        sessionType: SessionType,
        durationMinutes: Int,
        activeTask: TaskItem?,
        todayFocusMinutesAfterSession: Int,
    ): SessionRewardSummary
}

class LocalPawFocusRepository(
    private val taskDao: TaskDao,
    private val sessionDao: FocusSessionDao,
    private val prefsStore: PreferencesStore,
) : PawFocusRepository {

    override fun observePreferences(): Flow<UserPreferences> = prefsStore.preferencesFlow

    override fun observeOnboardingCompleted(): Flow<Boolean> = prefsStore.onboardingCompletedFlow

    override fun observeTimerSnapshot(): Flow<PersistedTimerSnapshot> = prefsStore.timerSnapshotFlow

    override fun observeTasks(): Flow<List<TaskItem>> =
        taskDao.observeAll().map { entities ->
            entities.map { entity ->
                TaskItem(
                    id = entity.id,
                    title = entity.title,
                    notes = entity.notes,
                    priority = enumValueOrDefault(entity.priority, TaskPriority.MEDIUM),
                    category = enumValueOrDefault(entity.category, TaskCategory.STUDY),
                    estimatedPomodoros = entity.estimatedPomodoros,
                    completedPomodoros = entity.completedPomodoros,
                    completed = entity.completed,
                    createdAtMillis = entity.createdAtMillis,
                )
            }
        }

    override fun observeSessions(): Flow<List<FocusSession>> =
        sessionDao.observeAll().map { entities ->
            entities.map { entity ->
                FocusSession(
                    id = entity.id,
                    sessionType = enumValueOrDefault(entity.sessionType, SessionType.FOCUS),
                    durationMinutes = entity.durationMinutes,
                    pointsEarned = entity.pointsEarned,
                    taskId = entity.taskId,
                    taskTitle = entity.taskTitle,
                    dateKey = entity.dateKey,
                    completedAtMillis = entity.completedAtMillis,
                )
            }
        }

    override suspend fun completeOnboarding() {
        prefsStore.setOnboardingCompleted(true)
    }

    override suspend fun getTimerSnapshot(): PersistedTimerSnapshot =
        prefsStore.timerSnapshotFlow.first()

    override suspend fun saveTimerSnapshot(snapshot: PersistedTimerSnapshot) {
        prefsStore.saveTimerSnapshot(snapshot)
    }

    override suspend fun addTask(
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
    ) {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return
        taskDao.insert(
            TaskEntity(
                title = cleanTitle,
                notes = notes.trim().take(400),
                priority = priority.name,
                category = category.name,
                estimatedPomodoros = estimatedPomodoros.coerceIn(1, 20),
                completedPomodoros = 0,
                completed = false,
            )
        )
    }

    override suspend fun updateTask(
        taskId: Long,
        title: String,
        notes: String,
        priority: TaskPriority,
        category: TaskCategory,
        estimatedPomodoros: Int,
        completed: Boolean,
        completedPomodoros: Int,
        createdAtMillis: Long,
    ) {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return
        taskDao.update(
            TaskEntity(
                id = taskId,
                title = cleanTitle,
                notes = notes.trim().take(400),
                priority = priority.name,
                category = category.name,
                estimatedPomodoros = estimatedPomodoros.coerceIn(1, 20),
                completedPomodoros = completedPomodoros,
                completed = completed,
                createdAtMillis = createdAtMillis,
            )
        )
    }

    override suspend fun toggleTaskCompleted(taskId: Long, completed: Boolean) {
        taskDao.setCompleted(taskId, completed)
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteById(taskId)
    }

    override suspend fun updateSettings(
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
        prefsStore.updateSettings(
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
    }

    override suspend fun unlockOrEquipAccessory(accessory: PuppyAccessory): Result<String> {
        var message = ""
        var failure: Throwable? = null
        prefsStore.updateRewardState { current ->
            val unlocked = accessory in current.unlockedAccessories
            if (!unlocked && current.points < accessory.costPoints) {
                failure = IllegalStateException("Need ${accessory.costPoints} treats to unlock ${accessory.title}!")
                return@updateRewardState current
            }
            val nextUnlocked = current.unlockedAccessories + accessory
            val nextPoints = if (unlocked) current.points else current.points - accessory.costPoints
            val nextAchievements = checkStylistAchievement(
                current.unlockedAchievements,
                nextUnlocked,
                current.unlockedDecorations,
            )
            message = if (unlocked) "Equipped ${accessory.title}!" else "Unlocked & equipped ${accessory.title}!"
            current.copy(
                points = nextPoints,
                equippedAccessory = accessory,
                unlockedAccessories = nextUnlocked,
                unlockedAchievements = nextAchievements,
            )
        }
        return failure?.let { Result.failure(it) } ?: Result.success(message)
    }

    override suspend fun unlockOrEquipOutfit(outfit: PuppyOutfit): Result<String> {
        var message = ""
        var failure: Throwable? = null
        prefsStore.updateRewardState { current ->
            val unlocked = outfit in current.unlockedOutfits
            if (!unlocked && current.points < outfit.costPoints) {
                failure = IllegalStateException("Need ${outfit.costPoints} treats to unlock ${outfit.title}!")
                return@updateRewardState current
            }
            val nextUnlocked = current.unlockedOutfits + outfit
            val nextPoints = if (unlocked) current.points else current.points - outfit.costPoints
            message = if (unlocked) "Put on ${outfit.title}!" else "Unlocked ${outfit.title}!"
            current.copy(
                points = nextPoints,
                equippedOutfit = outfit,
                unlockedOutfits = nextUnlocked,
            )
        }
        return failure?.let { Result.failure(it) } ?: Result.success(message)
    }

    override suspend fun unlockOrToggleDecoration(decoration: RoomDecoration): Result<String> {
        var message = ""
        var failure: Throwable? = null
        prefsStore.updateRewardState { current ->
            val unlocked = decoration in current.unlockedDecorations
            if (!unlocked && current.points < decoration.costPoints) {
                failure = IllegalStateException("Need ${decoration.costPoints} treats to unlock ${decoration.title}!")
                return@updateRewardState current
            }
            val nextUnlocked = current.unlockedDecorations + decoration
            val nextPoints = if (unlocked) current.points else current.points - decoration.costPoints
            val nextActive = if (!unlocked) {
                current.activeDecorations + decoration
            } else if (decoration in current.activeDecorations) {
                current.activeDecorations - decoration
            } else {
                current.activeDecorations + decoration
            }
            val nextAchievements = checkStylistAchievement(
                current.unlockedAchievements,
                current.unlockedAccessories,
                nextUnlocked,
            )
            message = when {
                !unlocked -> "Placed ${decoration.title} in your room!"
                decoration in nextActive -> "Placed ${decoration.title}!"
                else -> "Put away ${decoration.title}"
            }
            current.copy(
                points = nextPoints,
                activeDecorations = nextActive,
                unlockedDecorations = nextUnlocked,
                unlockedAchievements = nextAchievements,
            )
        }
        return failure?.let { Result.failure(it) } ?: Result.success(message)
    }

    override suspend fun unlockOrEquipRoom(room: StudyRoom): Result<String> {
        var message = ""
        var failure: Throwable? = null
        prefsStore.updateRewardState { current ->
            val unlocked = room in current.unlockedRooms
            if (!unlocked && current.points < room.costPoints) {
                failure = IllegalStateException("Need ${room.costPoints} treats to unlock ${room.title}!")
                return@updateRewardState current
            }
            val nextUnlocked = current.unlockedRooms + room
            val nextPoints = if (unlocked) current.points else current.points - room.costPoints
            message = if (unlocked) "Moved to ${room.title}!" else "Unlocked ${room.title}!"
            current.copy(
                points = nextPoints,
                equippedRoom = room,
                unlockedRooms = nextUnlocked,
            )
        }
        return failure?.let { Result.failure(it) } ?: Result.success(message)
    }

    override suspend fun recordCompletedSession(
        sessionType: SessionType,
        durationMinutes: Int,
        activeTask: TaskItem?,
        todayFocusMinutesAfterSession: Int,
    ): SessionRewardSummary {
        val safeMinutes = durationMinutes.coerceIn(1, 180)
        val basePoints = if (sessionType == SessionType.FOCUS) {
            (safeMinutes + 5).coerceIn(10, 500)
        } else {
            sessionType.pointsReward
        }
        val todayKey = formatDateKey(Date())

        sessionDao.insert(
            FocusSessionEntity(
                sessionType = sessionType.name,
                durationMinutes = safeMinutes,
                pointsEarned = basePoints,
                taskId = activeTask?.id ?: 0L,
                taskTitle = activeTask?.title ?: "",
                dateKey = todayKey,
            )
        )

        if (sessionType == SessionType.FOCUS && activeTask != null && activeTask.id > 0L) {
            taskDao.incrementPomodoro(activeTask.id)
        }

        val newlyUnlocked = mutableListOf<PuppyAchievement>()
        var totalPointsEarned = basePoints
        var puppyName = "Mochi"
        var totalSessionsNow = 1

        prefsStore.updateRewardState { current ->
            puppyName = current.puppyName
            if (sessionType != SessionType.FOCUS) {
                return@updateRewardState current.copy(points = current.points + basePoints)
            }

            val yesterdayKey = formatYesterdayKey()
            val nextStreak = when (current.lastFocusDate) {
                todayKey -> current.currentStreakDays.coerceAtLeast(1)
                yesterdayKey -> current.currentStreakDays + 1
                else -> 1
            }
            val nextBestStreak = maxOf(current.bestStreakDays, nextStreak)
            val nextTotalSessions = current.totalCompletedSessions + 1
            val nextTotalMinutes = current.totalFocusMinutes + safeMinutes
            totalSessionsNow = nextTotalSessions

            val achievements = current.unlockedAchievements.toMutableSet()
            fun grantIf(ach: PuppyAchievement, condition: Boolean) {
                if (condition && achievements.add(ach)) {
                    newlyUnlocked.add(ach)
                }
            }
            grantIf(PuppyAchievement.FIRST_SESSION, nextTotalSessions >= 1)
            grantIf(PuppyAchievement.FIVE_SESSIONS, nextTotalSessions >= 5)
            grantIf(PuppyAchievement.TEN_SESSIONS, nextTotalSessions >= 10)
            grantIf(PuppyAchievement.HUNDRED_MINUTES, nextTotalMinutes >= 100)
            grantIf(PuppyAchievement.STREAK_3, nextStreak >= 3)
            grantIf(PuppyAchievement.DAILY_GOAL_HERO, todayFocusMinutesAfterSession >= current.dailyGoalMinutes)

            val bonus = newlyUnlocked.sumOf { it.badgePoints }
            totalPointsEarned = basePoints + bonus

            current.copy(
                points = current.points + totalPointsEarned,
                totalFocusMinutes = nextTotalMinutes,
                totalCompletedSessions = nextTotalSessions,
                currentStreakDays = nextStreak,
                bestStreakDays = nextBestStreak,
                lastFocusDate = todayKey,
                unlockedAchievements = achievements,
            )
        }

        val message = if (sessionType == SessionType.FOCUS) {
            val phrases = listOf(
                "$puppyName is doing happy hops! +$totalPointsEarned treats!",
                "So proud of you! $puppyName earned $totalPointsEarned treats!",
                "Cozy focus complete! Ready for a relaxing break?",
            )
            phrases[totalSessionsNow % phrases.size]
        } else {
            "$puppyName is refreshed and ready to study again!"
        }

        return SessionRewardSummary(
            sessionType = sessionType,
            minutesCompleted = safeMinutes,
            pointsEarned = totalPointsEarned,
            newAchievements = newlyUnlocked,
            encouragingMessage = message,
        )
    }

    private fun checkStylistAchievement(
        existing: Set<PuppyAchievement>,
        accessories: Set<PuppyAccessory>,
        decorations: Set<RoomDecoration>,
    ): Set<PuppyAchievement> {
        val count = accessories.count { it != PuppyAccessory.NONE } + decorations.size
        return if (count >= 3) existing + PuppyAchievement.DECOR_COLLECTOR else existing
    }

    companion object {
        fun formatDateKey(date: Date): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

        fun formatYesterdayKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return formatDateKey(cal.time)
        }
    }
}
