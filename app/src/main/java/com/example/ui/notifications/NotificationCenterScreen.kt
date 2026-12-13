package com.example.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.compat.ApiCompat
import com.example.designsystem.LiquidGlassButton
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassNotificationCard
import com.example.designsystem.LiquidGlassSwitch
import com.example.designsystem.LiquidGlassToolbar
import com.example.launcher.NoirLauncherViewModel
import com.example.notifications.NotificationBridge
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.live.NoirStatusBarCompanion
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette
import com.example.ui.theme.LocalNoirStudioConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterScreen(
    viewModel: NoirLauncherViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current
    val studio = LocalNoirStudioConfig.current
    val notifStudio = studio.notificationStudio

    val hasAccess by viewModel.hasNotificationAccess.collectAsStateWithLifecycle()
    val active by viewModel.activeNotifications.collectAsStateWithLifecycle()
    val history by viewModel.notificationHistory.collectAsStateWithLifecycle()
    val battery by viewModel.batteryState.collectAsStateWithLifecycle()
    val control by viewModel.controlState.collectAsStateWithLifecycle()

    var showHistoryTab by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.56f))
                .navigationBarsPadding()
        ) {
            LiquidGlassToolbar(
                title = stringResource(R.string.notifications_title),
                subtitle = if (hasAccess) "${active.size} active" else "Access required",
                onBack = onBack,
                actions = {
                    if (!showHistoryTab && hasAccess && active.isNotEmpty()) {
                        IconButton(onClick = { NotificationBridge.clearAll() }) {
                            Icon(
                                imageVector = Icons.Rounded.ClearAll,
                                contentDescription = stringResource(R.string.notifications_clear_all),
                                tint = palette.mintHighlight
                            )
                        }
                    } else if (showHistoryTab && history.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearNotificationHistory() }) {
                            Icon(
                                imageVector = Icons.Rounded.ClearAll,
                                contentDescription = stringResource(R.string.notifications_clear_all),
                                tint = palette.mintHighlight
                            )
                        }
                    }
                }
            )

            NoirStatusBarCompanion(
                timeMs = System.currentTimeMillis(),
                battery = battery,
                control = control,
                notificationCount = active.size
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        text = stringResource(R.string.notifications_active),
                        primary = !showHistoryTab,
                        onClick = { showHistoryTab = false },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = stringResource(R.string.notifications_history),
                        primary = showHistoryTab,
                        onClick = { showHistoryTab = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LiquidGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = Color(notifStudio.highlightHex))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.notifications_privacy_mode),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                        }
                        LiquidGlassSwitch(
                            checked = settings.notificationPrivacyMode,
                            onCheckedChange = { enabled ->
                                viewModel.updateSettings { it.copy(notificationPrivacyMode = enabled) }
                            },
                            contentDescription = stringResource(R.string.notifications_privacy_mode)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!showHistoryTab) {
                if (!hasAccess) {
                    LiquidGlassCard(
                        accentBorder = true,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.mintHighlight)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.notifications_permission_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.notifications_permission_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        LiquidGlassButton(
                            text = stringResource(R.string.notifications_open_settings),
                            onClick = { ApiCompat.openNotificationListenerSettings(context) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (active.isEmpty()) {
                    LiquidGlassCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.textSecondary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.notifications_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else {
                    val grouped = remember(active, settings.notificationGrouping, notifStudio.layoutStyle) {
                        if (settings.notificationGrouping || notifStudio.layoutStyle == com.example.core.model.NotificationLayoutStyle.GROUPED) {
                            active.groupBy { it.appName }
                        } else {
                            mapOf("" to active)
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        grouped.forEach { (groupName, list) ->
                            if (groupName.isNotEmpty()) {
                                item(key = "grp_$groupName") {
                                    Text(
                                        text = "$groupName (${list.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(notifStudio.highlightHex),
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                            items(list, key = { it.key }) { item ->
                                val timeStr = remember(item.timestampMs, notifStudio.showTimestamps) {
                                    if (notifStudio.showTimestamps) {
                                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.timestampMs))
                                    } else {
                                        ""
                                    }
                                }
                                LiquidGlassNotificationCard(
                                    appName = item.appName,
                                    title = item.title,
                                    body = item.text,
                                    timeLabel = timeStr,
                                    privacyHidden = settings.notificationPrivacyMode,
                                    hiddenHint = stringResource(R.string.notifications_privacy_hidden),
                                    onDismiss = if (item.isClearable) {
                                        { NotificationBridge.dismiss(item.key) }
                                    } else {
                                        null
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                if (history.isEmpty()) {
                    LiquidGlassCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = stringResource(R.string.notifications_history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(history, key = { it.notificationKey }) { h ->
                            val timeStr = remember(h.timestampMs, notifStudio.showTimestamps) {
                                if (notifStudio.showTimestamps) {
                                    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(h.timestampMs))
                                } else {
                                    ""
                                }
                            }
                            LiquidGlassNotificationCard(
                                appName = h.appName,
                                title = h.title,
                                body = h.body,
                                timeLabel = timeStr,
                                privacyHidden = settings.notificationPrivacyMode,
                                hiddenHint = stringResource(R.string.notifications_privacy_hidden),
                                onDismiss = null
                            )
                        }
                    }
                }
            }
        }
    }
}
