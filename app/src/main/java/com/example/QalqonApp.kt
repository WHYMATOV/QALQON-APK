package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.GeminiLessonService
import com.example.data.sync.AutoSyncManager
import com.example.system.NotificationHelper
import com.example.system.RussianSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class QalqonApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var prefs: UserPreferencesRepository
        private set
    lateinit var geminiService: GeminiLessonService
        private set
    lateinit var syncManager: AutoSyncManager
        private set
    lateinit var speaker: RussianSpeaker
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        prefs = UserPreferencesRepository(this)
        geminiService = GeminiLessonService()
        syncManager = AutoSyncManager(this, database, prefs, geminiService)
        speaker = RussianSpeaker(this)

        NotificationHelper.ensureChannels(this)
        syncManager.startMonitoring()

        appScope.launch {
            val stats = prefs.getSnapshot()
            NotificationHelper.scheduleDailyReminder(
                context = this@QalqonApp,
                hour = stats.reminderHour,
                minute = stats.reminderMinute,
                enabled = stats.notificationsEnabled
            )
        }
    }
}
