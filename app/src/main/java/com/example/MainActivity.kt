package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Lesson
import com.example.system.FocusMonitorService
import com.example.ui.screens.HomeQuestScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.SettingsSyncScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.VocabVaultScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val vm: MainViewModel = viewModel()
                val lessons by vm.lessons.collectAsStateWithLifecycle()
                val stats by vm.userStats.collectAsStateWithLifecycle()
                val syncState by vm.syncState.collectAsStateWithLifecycle()
                val pendingSyncCount by vm.pendingSyncCount.collectAsStateWithLifecycle()
                val recentEvents by vm.recentSyncEvents.collectAsStateWithLifecycle()
                val selectedFilter by vm.selectedFilter.collectAsStateWithLifecycle()
                val uiNotice by vm.uiNotice.collectAsStateWithLifecycle()

                var currentTab by remember { mutableIntStateOf(0) }
                var activeLesson by remember { mutableStateOf<Lesson?>(null) }
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(stats.shieldEnabled) {
                    if (stats.shieldEnabled) {
                        runCatching { FocusMonitorService.start(this@MainActivity) }
                    }
                }

                LaunchedEffect(uiNotice) {
                    val msg = uiNotice ?: return@LaunchedEffect
                    snackbarHostState.showSnackbar(msg)
                    vm.clearNotice()
                }

                if (activeLesson != null) {
                    BackHandler { activeLesson = null }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkCanvas)
                            .safeDrawingPadding()
                    ) {
                        val lesson = activeLesson!!
                        LessonPlayerScreen(
                            lesson = lesson,
                            isGatekeeperMode = false,
                            blockedAppName = "",
                            strictMode = false,
                            graceMinutes = stats.graceMinutesPerLesson,
                            onSpeak = { text, slow -> vm.speakRussian(text, slow) },
                            onLessonFinished = { accuracy ->
                                vm.completeLesson(
                                    lesson = lesson,
                                    accuracy = accuracy,
                                    grantGrace = false
                                )
                            },
                            onExit = { activeLesson = null }
                        )
                    }
                } else {
                    Scaffold(
                        containerColor = DarkCanvas,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = SurfaceCard,
                                tonalElevation = 0.dp
                            ) {
                                val navColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldSoft.copy(alpha = 0.55f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )

                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { currentTab = 0 },
                                    icon = { Icon(Icons.Rounded.Explore, contentDescription = "Sayohat") },
                                    label = { Text("Sayohat", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { currentTab = 1 },
                                    icon = { Icon(Icons.Rounded.Shield, contentDescription = "Qalqon") },
                                    label = { Text("Qalqon", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { currentTab = 2 },
                                    icon = { Icon(Icons.Rounded.Book, contentDescription = "Lug'at") },
                                    label = { Text("Lug'at", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = navColors
                                )
                                NavigationBarItem(
                                    selected = currentTab == 3,
                                    onClick = { currentTab = 3 },
                                    icon = { Icon(Icons.Rounded.CloudSync, contentDescription = "Sinxron") },
                                    label = { Text("Sinxron", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = navColors
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                0 -> HomeQuestScreen(
                                    lessons = lessons,
                                    stats = stats,
                                    syncState = syncState,
                                    selectedFilter = selectedFilter,
                                    onSelectFilter = vm::setFilter,
                                    onStartLesson = { activeLesson = it },
                                    onOpenShieldSetup = { currentTab = 1 },
                                    onSyncTap = { vm.triggerSync(fetchNewLesson = true) }
                                )
                                1 -> ShieldScreen(
                                    stats = stats,
                                    onToggleShield = vm::toggleShield,
                                    onToggleStrictMode = vm::toggleStrictMode,
                                    onSetGraceMinutes = vm::setGraceMinutes,
                                    onToggleBlockedApp = vm::toggleBlockedPackage,
                                    onLockNow = vm::lockNow,
                                    onTestInstagramLock = {
                                        val intent = Intent(this@MainActivity, LessonGateActivity::class.java).apply {
                                            putExtra(LessonGateActivity.EXTRA_BLOCKED_NAME, "Instagram")
                                            putExtra(LessonGateActivity.EXTRA_IS_SIMULATION, true)
                                        }
                                        startActivity(intent)
                                    }
                                )
                                2 -> VocabVaultScreen(
                                    lessons = lessons,
                                    onSpeak = vm::speakRussian
                                )
                                3 -> SettingsSyncScreen(
                                    stats = stats,
                                    syncState = syncState,
                                    pendingSyncCount = pendingSyncCount,
                                    recentEvents = recentEvents,
                                    onToggleAutoSync = vm::toggleAutoSync,
                                    onFetchAiLessonNow = { vm.triggerSync(fetchNewLesson = true) },
                                    onToggleNotifications = vm::toggleNotifications,
                                    onSelectReminderTime = vm::setReminderTime,
                                    onSendTestNotification = vm::sendTestNotification
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
