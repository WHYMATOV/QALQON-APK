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
import com.example.data.model.KnownDistractingApps
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "qalqon_prefs")

data class UserStats(
    val xp: Int = 0,
    val streakDays: Int = 0,
    val lastStudyDate: String = "",
    val dailyLessonsToday: Int = 0,
    val dailyGoal: Int = 3,
    val totalLessonsCompleted: Int = 0,
    val totalWordsLearned: Int = 0,
    val shieldEnabled: Boolean = true,
    val strictMode: Boolean = true,
    val graceMinutesPerLesson: Int = 15,
    val unlockedUntilMs: Long = 0L,
    val lastUnlockedAppName: String = "",
    val blockedPackages: Set<String> = KnownDistractingApps.presets
        .filter { it.defaultBlocked }
        .map { it.packageName }
        .toSet(),
    val autoSyncEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val lastSyncTimestampMs: Long = 0L,
    val lastSyncMessage: String = "Hali sinxronizatsiya qilinmagan",
    val downloadedAiLessons: Int = 0
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val XP = intPreferencesKey("xp")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STUDY_DATE = stringPreferencesKey("last_study_date")
        val DAILY_LESSONS_TODAY = intPreferencesKey("daily_lessons_today")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val TOTAL_LESSONS = intPreferencesKey("total_lessons")
        val TOTAL_WORDS = intPreferencesKey("total_words")
        val SHIELD_ENABLED = booleanPreferencesKey("shield_enabled")
        val STRICT_MODE = booleanPreferencesKey("strict_mode")
        val GRACE_MINUTES = intPreferencesKey("grace_minutes")
        val UNLOCKED_UNTIL_MS = longPreferencesKey("unlocked_until_ms")
        val LAST_UNLOCKED_APP = stringPreferencesKey("last_unlocked_app")
        val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val LAST_SYNC_MSG = stringPreferencesKey("last_sync_msg")
        val DOWNLOADED_AI_COUNT = intPreferencesKey("downloaded_ai_count")
    }

    private val defaultBlocked = KnownDistractingApps.presets
        .filter { it.defaultBlocked }
        .map { it.packageName }
        .toSet()

    val userStatsFlow: Flow<UserStats> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        val storedDate = prefs[Keys.LAST_STUDY_DATE] ?: ""
        val dailyCount = if (storedDate == today) prefs[Keys.DAILY_LESSONS_TODAY] ?: 0 else 0

        UserStats(
            xp = prefs[Keys.XP] ?: 0,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastStudyDate = storedDate,
            dailyLessonsToday = dailyCount,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 3,
            totalLessonsCompleted = prefs[Keys.TOTAL_LESSONS] ?: 0,
            totalWordsLearned = prefs[Keys.TOTAL_WORDS] ?: 0,
            shieldEnabled = prefs[Keys.SHIELD_ENABLED] ?: true,
            strictMode = prefs[Keys.STRICT_MODE] ?: true,
            graceMinutesPerLesson = prefs[Keys.GRACE_MINUTES] ?: 15,
            unlockedUntilMs = prefs[Keys.UNLOCKED_UNTIL_MS] ?: 0L,
            lastUnlockedAppName = prefs[Keys.LAST_UNLOCKED_APP] ?: "",
            blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: defaultBlocked,
            autoSyncEnabled = prefs[Keys.AUTO_SYNC] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            lastSyncTimestampMs = prefs[Keys.LAST_SYNC_MS] ?: 0L,
            lastSyncMessage = prefs[Keys.LAST_SYNC_MSG] ?: "Oflayn darslar tayyor",
            downloadedAiLessons = prefs[Keys.DOWNLOADED_AI_COUNT] ?: 0
        )
    }

    suspend fun getSnapshot(): UserStats = userStatsFlow.first()

    suspend fun recordLessonCompletion(
        earnedXp: Int,
        wordsCount: Int,
        grantGraceWindow: Boolean,
        unlockedAppName: String = ""
    ): Long {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val yesterdayStr = today.minusDays(1).toString()
        var newUnlockTimestamp = 0L

        context.dataStore.edit { prefs ->
            val currentXp = prefs[Keys.XP] ?: 0
            val lastDate = prefs[Keys.LAST_STUDY_DATE] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val prevDaily = if (lastDate == todayStr) (prefs[Keys.DAILY_LESSONS_TODAY] ?: 0) else 0

            val nextStreak = when (lastDate) {
                todayStr -> maxOf(1, currentStreak)
                yesterdayStr -> currentStreak + 1
                else -> 1
            }

            prefs[Keys.XP] = currentXp + earnedXp
            prefs[Keys.STREAK_DAYS] = nextStreak
            prefs[Keys.LAST_STUDY_DATE] = todayStr
            prefs[Keys.DAILY_LESSONS_TODAY] = prevDaily + 1
            prefs[Keys.TOTAL_LESSONS] = (prefs[Keys.TOTAL_LESSONS] ?: 0) + 1
            prefs[Keys.TOTAL_WORDS] = (prefs[Keys.TOTAL_WORDS] ?: 0) + wordsCount

            if (grantGraceWindow) {
                val graceMins = prefs[Keys.GRACE_MINUTES] ?: 15
                newUnlockTimestamp = System.currentTimeMillis() + graceMins * 60_000L
                prefs[Keys.UNLOCKED_UNTIL_MS] = newUnlockTimestamp
                if (unlockedAppName.isNotBlank()) {
                    prefs[Keys.LAST_UNLOCKED_APP] = unlockedAppName
                }
            }
        }
        return newUnlockTimestamp
    }

    suspend fun setShieldEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHIELD_ENABLED] = enabled }
    }

    suspend fun setStrictMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STRICT_MODE] = enabled }
    }

    suspend fun setGraceMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.GRACE_MINUTES] = minutes }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal }
    }

    suspend fun lockImmediately() {
        context.dataStore.edit { it[Keys.UNLOCKED_UNTIL_MS] = 0L }
    }

    suspend fun toggleBlockedPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.BLOCKED_PACKAGES] ?: defaultBlocked).toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.BLOCKED_PACKAGES] = current
        }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun updateSyncMetadata(message: String, aiDelta: Int = 0) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MS] = System.currentTimeMillis()
            prefs[Keys.LAST_SYNC_MSG] = message
            if (aiDelta > 0) {
                prefs[Keys.DOWNLOADED_AI_COUNT] = (prefs[Keys.DOWNLOADED_AI_COUNT] ?: 0) + aiDelta
            }
        }
    }
}
