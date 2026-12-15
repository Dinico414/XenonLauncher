package com.xenonware.launcher.util

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.util.Log

/**
 * Helpers for the special "Usage access" permission that gates [android.app.usage.UsageStatsManager].
 *
 * Unlike runtime permissions this cannot be requested with [android.app.Activity.requestPermissions];
 * the user has to toggle it on a system Settings screen, so the only thing we can do is detect the
 * current state and deep-link there.
 */
object UsageAccessUtils {

    private const val TAG = "UsageAccessUtils"

    fun hasUsageAccess(context: Context): Boolean = try {
        val appOps = context.getSystemService(AppOpsManager::class.java)
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        ) == AppOpsManager.MODE_ALLOWED
    } catch (e: Exception) {
        Log.w(TAG, "Unable to read usage-access app-op", e)
        false
    }

    fun requestUsageAccess(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // Some OEM builds omit the dedicated screen; app details always shows the toggle.
            Log.w(TAG, "Usage-access settings unavailable, falling back to app info", e)
            AccessibilityUtils.openAppInfo(context)
        }
    }
}
