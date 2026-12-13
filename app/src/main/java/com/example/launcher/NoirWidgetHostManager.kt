package com.example.launcher

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log

private const val TAG = "NoirWidgetHost"
private const val HOST_ID = 1024

data class AvailableAndroidWidget(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val packageName: String,
    val minWidthDp: Int,
    val minHeightDp: Int
)

class NoirWidgetHostManager(private val context: Context) {

    private val appWidgetManager: AppWidgetManager? by lazy {
        try {
            AppWidgetManager.getInstance(context)
        } catch (t: Throwable) {
            Log.w(TAG, "AppWidgetManager unavailable", t)
            null
        }
    }

    private val appWidgetHost: AppWidgetHost? by lazy {
        try {
            AppWidgetHost(context, HOST_ID)
        } catch (t: Throwable) {
            Log.w(TAG, "AppWidgetHost unavailable", t)
            null
        }
    }

    fun startListening() {
        try {
            appWidgetHost?.startListening()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed startListening", t)
        }
    }

    fun stopListening() {
        try {
            appWidgetHost?.stopListening()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed stopListening", t)
        }
    }

    fun getInstalledWidgets(): List<AvailableAndroidWidget> {
        val mgr = appWidgetManager ?: return emptyList()
        val pm = context.packageManager
        return try {
            mgr.installedProviders.map { info ->
                val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { info.provider.className }
                AvailableAndroidWidget(
                    providerInfo = info,
                    label = label,
                    packageName = info.provider.packageName,
                    minWidthDp = info.minWidth,
                    minHeightDp = info.minHeight
                )
            }.sortedBy { it.label.lowercase() }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to list installed widgets", e)
            emptyList()
        }
    }

    fun allocateWidgetId(): Int? {
        return try {
            appWidgetHost?.allocateAppWidgetId()
        } catch (e: Exception) {
            Log.e(TAG, "allocateAppWidgetId failed", e)
            null
        }
    }

    fun tryBindWidget(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
        val mgr = appWidgetManager ?: return false
        return try {
            mgr.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)
        } catch (e: Exception) {
            Log.w(TAG, "bindAppWidgetIdIfAllowed threw", e)
            false
        }
    }

    fun createBindIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
        }
    }

    fun getWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return try {
            appWidgetManager?.getAppWidgetInfo(appWidgetId)
        } catch (_: Exception) {
            null
        }
    }

    fun createWidgetView(appWidgetId: Int): AppWidgetHostView? {
        val host = appWidgetHost ?: return null
        val info = getWidgetInfo(appWidgetId) ?: return null
        return try {
            host.createView(context, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        } catch (e: Exception) {
            Log.e(TAG, "createView failed for widgetId=$appWidgetId", e)
            null
        }
    }

    fun updateWidgetSize(view: AppWidgetHostView?, widthDp: Int, heightDp: Int) {
        if (view == null) return
        try {
            val opts = Bundle()
            view.updateAppWidgetSize(opts, widthDp, heightDp, widthDp, heightDp)
        } catch (e: Exception) {
            Log.w(TAG, "updateAppWidgetSize failed", e)
        }
    }

    fun deleteWidgetId(appWidgetId: Int) {
        try {
            appWidgetHost?.deleteAppWidgetId(appWidgetId)
        } catch (e: Exception) {
            Log.w(TAG, "deleteAppWidgetId failed", e)
        }
    }
}
