package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.QalqonApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val app = context.applicationContext as? QalqonApp ?: return

        when (action) {
            NotificationHelper.ACTION_DAILY_REMINDER -> {
                CoroutineScope(Dispatchers.IO).launch {
                    val stats = app.prefs.getSnapshot()
                    if (stats.notificationsEnabled && stats.dailyLessonsToday < stats.dailyGoal) {
                        val remaining = stats.dailyGoal - stats.dailyLessonsToday
                        NotificationHelper.showLessonReminder(
                            context = context,
                            title = "Dangasalikka yo'q deng! 🔥",
                            body = "Bugungi maqsad uchun yana $remaining ta qisqa rus tili darsi qoldi. 2 daqiqa ajrating!",
                            notificationId = 1001
                        )
                    }
                }
            }
            NotificationHelper.ACTION_GRACE_EXPIRING -> {
                val appName = intent.getStringExtra("app_name") ?: "Ilova"
                NotificationHelper.showLessonReminder(
                    context = context,
                    title = "$appName vaqti tugamoqda ⏳",
                    body = "2 daqiqadan so'ng Qalqon yana ishga tushadi. Keyingi darsga tayyor turing!",
                    notificationId = 1002
                )
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                CoroutineScope(Dispatchers.IO).launch {
                    val stats = app.prefs.getSnapshot()
                    NotificationHelper.scheduleDailyReminder(
                        context = context,
                        hour = stats.reminderHour,
                        minute = stats.reminderMinute,
                        enabled = stats.notificationsEnabled
                    )
                }
            }
        }
    }
}
