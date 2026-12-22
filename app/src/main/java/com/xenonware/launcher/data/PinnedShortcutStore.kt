package com.xenonware.launcher.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Process
import android.os.UserHandle
import android.util.Log

object PinnedShortcutStore {

    private const val TAG = "PinnedShortcutStore"

    private const val RESULT_TTL_MS = 10_000L

    private var applicationContext: Context? = null

    @Volatile
    private var lastAcceptAt = 0L

    fun wasRecentlyAccepted(): Boolean =
        lastAcceptAt != 0L && System.currentTimeMillis() - lastAcceptAt < RESULT_TTL_MS

    fun attach(context: Context) {
        if (applicationContext == null) applicationContext = context.applicationContext
    }

    private fun launcherApps(context: Context): LauncherApps? =
        runCatching { context.getSystemService(LauncherApps::class.java) }.getOrNull()

    fun handlePinRequest(activity: Activity, intent: Intent?): ShortcutInfo? {
        attach(activity)
        val apps = launcherApps(activity)
        if (apps == null) {
            Log.w(TAG, "No LauncherApps service")
            return null
        }
        if (intent == null) {
            Log.w(TAG, "No intent")
            return null
        }

        val request = runCatching { apps.getPinItemRequest(intent) }
            .onFailure { Log.w(TAG, "Could not read pin request", it) }
            .getOrNull()
        if (request == null) {
            Log.w(TAG, "Intent carried no pin request")
            return null
        }

        Log.d(TAG, "Request type=${request.requestType} valid=${request.isValid}")
        if (request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT) return null
        if (!request.isValid) return null

        val info = request.shortcutInfo
        if (info == null) {
            Log.w(TAG, "Request had no shortcut info")
            return null
        }

        val accepted = runCatching { request.accept(null) }
            .onFailure { Log.w(TAG, "accept() threw for ${info.getPackage()}", it) }
            .getOrDefault(false)

        if (!accepted) {
            Log.w(TAG, "accept() returned false for ${info.getPackage()}/${info.id}")
            return null
        }
        lastAcceptAt = System.currentTimeMillis()
        Log.d(TAG, "Pinned ${info.id} of ${info.getPackage()}")
        return info
    }

    fun readPinnedShortcuts(context: Context): List<ShortcutInfo> {
        attach(context)
        val apps = launcherApps(context) ?: return emptyList()
        if (!apps.hasShortcutHostPermission()) return emptyList()

        val query = LauncherApps.ShortcutQuery().apply {
            setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        }
        return runCatching { apps.getShortcuts(query, Process.myUserHandle()) }
            .onFailure { Log.w(TAG, "Could not read pinned shortcuts: ${it.message}") }
            .getOrDefault(emptyList())
            .orEmpty()
    }

    fun unpin(context: Context, info: ShortcutInfo, allPinned: List<ShortcutInfo>): Boolean {
        attach(context)
        val apps = launcherApps(context) ?: return false
        val packageName = info.getPackage()
        val remaining = allPinned
            .filter { it.getPackage() == packageName && it.id != info.id }
            .map { it.id }
        val user: UserHandle = info.userHandle ?: Process.myUserHandle()

        return runCatching {
            apps.pinShortcuts(packageName, remaining, user)
            true
        }.onFailure {
            Log.w(TAG, "Could not unpin ${info.id} of $packageName: ${it.message}")
        }.getOrDefault(false)
    }
}
