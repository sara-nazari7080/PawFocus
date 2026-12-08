package com.example.data.model

enum class SessionType(val label: String, val pointsReward: Int) {
    FOCUS("Focus", 25),
    SHORT_BREAK("Short Break", 5),
    LONG_BREAK("Long Break", 10),
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

enum class TaskCategory(val label: String) {
    STUDY("Study"),
    WORK("Work"),
    READING("Reading"),
    CREATIVE("Creative"),
    WELLNESS("Wellness"),
}

enum class SoundChoice(val label: String, val description: String) {
    BELL("Soft Bell", "Warm single chime"),
    CHIME("Wind Chime", "Gentle ascending notes"),
    CHIRP("Morning Chirp", "Cheerful double tone"),
    SPARKLE("Starlight", "Bright celebratory chord"),
}

enum class BackgroundTheme(val label: String) {
    WARM_CREAM("Warm Cream"),
    STRAWBERRY_MILK("Strawberry Milk"),
    PEACH_LATTE("Peach Latte"),
    BUTTER_CLOUD("Butter Cloud"),
    SOFT_LAVENDER("Soft Lavender"),
}

enum class PuppyAccessory(
    val title: String,
    val costPoints: Int,
    val description: String,
) {
    NONE("Natural Look", 0, "Fluffy ears without accessories"),
    PINK_BOW("Pink Ribbon Bow", 0, "A sweet dusty-pink stationery bow"),
    TINY_HEADPHONES("Pastel Headphones", 45, "Cozy lo-fi study headphones"),
    PEACH_SCARF("Peach Knit Scarf", 65, "Soft knitted scarf for chilly mornings"),
    DAISY_CROWN("Daisy Flower Crown", 90, "Hand-picked spring garden daisies"),
    SCHOLAR_GLASSES("Round Study Glasses", 115, "Tiny warm-gold reading specs"),
    STAR_BERET("Butter Star Beret", 140, "Cozy lavender beret with a star pin"),
}

enum class PuppyOutfit(
    val title: String,
    val costPoints: Int,
    val description: String,
) {
    NONE("Fluffy Coat", 0, "Soft warm cream fur"),
    STRAWBERRY_KNIT("Strawberry Sweater", 55, "Dusty pink cozy knit sweater"),
    PEACH_CARDIGAN("Peach Cardigan", 85, "Warm study cardigan with tiny buttons"),
    LAVENDER_CAPE("Starlight Cape", 125, "Dreamy lavender cape with stars"),
}

enum class RoomDecoration(
    val title: String,
    val costPoints: Int,
    val description: String,
) {
    COZY_RUG("Fluffy Heart Rug", 35, "Soft dusty-pink rug under your puppy"),
    DESK_PLANT("Sprout Pot", 50, "Happy little succulent on the floor"),
    FAIRY_LIGHTS("Star String Lights", 75, "Butter-yellow glowing star bunting"),
    STAR_PILLOW("Cloud Cushion", 95, "Extra plush lavender cushion for naps"),
}

enum class StudyRoom(
    val title: String,
    val costPoints: Int,
    val description: String,
) {
    BEDROOM("Cozy Study Bedroom", 0, "Warm cream walls and pastel pillows"),
    CAFE("Sunny Bakery Cafe", 80, "Peach awning, teacup, and study nook"),
    GARDEN("Sakura Cloud Garden", 140, "Cherry petals, butter stars, and daisies"),
}

enum class PuppyAchievement(
    val title: String,
    val description: String,
    val badgePoints: Int,
) {
    FIRST_SESSION("First Pawprint", "Complete your first focus session", 15),
    FIVE_SESSIONS("Steady Study Pal", "Complete 5 focus sessions", 30),
    TEN_SESSIONS("Honor Roll Pup", "Complete 10 focus sessions", 50),
    HUNDRED_MINUTES("Cozy Scholar", "Reach 100 total focus minutes", 40),
    STREAK_3("3-Day Streak", "Focus 3 days in a row", 45),
    DAILY_GOAL_HERO("Daily Goal Star", "Meet your daily focus goal", 35),
    DECOR_COLLECTOR("Cozy Stylist", "Unlock 3 or more accessories or decorations", 30),
}

inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String, default: T): T {
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
}

data class UserPreferences(
    val greetingName: String = "Study Buddy",
    val puppyName: String = "Mochi",
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsUntilLongBreak: Int = 4,
    val dailyGoalMinutes: Int = 100,
    val soundEnabled: Boolean = true,
    val selectedSound: SoundChoice = SoundChoice.CHIME,
    val backgroundTheme: BackgroundTheme = BackgroundTheme.WARM_CREAM,
    val points: Int = 0,
    val totalFocusMinutes: Int = 0,
    val totalCompletedSessions: Int = 0,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val lastFocusDate: String = "",
    val equippedAccessory: PuppyAccessory = PuppyAccessory.PINK_BOW,
    val equippedOutfit: PuppyOutfit = PuppyOutfit.NONE,
    val equippedRoom: StudyRoom = StudyRoom.BEDROOM,
    val activeDecorations: Set<RoomDecoration> = emptySet(),
    val unlockedAccessories: Set<PuppyAccessory> = setOf(PuppyAccessory.NONE, PuppyAccessory.PINK_BOW),
    val unlockedOutfits: Set<PuppyOutfit> = setOf(PuppyOutfit.NONE),
    val unlockedDecorations: Set<RoomDecoration> = emptySet(),
    val unlockedRooms: Set<StudyRoom> = setOf(StudyRoom.BEDROOM),
    val unlockedAchievements: Set<PuppyAchievement> = emptySet(),
) {
    val puppyLevel: Int
        get() = ((totalFocusMinutes / 60) + 1).coerceAtLeast(1)

    val puppyStageLabel: String
        get() = when {
            totalCompletedSessions >= 25 -> "Master Scholar Pup"
            totalCompletedSessions >= 12 -> "Dedicated Study Pup"
            totalCompletedSessions >= 5 -> "Curious Explorer Pup"
            totalCompletedSessions >= 1 -> "Cozy Beginner Pup"
            else -> "Sleepy Nap Pup"
        }
}

data class PersistedTimerSnapshot(
    val sessionType: SessionType = SessionType.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val hasStarted: Boolean = false,
    val targetEndEpochMillis: Long = 0L,
    val completedFocusInCycle: Int = 0,
    val selectedTaskId: Long = 0L,
)

data class TaskItem(
    val id: Long = 0L,
    val title: String,
    val notes: String,
    val priority: TaskPriority,
    val category: TaskCategory,
    val estimatedPomodoros: Int,
    val completedPomodoros: Int,
    val completed: Boolean,
    val createdAtMillis: Long,
)

data class FocusSession(
    val id: Long = 0L,
    val sessionType: SessionType,
    val durationMinutes: Int,
    val pointsEarned: Int,
    val taskId: Long,
    val taskTitle: String,
    val dateKey: String,
    val completedAtMillis: Long,
)

data class SessionRewardSummary(
    val sessionType: SessionType,
    val minutesCompleted: Int,
    val pointsEarned: Int,
    val newAchievements: List<PuppyAchievement>,
    val encouragingMessage: String,
)
