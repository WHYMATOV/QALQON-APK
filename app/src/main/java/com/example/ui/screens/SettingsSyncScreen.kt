package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserStats
import com.example.data.sync.SyncState
import com.example.data.sync.SyncStatus
import com.example.ui.components.GameCard
import com.example.ui.components.StatBadge
import com.example.ui.components.TactileGameButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyCyrillic
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsSyncScreen(
    stats: UserStats,
    syncState: SyncState,
    pendingSyncCount: Int,
    recentEvents: List<SyncQueueEntity>,
    onToggleAutoSync: (Boolean) -> Unit,
    onFetchAiLessonNow: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectReminderTime: (Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Sinxronizatsiya va AI Darslar",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Internet ulanganda yangi materiallar avtomatik topiladi va oflayn natijalar sinxronlanadi",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    label = "Navbatdagi oflayn",
                    value = "$pendingSyncCount ta",
                    accent = if (pendingSyncCount > 0) AmberGold else EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = "AI Darslar",
                    value = "${stats.downloadedAiLessons} ta",
                    accent = VioletAi,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GameCard(
                borderColor = if (syncState.isOnline) EmeraldPrimary.copy(alpha = 0.5f) else AmberGold.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (syncState.isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (syncState.isOnline) EmeraldPrimary else AmberGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (syncState.isOnline) "Onlayn ulangan" else "Oflayn rejim",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = syncState.message,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Avtomatik sinxronizatsiya va AI darslar",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Wi-Fi yoki mobil internet chiqqanda avtomatik ishlaydi",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = stats.autoSyncEnabled,
                        onCheckedChange = onToggleAutoSync,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkCanvas,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                TactileGameButton(
                    text = if (syncState.status == SyncStatus.SYNCING) "Yuklanmoqda..." else "Hozir yangi AI dars topish",
                    enabled = syncState.status != SyncStatus.SYNCING,
                    containerColor = VioletAi,
                    lipColor = androidx.compose.ui.graphics.Color(0xFF6D28D9),
                    onClick = onFetchAiLessonNow,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GameCard {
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
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Kunlik eslatmalar",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Dangasalik paytida ogohlantirish yuboradi",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = stats.notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkCanvas,
                            checkedTrackColor = AmberGold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Eslatma vaqti:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(8 to 0, 13 to 0, 20 to 0, 22 to 0).forEach { (h, m) ->
                        val active = stats.reminderHour == h && stats.reminderMinute == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) AmberGold else SurfaceElevated)
                                .border(
                                    1.dp,
                                    if (active) AmberGold else BorderSubtle,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectReminderTime(h, m) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format("%02d:%02d", h, m),
                                color = if (active) DarkCanvas else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                TactileGameButton(
                    text = "Sinov bildirishnomasini yuborish",
                    containerColor = SkyCyrillic,
                    lipColor = androidx.compose.ui.graphics.Color(0xFF0369A1),
                    onClick = onSendTestNotification,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "Sinxronizatsiya Jurnali",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        if (recentEvents.isEmpty()) {
            item {
                GameCard {
                    Text(
                        text = "Hali yozuvlar yo'q",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Birinchi darsni bajarganingizda oflayn/onlayn sinxronizatsiya tarixi shu yerda ko'rinadi.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(recentEvents, key = { it.id }) { ev ->
                GameCard(containerColor = SurfaceCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.payloadSummary,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatter.format(Date(ev.createdAt)),
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${ev.xpDelta} XP",
                                color = AmberGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (ev.synced) "Sinxronlandi" else "Oflayn navbatda",
                                color = if (ev.synced) EmeraldPrimary else AmberGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
