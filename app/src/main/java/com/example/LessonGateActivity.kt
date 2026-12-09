package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppDatabase
import com.example.data.local.SeedCurriculum
import com.example.data.local.UserStats
import com.example.data.model.Lesson
import com.example.system.NotificationHelper
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class LessonGateActivity : ComponentActivity() {

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
        const val EXTRA_BLOCKED_NAME = "extra_blocked_name"
        const val EXTRA_IS_SIMULATION = "extra_is_simulation"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = applicationContext as QalqonApp
        val blockedName = intent.getStringExtra(EXTRA_BLOCKED_NAME) ?: "Instagram"

        setContent {
            MyApplicationTheme {
                val stats by app.prefs.userStatsFlow.collectAsStateWithLifecycle(initialValue = UserStats())
                var activeLesson by remember { mutableStateOf<Lesson?>(null) }
                var lessonCompleted by remember { mutableStateOf(false) }

                // Prevent escaping via Back button when strict mode is active and lesson not yet finished
                BackHandler(enabled = stats.strictMode && !lessonCompleted) {
                    // Intentionally locked until the user completes the lesson
                }

                LaunchedEffect(Unit) {
                    app.syncManager.seedDatabaseIfNeeded()
                    val dao = app.database.lessonDao()
                    val entity = dao.getNextUncompletedLesson() ?: dao.getAllLessonsOnce().randomOrNull()
                    activeLesson = entity?.let { AppDatabase.fromEntity(it) }
                        ?: SeedCurriculum.buildInitialLessons().first()
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkCanvas)
                        .safeDrawingPadding()
                ) {
                    val lesson = activeLesson
                    if (lesson == null) {
                        CircularProgressIndicator(
                            color = EmeraldPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LessonPlayerScreen(
                            lesson = lesson,
                            isGatekeeperMode = true,
                            blockedAppName = blockedName,
                            strictMode = stats.strictMode,
                            graceMinutes = stats.graceMinutesPerLesson,
                            onSpeak = { text, slow -> app.speaker.speak(text, slow) },
                            onLessonFinished = { accuracy ->
                                lessonCompleted = true
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                    val now = System.currentTimeMillis()
                                    app.database.lessonDao().markLessonCompleted(lesson.id, accuracy, now)
                                    val bonus = if (accuracy >= 90) 15 else 0
                                    val earned = lesson.xpReward + bonus
                                    val unlockUntil = app.prefs.recordLessonCompletion(
                                        earnedXp = earned,
                                        wordsCount = lesson.content.vocabulary.size,
                                        grantGraceWindow = true,
                                        unlockedAppName = blockedName
                                    )
                                    NotificationHelper.scheduleGraceExpiryWarning(app, unlockUntil, blockedName)
                                    app.syncManager.recordOfflineProgressEvent(
                                        summary = "Qalqon ($blockedName): ${lesson.titleUz} ($accuracy%)",
                                        xpDelta = earned
                                    )
                                }
                            },
                            onExit = {
                                finish()
                            }
                        )
                    }
                }
            }
        }
    }
}
