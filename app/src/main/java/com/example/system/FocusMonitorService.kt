package com.example.system

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.LessonGateActivity
import com.example.MainActivity
import com.example.QalqonApp
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FocusMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        startForeground(4001, buildNotification("Qalqon faol — ilovalar nazoratda", "Dars bajaring va erkin foydalaning"))

        val app = applicationContext as? QalqonApp ?: return
        serviceScope.launch {
            app.prefs.userStatsFlow.collectLatest { stats ->
                val remainingMin = ((stats.unlockedUntilMs - System.currentTimeMillis()) / 60_000L)
                    .coerceAtLeast(0L)
                val title = if (!stats.shieldEnabled) {
                    "Qalqon vaqtincha o'chirilgan"
                } else if (remainingMin > 0) {
                    "Ruxsat etilgan vaqt: $remainingMin daqiqa qoldi"
                } else {
                    "Qalqon faol — ${stats.blockedPackages.size} ta ilova himoyalangan"
                }
                val body = "Bugungi natija: ${stats.dailyLessonsToday}/${stats.dailyGoal} dars • ${stats.xp} XP"
                startForeground(4001, buildNotification(title, body))
            }
        }
    }

    private fun buildNotification(title: String, body: String): android.app.Notification {
        val openMainIntent = PendingIntent.getActivity(
            this,
            4002,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val quickLessonIntent = PendingIntent.getActivity(
            this,
            4003,
            Intent(this, LessonGateActivity::class.java).apply {
                putExtra(LessonGateActivity.EXTRA_BLOCKED_NAME, "Tezkor Dars")
                putExtra(LessonGateActivity.EXTRA_IS_SIMULATION, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NotificationHelper.CHANNEL_SHIELD)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setOngoing(true)
            .setContentIntent(openMainIntent)
            .addAction(0, "Dars boshlash", quickLessonIntent)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, FocusMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FocusMonitorService::class.java))
        }
    }
}
