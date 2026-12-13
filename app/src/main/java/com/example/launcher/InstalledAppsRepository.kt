package com.example.launcher

import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.core.compat.ApiCompat
import com.example.core.model.AppInfo
import com.example.core.model.AppShortcutEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "InstalledAppsRepo"

class InstalledAppsRepository(private val context: Context) {

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val iconCache = LruCache<String, ImageBitmap>(180)
    private val localLaunchTimestamps = ConcurrentHashMap<String, Long>()

    private var receiverRegistered = false
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            if (action == Intent.ACTION_PACKAGE_ADDED ||
                action == Intent.ACTION_PACKAGE_REMOVED ||
                action == Intent.ACTION_PACKAGE_CHANGED ||
                action == Intent.ACTION_PACKAGE_REPLACED
            ) {
                val pkg = intent.data?.schemeSpecificPart
                if (pkg != null) iconCache.remove(pkg)
                refreshAppsSyncAsyncHint()
            }
        }
    }

    @Volatile
    private var onExternalChangeCallback: (() -> Unit)? = null

    private fun refreshAppsSyncAsyncHint() {
        onExternalChangeCallback?.invoke()
    }

    fun registerPackageListeners(onPackageChanged: () -> Unit) {
        onExternalChangeCallback = onPackageChanged
        if (receiverRegistered) return
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_CHANGED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addDataScheme("package")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(packageReceiver, filter)
            }
            receiverRegistered = true
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to register package receiver", t)
        }
    }

    fun unregisterPackageListeners() {
        onExternalChangeCallback = null
        if (!receiverRegistered) return
        try {
            context.unregisterReceiver(packageReceiver)
        } catch (_: Throwable) {
        } finally {
            receiverRegistered = false
        }
    }

    suspend fun refreshInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query installed apps", e)
            emptyList()
        }

        val usageMap = queryUsageMap()

        val list = resolveInfos
            .mapNotNull { ri ->
                val activityInfo = ri.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val isSys = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val lastUsed = maxOf(
                    usageMap[pkg] ?: 0L,
                    localLaunchTimestamps[pkg] ?: 0L
                )
                AppInfo(
                    packageName = pkg,
                    activityName = activityInfo.name,
                    label = label,
                    lastUsedTimeMs = lastUsed,
                    isSystemApp = isSys
                )
            }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedBy { it.label.lowercase() }

        _apps.value = list
        list
    }

    private fun queryUsageMap(): Map<String, Long> {
        if (!ApiCompat.hasUsageStatsPermission(context)) return emptyMap()
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptyMap()
            val end = System.currentTimeMillis()
            val start = end - 1000L * 60 * 60 * 24 * 14
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
                ?.associate { it.packageName to it.lastTimeUsed }
                ?: emptyMap()
        } catch (e: Exception) {
            Log.w(TAG, "Usage stats query failed", e)
            emptyMap()
        }
    }

    suspend fun getAppIcon(packageName: String, activityName: String = ""): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val key = "$packageName/$activityName"
            iconCache.get(key)?.let { return@withContext it }
            iconCache.get(packageName)?.let { return@withContext it }

            return@withContext try {
                val pm = context.packageManager
                val drawable = if (activityName.isNotBlank()) {
                    try {
                        pm.getActivityIcon(ComponentName(packageName, activityName))
                    } catch (_: Exception) {
                        pm.getApplicationIcon(packageName)
                    }
                } else {
                    pm.getApplicationIcon(packageName)
                }
                val bmp = drawableToBitmap(drawable, 128).asImageBitmap()
                iconCache.put(key, bmp)
                iconCache.put(packageName, bmp)
                bmp
            } catch (e: Exception) {
                Log.w(TAG, "Icon load failed for $packageName", e)
                null
            }
        }

    fun getAppShortcuts(packageName: String): List<AppShortcutEntry> {
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return emptyList()
            if (!launcherApps.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
            }
            val user: UserHandle = Process.myUserHandle()
            launcherApps.getShortcuts(query, user)?.take(5)?.map { sc ->
                AppShortcutEntry(
                    id = sc.id,
                    label = sc.shortLabel?.toString() ?: sc.longLabel?.toString() ?: sc.id,
                    packageName = sc.`package`
                )
            } ?: emptyList()
        } catch (e: SecurityException) {
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun launchShortcut(entry: AppShortcutEntry): Boolean {
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return false
            launcherApps.startShortcut(
                entry.packageName,
                entry.id,
                null,
                null,
                Process.myUserHandle()
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to launch shortcut ${entry.id}", e)
            false
        }
    }

    fun launchApp(packageName: String, activityName: String = ""): Boolean {
        val pm = context.packageManager
        return try {
            val intent = if (activityName.isNotBlank()) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(packageName, activityName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
            } else {
                pm.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            }
            if (intent != null) {
                context.startActivity(intent)
                localLaunchTimestamps[packageName] = System.currentTimeMillis()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch $packageName/$activityName", e)
            // Fallback to package launch intent
            try {
                val fallback = pm.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                } ?: return false
                context.startActivity(fallback)
                localLaunchTimestamps[packageName] = System.currentTimeMillis()
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            return if (bmp.width > targetSizePx || bmp.height > targetSizePx) {
                Bitmap.createScaledBitmap(bmp, targetSizePx, targetSizePx, true)
            } else {
                bmp
            }
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
