package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BackgroundTheme
import com.example.data.model.PersistedTimerSnapshot
import com.example.data.model.PuppyAccessory
import com.example.data.model.PuppyAchievement
import com.example.data.model.PuppyOutfit
import com.example.data.model.RoomDecoration
import com.example.data.model.SessionType
import com.example.data.model.SoundChoice
import com.example.data.model.StudyRoom
import com.example.data.model.UserPreferences
import com.example.data.model.enumValueOrDefault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pawFocusDataStore: DataStore<Preferences> by preferencesDataStore(name = "pawfocus_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val GREETING_NAME = stringPreferencesKey("greeting_name")
        val PUPPY_NAME = stringPreferencesKey("puppy_name")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
        val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
        val SESSIONS_UNTIL_LONG = intPreferencesKey("sessions_until_long")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SELECTED_SOUND = stringPreferencesKey("selected_sound")
        val BACKGROUND_THEME = stringPreferencesKey("background_theme")

        val POINTS = intPreferencesKey("points")
        val TOTAL_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")
        val TOTAL_COMPLETED_SESSIONS = intPreferencesKey("total_completed_sessions")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_FOCUS_DATE = stringPreferencesKey("last_focus_date")

        val EQUIPPED_ACCESSORY = stringPreferencesKey("equipped_accessory")
        val EQUIPPED_OUTFIT = stringPreferencesKey("equipped_outfit")
        val EQUIPPED_ROOM = stringPreferencesKey("equipped_room")
        val ACTIVE_DECORATIONS = stringSetPreferencesKey("active_decorations")
        val UNLOCKED_ACCESSORIES = stringSetPreferencesKey("unlocked_accessories")
        val UNLOCKED_OUTFITS = stringSetPreferencesKey("unlocked_outfits")
        val UNLOCKED_DECORATIONS = stringSetPreferencesKey("unlocked_decorations")
        val UNLOCKED_ROOMS = stringSetPreferencesKey("unlocked_rooms")
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievements")

        // Persistent timer state
        val TIMER_SESSION_TYPE = stringPreferencesKey("timer_session_type")
        val TIMER_TOTAL_SECONDS = intPreferencesKey("timer_total_seconds")
        val TIMER_REMAINING_SECONDS = intPreferencesKey("timer_remaining_seconds")
        val TIMER_IS_RUNNING = booleanPreferencesKey("timer_is_running")
        val TIMER_HAS_STARTED = booleanPreferencesKey("timer_has_started")
        val TIMER_TARGET_END_EPOCH = longPreferencesKey("timer_target_end_epoch")
        val TIMER_COMPLETED_CYCLE = intPreferencesKey("timer_completed_cycle")
        val TIMER_SELECTED_TASK_ID = longPreferencesKey("timer_selected_task_id")

        // Onboarding state
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.pawFocusDataStore.data.map { prefs ->
        prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.pawFocusDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    val preferencesFlow: Flow<UserPreferences> = context.pawFocusDataStore.data.map { prefs ->
        UserPreferences(
            greetingName = prefs[Keys.GREETING_NAME] ?: "Study Buddy",
            puppyName = prefs[Keys.PUPPY_NAME] ?: "Mochi",
            focusMinutes = prefs[Keys.FOCUS_MINUTES] ?: 25,
            shortBreakMinutes = prefs[Keys.SHORT_BREAK_MINUTES] ?: 5,
            longBreakMinutes = prefs[Keys.LONG_BREAK_MINUTES] ?: 15,
            sessionsUntilLongBreak = prefs[Keys.SESSIONS_UNTIL_LONG] ?: 4,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 100,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            selectedSound = enumValueOrDefault(prefs[Keys.SELECTED_SOUND] ?: "", SoundChoice.CHIME),
            backgroundTheme = enumValueOrDefault(prefs[Keys.BACKGROUND_THEME] ?: "", BackgroundTheme.WARM_CREAM),
            points = prefs[Keys.POINTS] ?: 0,
            totalFocusMinutes = prefs[Keys.TOTAL_FOCUS_MINUTES] ?: 0,
            totalCompletedSessions = prefs[Keys.TOTAL_COMPLETED_SESSIONS] ?: 0,
            currentStreakDays = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreakDays = prefs[Keys.BEST_STREAK] ?: 0,
            lastFocusDate = prefs[Keys.LAST_FOCUS_DATE] ?: "",
            equippedAccessory = enumValueOrDefault(prefs[Keys.EQUIPPED_ACCESSORY] ?: "", PuppyAccessory.PINK_BOW),
            equippedOutfit = enumValueOrDefault(prefs[Keys.EQUIPPED_OUTFIT] ?: "", PuppyOutfit.NONE),
            equippedRoom = enumValueOrDefault(prefs[Keys.EQUIPPED_ROOM] ?: "", StudyRoom.BEDROOM),
            activeDecorations = (prefs[Keys.ACTIVE_DECORATIONS] ?: emptySet())
                .mapNotNull { raw -> RoomDecoration.entries.firstOrNull { it.name == raw } }
                .toSet(),
            unlockedAccessories = (prefs[Keys.UNLOCKED_ACCESSORIES] ?: setOf(PuppyAccessory.NONE.name, PuppyAccessory.PINK_BOW.name))
                .mapNotNull { raw -> PuppyAccessory.entries.firstOrNull { it.name == raw } }
                .toSet() + setOf(PuppyAccessory.NONE, PuppyAccessory.PINK_BOW),
            unlockedOutfits = (prefs[Keys.UNLOCKED_OUTFITS] ?: setOf(PuppyOutfit.NONE.name))
                .mapNotNull { raw -> PuppyOutfit.entries.firstOrNull { it.name == raw } }
                .toSet() + setOf(PuppyOutfit.NONE),
            unlockedDecorations = (prefs[Keys.UNLOCKED_DECORATIONS] ?: emptySet())
                .mapNotNull { raw -> RoomDecoration.entries.firstOrNull { it.name == raw } }
                .toSet(),
            unlockedRooms = (prefs[Keys.UNLOCKED_ROOMS] ?: setOf(StudyRoom.BEDROOM.name))
                .mapNotNull { raw -> StudyRoom.entries.firstOrNull { it.name == raw } }
                .toSet() + setOf(StudyRoom.BEDROOM),
            unlockedAchievements = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet())
                .mapNotNull { raw -> PuppyAchievement.entries.firstOrNull { it.name == raw } }
                .toSet(),
        )
    }

    val timerSnapshotFlow: Flow<PersistedTimerSnapshot> = context.pawFocusDataStore.data.map { prefs ->
        PersistedTimerSnapshot(
            sessionType = enumValueOrDefault(prefs[Keys.TIMER_SESSION_TYPE] ?: "", SessionType.FOCUS),
            totalSeconds = prefs[Keys.TIMER_TOTAL_SECONDS] ?: (25 * 60),
            remainingSeconds = prefs[Keys.TIMER_REMAINING_SECONDS] ?: (25 * 60),
            isRunning = prefs[Keys.TIMER_IS_RUNNING] ?: false,
            hasStarted = prefs[Keys.TIMER_HAS_STARTED] ?: false,
            targetEndEpochMillis = prefs[Keys.TIMER_TARGET_END_EPOCH] ?: 0L,
            completedFocusInCycle = prefs[Keys.TIMER_COMPLETED_CYCLE] ?: 0,
            selectedTaskId = prefs[Keys.TIMER_SELECTED_TASK_ID] ?: 0L,
        )
    }

    suspend fun saveTimerSnapshot(snapshot: PersistedTimerSnapshot) {
        context.pawFocusDataStore.edit { prefs ->
            prefs[Keys.TIMER_SESSION_TYPE] = snapshot.sessionType.name
            prefs[Keys.TIMER_TOTAL_SECONDS] = snapshot.totalSeconds
            prefs[Keys.TIMER_REMAINING_SECONDS] = snapshot.remainingSeconds
            prefs[Keys.TIMER_IS_RUNNING] = snapshot.isRunning
            prefs[Keys.TIMER_HAS_STARTED] = snapshot.hasStarted
            prefs[Keys.TIMER_TARGET_END_EPOCH] = snapshot.targetEndEpochMillis
            prefs[Keys.TIMER_COMPLETED_CYCLE] = snapshot.completedFocusInCycle
            prefs[Keys.TIMER_SELECTED_TASK_ID] = snapshot.selectedTaskId
        }
    }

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
    ) {
        context.pawFocusDataStore.edit { prefs ->
            prefs[Keys.GREETING_NAME] = greetingName.trim().take(30).ifBlank { "Study Buddy" }
            prefs[Keys.PUPPY_NAME] = puppyName.trim().take(30).ifBlank { "Mochi" }
            prefs[Keys.FOCUS_MINUTES] = focusMinutes.coerceIn(5, 120)
            prefs[Keys.SHORT_BREAK_MINUTES] = shortBreakMinutes.coerceIn(1, 30)
            prefs[Keys.LONG_BREAK_MINUTES] = longBreakMinutes.coerceIn(5, 60)
            prefs[Keys.SESSIONS_UNTIL_LONG] = sessionsUntilLongBreak.coerceIn(2, 8)
            prefs[Keys.DAILY_GOAL_MINUTES] = dailyGoalMinutes.coerceIn(15, 480)
            prefs[Keys.SOUND_ENABLED] = soundEnabled
            prefs[Keys.SELECTED_SOUND] = selectedSound.name
            prefs[Keys.BACKGROUND_THEME] = backgroundTheme.name
        }
    }

    suspend fun updateRewardState(transform: (UserPreferences) -> UserPreferences) {
        context.pawFocusDataStore.edit { prefs ->
            val current = UserPreferences(
                points = prefs[Keys.POINTS] ?: 0,
                totalFocusMinutes = prefs[Keys.TOTAL_FOCUS_MINUTES] ?: 0,
                totalCompletedSessions = prefs[Keys.TOTAL_COMPLETED_SESSIONS] ?: 0,
                currentStreakDays = prefs[Keys.CURRENT_STREAK] ?: 0,
                bestStreakDays = prefs[Keys.BEST_STREAK] ?: 0,
                lastFocusDate = prefs[Keys.LAST_FOCUS_DATE] ?: "",
                dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 100,
                puppyName = prefs[Keys.PUPPY_NAME] ?: "Mochi",
                equippedAccessory = enumValueOrDefault(prefs[Keys.EQUIPPED_ACCESSORY] ?: "", PuppyAccessory.PINK_BOW),
                equippedOutfit = enumValueOrDefault(prefs[Keys.EQUIPPED_OUTFIT] ?: "", PuppyOutfit.NONE),
                equippedRoom = enumValueOrDefault(prefs[Keys.EQUIPPED_ROOM] ?: "", StudyRoom.BEDROOM),
                activeDecorations = (prefs[Keys.ACTIVE_DECORATIONS] ?: emptySet())
                    .mapNotNull { raw -> RoomDecoration.entries.firstOrNull { it.name == raw } }
                    .toSet(),
                unlockedAccessories = (prefs[Keys.UNLOCKED_ACCESSORIES] ?: setOf(PuppyAccessory.NONE.name, PuppyAccessory.PINK_BOW.name))
                    .mapNotNull { raw -> PuppyAccessory.entries.firstOrNull { it.name == raw } }
                    .toSet() + setOf(PuppyAccessory.NONE, PuppyAccessory.PINK_BOW),
                unlockedOutfits = (prefs[Keys.UNLOCKED_OUTFITS] ?: setOf(PuppyOutfit.NONE.name))
                    .mapNotNull { raw -> PuppyOutfit.entries.firstOrNull { it.name == raw } }
                    .toSet() + setOf(PuppyOutfit.NONE),
                unlockedDecorations = (prefs[Keys.UNLOCKED_DECORATIONS] ?: emptySet())
                    .mapNotNull { raw -> RoomDecoration.entries.firstOrNull { it.name == raw } }
                    .toSet(),
                unlockedRooms = (prefs[Keys.UNLOCKED_ROOMS] ?: setOf(StudyRoom.BEDROOM.name))
                    .mapNotNull { raw -> StudyRoom.entries.firstOrNull { it.name == raw } }
                    .toSet() + setOf(StudyRoom.BEDROOM),
                unlockedAchievements = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet())
                    .mapNotNull { raw -> PuppyAchievement.entries.firstOrNull { it.name == raw } }
                    .toSet(),
            )
            val next = transform(current)
            prefs[Keys.POINTS] = next.points
            prefs[Keys.TOTAL_FOCUS_MINUTES] = next.totalFocusMinutes
            prefs[Keys.TOTAL_COMPLETED_SESSIONS] = next.totalCompletedSessions
            prefs[Keys.CURRENT_STREAK] = next.currentStreakDays
            prefs[Keys.BEST_STREAK] = next.bestStreakDays
            prefs[Keys.LAST_FOCUS_DATE] = next.lastFocusDate
            prefs[Keys.EQUIPPED_ACCESSORY] = next.equippedAccessory.name
            prefs[Keys.EQUIPPED_OUTFIT] = next.equippedOutfit.name
            prefs[Keys.EQUIPPED_ROOM] = next.equippedRoom.name
            prefs[Keys.ACTIVE_DECORATIONS] = next.activeDecorations.map { it.name }.toSet()
            prefs[Keys.UNLOCKED_ACCESSORIES] = next.unlockedAccessories.map { it.name }.toSet()
            prefs[Keys.UNLOCKED_OUTFITS] = next.unlockedOutfits.map { it.name }.toSet()
            prefs[Keys.UNLOCKED_DECORATIONS] = next.unlockedDecorations.map { it.name }.toSet()
            prefs[Keys.UNLOCKED_ROOMS] = next.unlockedRooms.map { it.name }.toSet()
            prefs[Keys.UNLOCKED_ACHIEVEMENTS] = next.unlockedAchievements.map { it.name }.toSet()
        }
    }
}
