package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.QalqonApp
import com.example.data.local.AppDatabase
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserStats
import com.example.data.model.Lesson
import com.example.data.sync.SyncState
import com.example.system.FocusMonitorService
import com.example.system.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as QalqonApp
    private val dao = app.database.lessonDao()
    private val prefs = app.prefs
    private val syncManager = app.syncManager

    val lessons: StateFlow<List<Lesson>> = dao.observeAllLessons()
        .map { entities -> entities.mapNotNull { AppDatabase.fromEntity(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStats: StateFlow<UserStats> = prefs.userStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStats())

    val syncState: StateFlow<SyncState> = syncManager.syncState

    val pendingSyncCount: StateFlow<Int> = dao.observePendingSyncCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentSyncEvents: StateFlow<List<SyncQueueEntity>> = dao.observeRecentSyncEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedFilter = MutableStateFlow("Barchasi")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    init {
        viewModelScope.launch {
            syncManager.seedDatabaseIfNeeded()
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun clearNotice() {
        _uiNotice.value = null
    }

    fun speakRussian(text: String, slow: Boolean = false) {
        app.speaker.speak(text, slow)
    }

    fun triggerSync(fetchNewLesson: Boolean) {
        viewModelScope.launch {
            val result = syncManager.syncNow(forceFetchNewLesson = fetchNewLesson)
            result.onSuccess { msg ->
                _uiNotice.value = msg
            }.onFailure { err ->
                _uiNotice.value = err.localizedMessage ?: "Sinxronizatsiya xatoligi"
            }
        }
    }

    fun completeLesson(
        lesson: Lesson,
        accuracy: Int,
        grantGrace: Boolean,
        unlockedAppName: String = ""
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.markLessonCompleted(lesson.id, accuracy, now)
            val bonusXp = if (accuracy >= 90) 15 else 0
            val earnedXp = lesson.xpReward + bonusXp

            val unlockUntil = prefs.recordLessonCompletion(
                earnedXp = earnedXp,
                wordsCount = lesson.content.vocabulary.size,
                grantGraceWindow = grantGrace,
                unlockedAppName = unlockedAppName
            )

            if (grantGrace && unlockUntil > now && unlockedAppName.isNotBlank()) {
                NotificationHelper.scheduleGraceExpiryWarning(app, unlockUntil, unlockedAppName)
            }

            syncManager.recordOfflineProgressEvent(
                summary = "${lesson.titleUz} (${accuracy}% aniqlik)",
                xpDelta = earnedXp
            )
        }
    }

    fun toggleShield(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setShieldEnabled(enabled)
            if (enabled) {
                FocusMonitorService.start(app)
            } else {
                FocusMonitorService.stop(app)
            }
        }
    }

    fun toggleStrictMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setStrictMode(enabled) }
    }

    fun setGraceMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setGraceMinutes(minutes) }
    }

    fun toggleBlockedPackage(pkg: String) {
        viewModelScope.launch { prefs.toggleBlockedPackage(pkg) }
    }

    fun lockNow() {
        viewModelScope.launch {
            prefs.lockImmediately()
            _uiNotice.value = "Qalqon qayta qulflandi!"
        }
    }

    fun toggleAutoSync(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoSyncEnabled(enabled) }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
            val stats = prefs.getSnapshot()
            NotificationHelper.scheduleDailyReminder(
                app,
                stats.reminderHour,
                stats.reminderMinute,
                enabled
            )
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setReminderTime(hour, minute)
            val stats = prefs.getSnapshot()
            NotificationHelper.scheduleDailyReminder(app, hour, minute, stats.notificationsEnabled)
            _uiNotice.value = String.format("Eslatma soati %02d:%02d ga o'rnatildi", hour, minute)
        }
    }

    fun sendTestNotification() {
        NotificationHelper.showLessonReminder(
            context = app,
            title = "Qalqon Eslatmasi: Vaqt bo'ldi! 🔥",
            body = "Instagramga kirishdan oldin 2 daqiqalik rus tili darsini bajaring va +60 XP oling!",
            notificationId = 1099
        )
    }
}
