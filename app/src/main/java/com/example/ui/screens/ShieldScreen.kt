package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.UserStats
import com.example.data.model.KnownDistractingApps
import com.example.system.NotificationHelper
import com.example.system.PermissionUtils
import com.example.ui.components.GameCard
import com.example.ui.components.TactileGameButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.SkyCyrillic
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShieldScreen(
    stats: UserStats,
    onToggleShield: (Boolean) -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onSetGraceMinutes: (Int) -> Unit,
    onToggleBlockedApp: (String) -> Unit,
    onLockNow: () -> Unit,
    onTestInstagramLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var accessibilityOk by remember { mutableStateOf(PermissionUtils.isAccessibilityServiceEnabled(context)) }
    var overlayOk by remember { mutableStateOf(PermissionUtils.canDrawOverlays(context)) }
    var notifOk by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifOk = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityOk = PermissionUtils.isAccessibilityServiceEnabled(context)
                overlayOk = PermissionUtils.canDrawOverlays(context)
                notifOk = NotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val remainingMin = ((stats.unlockedUntilMs - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Dangasalikka Qalqon",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Instagram yoki boshqa chalg'ituvchi ilova ochilganda avval rus tili darsi chiqadi",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            GameCard(
                containerColor = if (stats.shieldEnabled) EmeraldSoft.copy(alpha = 0.35f) else SurfaceCard,
                borderColor = if (stats.shieldEnabled) EmeraldPrimary.copy(alpha = 0.55f) else BorderSubtle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (stats.shieldEnabled) EmeraldPrimary else TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (stats.shieldEnabled) "Qalqon yoqilgan" else "Qalqon o'chirilgan",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (remainingMin > 0) "Ruxsat vaqti: $remainingMin daq qoldi"
                                else "Tanlangan ilovalar darhol bloklanadi",
                                color = if (remainingMin > 0) AmberGold else TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Switch(
                        checked = stats.shieldEnabled,
                        onCheckedChange = onToggleShield,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkCanvas,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Qat'iy rejim (Orqaga qaytib bo'lmaydi)",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Dars tugamaguncha 'Orqaga' tugmasi ishlamaydi",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = stats.strictMode,
                        onCheckedChange = onToggleStrictMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkCanvas,
                            checkedTrackColor = AmberGold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "1 ta darsdan keyin beriladigan bo'sh vaqt:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 15, 30).forEach { mins ->
                        val active = stats.graceMinutesPerLesson == mins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) EmeraldPrimary else SurfaceElevated)
                                .border(
                                    1.dp,
                                    if (active) EmeraldPrimary else BorderSubtle,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSetGraceMinutes(mins) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$mins daq",
                                color = if (active) DarkCanvas else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (remainingMin > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TactileGameButton(
                        text = "Ruxsat vaqtini hozir bekor qilish",
                        containerColor = CoralRed,
                        lipColor = CoralDeep,
                        contentColor = TextPrimary,
                        onClick = onLockNow,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            TactileGameButton(
                text = "Instagram qulfini hozir sinab ko'rish",
                containerColor = AmberGold,
                lipColor = androidx.compose.ui.graphics.Color(0xFFB45309),
                onClick = onTestInstagramLock,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Tizim Ruxsatnomalari (Avto-chiqish uchun)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionSetupCard(
                    icon = Icons.Rounded.AccessibilityNew,
                    title = "Maxsus imkoniyatlar (Accessibility)",
                    subtitle = "Instagram ochilganini avtomatik aniqlash uchun shart",
                    granted = accessibilityOk,
                    onClick = { PermissionUtils.openAccessibilitySettings(context) }
                )
                PermissionSetupCard(
                    icon = Icons.Rounded.Layers,
                    title = "Boshqa ilovalar ustidan ko'rsatish",
                    subtitle = "Dars oynasini darhol ekranga chiqarish uchun",
                    granted = overlayOk,
                    onClick = { PermissionUtils.openOverlaySettings(context) }
                )
                PermissionSetupCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Bildirishnomalar ruxsati",
                    subtitle = "Kunlik eslatmalar va yangi dars xabarlari uchun",
                    granted = notifOk,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            PermissionUtils.openNotificationSettings(context)
                        }
                    }
                )
            }
        }

        item {
            Text(
                text = "Bloklanadigan Ilovalar",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        items(KnownDistractingApps.presets, key = { it.packageName }) { app ->
            val isBlocked = stats.blockedPackages.contains(app.packageName)
            val isInstalled = remember(app.packageName) {
                PermissionUtils.isPackageInstalled(context, app.packageName)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleBlockedApp(app.packageName) },
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(
                    1.dp,
                    if (isBlocked) EmeraldPrimary.copy(alpha = 0.45f) else BorderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isBlocked) EmeraldPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = app.displayName,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${app.categoryLabel} · " +
                                    if (isInstalled) "Telefonda bor" else "O'rnatilmagan",
                                color = if (isInstalled) SkyCyrillic else TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = isBlocked,
                        onCheckedChange = { onToggleBlockedApp(app.packageName) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkCanvas,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PermissionSetupCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, if (granted) EmeraldPrimary.copy(alpha = 0.45f) else AmberGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) EmeraldPrimary else AmberGold,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (granted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Faol",
                        color = EmeraldPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Yoqish",
                        color = AmberGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
