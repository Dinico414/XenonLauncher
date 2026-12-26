package com.xenonware.launcher.util

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.util.Log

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
            Log.w(TAG, "Usage-access settings unavailable, falling back to app info", e)
            AccessibilityUtils.openAppInfo(context)
        }
    }
}
