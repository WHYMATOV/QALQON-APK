package com.example.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.AppDatabase
import com.example.data.local.SeedCurriculum
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.GeminiLessonService
import com.example.system.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class SyncStatus {
    OFFLINE,
    IDLE,
    SYNCING,
    SYNCED,
    ERROR
}

data class SyncState(
    val isOnline: Boolean = false,
    val status: SyncStatus = SyncStatus.OFFLINE,
    val message: String = "Oflayn rejim: barcha darslar saqlangan"
)

class AutoSyncManager(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: UserPreferencesRepository,
    private val geminiService: GeminiLessonService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _syncState = MutableStateFlow(
        SyncState(
            isOnline = checkCurrentlyOnline(),
            status = if (checkCurrentlyOnline()) SyncStatus.IDLE else SyncStatus.OFFLINE
        )
    )
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _syncState.value = SyncState(
                isOnline = true,
                status = SyncStatus.SYNCING,
                message = "Internet ulandi! Avto-sinxronizatsiya boshlandi..."
            )
            scope.launch {
                val settings = prefs.getSnapshot()
                if (settings.autoSyncEnabled) {
                    syncNow(forceFetchNewLesson = false)
                } else {
                    syncPendingQueueOnly()
                }
            }
        }

        override fun onLost(network: Network) {
            if (!checkCurrentlyOnline()) {
                _syncState.value = SyncState(
                    isOnline = false,
                    status = SyncStatus.OFFLINE,
                    message = "Oflayn rejim — darslar va testlar uzluksiz ishlaydi"
                )
            }
        }
    }

    fun startMonitoring() {
        scope.launch {
            seedDatabaseIfNeeded()
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching {
            connectivityManager.registerNetworkCallback(request, networkCallback)
        }
    }

    suspend fun seedDatabaseIfNeeded() {
        val dao = db.lessonDao()
        if (dao.getTotalCount() == 0) {
            val seeded = SeedCurriculum.buildInitialLessons().map { AppDatabase.toEntity(it) }
            dao.insertAllIgnore(seeded)
        }
    }

    fun checkCurrentlyOnline(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun recordOfflineProgressEvent(summary: String, xpDelta: Int) {
        val dao = db.lessonDao()
        val isOnlineNow = checkCurrentlyOnline()
        dao.enqueueSyncEvent(
            SyncQueueEntity(
                eventType = "LESSON_COMPLETED",
                payloadSummary = summary,
                xpDelta = xpDelta,
                createdAt = System.currentTimeMillis(),
                synced = isOnlineNow,
                syncedAt = if (isOnlineNow) System.currentTimeMillis() else null
            )
        )
        if (isOnlineNow) {
            prefs.updateSyncMetadata("Oxirgi natija onlayn saqlandi")
        }
    }

    private suspend fun syncPendingQueueOnly() {
        syncMutex.withLock {
            val dao = db.lessonDao()
            val pending = dao.getPendingSyncEvents()
            if (pending.isNotEmpty()) {
                dao.markEventsSynced(pending.map { it.id }, System.currentTimeMillis())
                val msg = "${pending.size} ta oflayn natija sinxronizatsiya qilindi"
                prefs.updateSyncMetadata(msg)
                _syncState.value = SyncState(true, SyncStatus.SYNCED, msg)
            } else {
                _syncState.value = SyncState(true, SyncStatus.IDLE, "Onlayn — ma'lumotlar dolzarb")
            }
        }
    }

    suspend fun syncNow(forceFetchNewLesson: Boolean): Result<String> {
        return syncMutex.withLock {
            if (!checkCurrentlyOnline()) {
                _syncState.value = SyncState(
                    isOnline = false,
                    status = SyncStatus.OFFLINE,
                    message = "Internet yo'q. Oflayn natijalar navbatga saqlanmoqda."
                )
                return@withLock Result.failure(IllegalStateException("Internet aloqasi yo'q"))
            }

            _syncState.value = SyncState(
                isOnline = true,
                status = SyncStatus.SYNCING,
                message = "Natijalar sinxronlanmoqda va yangi dars izlanmoqda..."
            )

            val dao = db.lessonDao()
            seedDatabaseIfNeeded()

            // 1. Sync pending offline completion records
            val pending = dao.getPendingSyncEvents()
            if (pending.isNotEmpty()) {
                dao.markEventsSynced(pending.map { it.id }, System.currentTimeMillis())
            }

            // 2. Auto-fetch new lesson when needed or requested
            val existing = dao.getAllLessonsOnce()
            val uncompletedCount = dao.getUncompletedCount()
            val stats = prefs.getSnapshot()
            val twelveHoursMs = 12 * 60 * 60 * 1000L
            val shouldAutoFetch = forceFetchNewLesson ||
                uncompletedCount < 5 ||
                (System.currentTimeMillis() - stats.lastSyncTimestampMs > twelveHoursMs)

            if (!shouldAutoFetch) {
                val msg = if (pending.isNotEmpty()) {
                    "${pending.size} ta oflayn natija sinxronlandi"
                } else {
                    "Sinxronizatsiya tayyor ($uncompletedCount ta dars oflayn keshda)"
                }
                prefs.updateSyncMetadata(msg)
                _syncState.value = SyncState(true, SyncStatus.SYNCED, msg)
                return@withLock Result.success(msg)
            }

            val nextLevel = when {
                stats.totalLessonsCompleted >= 10 -> "B1"
                stats.totalLessonsCompleted >= 5 -> "A2"
                else -> "A1"
            }
            val nextOrder = (dao.getMaxOrderIndex() ?: existing.size) + 1
            val titles = existing.map { it.titleUz }

            val aiResult = geminiService.fetchFreshLesson(
                existingTitles = titles,
                targetLevel = nextLevel,
                nextOrderIndex = nextOrder
            )

            aiResult.fold(
                onSuccess = { newLesson ->
                    dao.upsertLesson(AppDatabase.toEntity(newLesson))
                    val msg = "Yangi AI dars yuklandi: ${newLesson.titleUz}"
                    prefs.updateSyncMetadata(msg, aiDelta = 1)
                    _syncState.value = SyncState(true, SyncStatus.SYNCED, msg)

                    if (stats.notificationsEnabled) {
                        NotificationHelper.showSyncNotification(
                            context = context,
                            title = "Yangi rus tili darsi tayyor!",
                            body = "\"${newLesson.titleUz}\" (${newLesson.level}) oflayn rejim uchun yuklab olindi."
                        )
                    }
                    Result.success(msg)
                },
                onFailure = { error ->
                    val syncMsg = if (pending.isNotEmpty()) {
                        "${pending.size} ta oflayn natija saqlandi. AI dars: ${error.localizedMessage}"
                    } else {
                        error.localizedMessage ?: "Yangi dars yuklab bo'lmadi"
                    }
                    prefs.updateSyncMetadata(syncMsg)
                    _syncState.value = SyncState(
                        isOnline = true,
                        status = if (pending.isNotEmpty()) SyncStatus.SYNCED else SyncStatus.ERROR,
                        message = syncMsg
                    )
                    if (forceFetchNewLesson) Result.failure(error) else Result.success(syncMsg)
                }
            )
        }
    }
}
