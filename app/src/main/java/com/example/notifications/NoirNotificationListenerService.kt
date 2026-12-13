package com.example.notifications

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.core.model.NotificationItem
import com.example.storage.NoirDatabase
import com.example.storage.NotificationHistoryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "NoirNotifListener"

object NotificationBridge {
    private val _activeNotifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val activeNotifications: StateFlow<List<NotificationItem>> = _activeNotifications.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    @Volatile
    private var serviceRef: NoirNotificationListenerService? = null

    internal fun attach(service: NoirNotificationListenerService) {
        serviceRef = service
        _isConnected.value = true
    }

    internal fun detach() {
        serviceRef = null
        _isConnected.value = false
        _activeNotifications.value = emptyList()
    }

    internal fun updateNotifications(items: List<NotificationItem>) {
        _activeNotifications.value = items
    }

    fun refreshNow() {
        serviceRef?.syncActiveNotifications()
    }

    fun dismiss(key: String) {
        serviceRef?.dismissByKey(key)
    }

    fun clearAll() {
        serviceRef?.clearAllClearable()
    }
}

class NoirNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationBridge.attach(this)
        syncActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationBridge.detach()
    }

    override fun onDestroy() {
        NotificationBridge.detach()
        scope.cancel()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        syncActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        syncActiveNotifications()
    }

    fun syncActiveNotifications() {
        try {
            val sbns = activeNotifications ?: emptyArray()
            val pm = applicationContext.packageManager
            val mapped = sbns
                .filter { it.packageName != applicationContext.packageName }
                .map { sbn ->
                    val extras = sbn.notification?.extras
                    val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                    val text = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                        ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                    val appLabel = try {
                        val ai = pm.getApplicationInfo(sbn.packageName, 0)
                        pm.getApplicationLabel(ai).toString()
                    } catch (_: Exception) {
                        sbn.packageName
                    }
                    NotificationItem(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        appName = appLabel,
                        title = title,
                        text = text,
                        timestampMs = sbn.postTime,
                        isClearable = sbn.isClearable
                    )
                }
                .sortedByDescending { it.timestampMs }

            NotificationBridge.updateNotifications(mapped)

            // Save locally to Room history (never uploaded anywhere)
            if (mapped.isNotEmpty()) {
                scope.launch {
                    try {
                        val dao = NoirDatabase.getInstance(applicationContext).notificationHistoryDao()
                        dao.upsertAll(
                            mapped.map {
                                NotificationHistoryEntity(
                                    notificationKey = "${it.packageName}_${it.timestampMs}_${it.title.hashCode()}",
                                    packageName = it.packageName,
                                    appName = it.appName,
                                    title = it.title,
                                    body = it.text,
                                    timestampMs = it.timestampMs
                                )
                            }
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed saving local notification history", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed syncing notifications", e)
        }
    }

    fun dismissByKey(key: String) {
        try {
            cancelNotification(key)
        } catch (e: Exception) {
            Log.w(TAG, "cancelNotification failed for $key", e)
        }
    }

    fun clearAllClearable() {
        try {
            cancelAllNotifications()
        } catch (e: Exception) {
            Log.w(TAG, "cancelAllNotifications failed", e)
        }
    }
}
