package com.example.system

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.LessonGateActivity
import com.example.QalqonApp
import com.example.data.local.UserStats
import com.example.data.model.KnownDistractingApps
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppGuardAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var latestStats: UserStats = UserStats()

    @Volatile
    private var lastTriggerTimeMs: Long = 0L

    @Volatile
    private var lastBlockedPackage: String = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        val app = applicationContext as? QalqonApp ?: return
        serviceScope.launch {
            app.prefs.userStatsFlow.collectLatest { stats ->
                latestStats = stats
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        if (pkg == packageName || pkg == "com.android.systemui" || pkg.contains("inputmethod")) {
            return
        }

        val stats = latestStats
        if (!stats.shieldEnabled) return
        if (!stats.blockedPackages.contains(pkg)) return

        val now = System.currentTimeMillis()
        if (now < stats.unlockedUntilMs) {
            return // User earned grace time!
        }

        // Prevent rapid double-launch within 1.5s for same package
        if (pkg == lastBlockedPackage && (now - lastTriggerTimeMs) < 1500L) {
            return
        }

        lastBlockedPackage = pkg
        lastTriggerTimeMs = now

        val gateIntent = Intent(this, LessonGateActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(LessonGateActivity.EXTRA_BLOCKED_PACKAGE, pkg)
            putExtra(LessonGateActivity.EXTRA_BLOCKED_NAME, KnownDistractingApps.resolveName(pkg))
        }
        startActivity(gateIntent)
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
