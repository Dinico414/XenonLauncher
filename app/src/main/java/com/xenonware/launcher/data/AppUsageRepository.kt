package com.xenonware.launcher.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneId

/**
 * Reads real device usage through [UsageStatsManager] and exposes it to the prediction engine.
 *
 * The system keeps at most a few weeks of event history, so every scan rebuilds the aggregate from
 * a bounded window rather than trying to maintain incremental state. That keeps the numbers
 * self-healing: an app that was uninstalled, restored from backup, or wiped simply disappears
 * after one scan instead of leaving stale counters behind.
 */
class AppUsageRepository(
    private val context: Context,
    private val preferences: SharedPreferenceManager,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var lastRefreshMillis = 0L
    private var cached: List<AppUsageEntry>? = null

    /** True when the user has granted "Usage access" for this app in system settings. */
    fun hasUsageAccess(): Boolean = try {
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

    /**
     * Returns aggregated usage, rescanning at most once per [minIntervalMillis].
     *
     * When usage access is unavailable this falls back to the last persisted snapshot so the
     * suggestions do not collapse to nothing the moment the permission is revoked.
     */
    suspend fun loadUsage(
        now: Long = System.currentTimeMillis(),
        force: Boolean = false,
        minIntervalMillis: Long = DEFAULT_REFRESH_INTERVAL_MS,
    ): List<AppUsageEntry> {
        val fresh = cached
        if (!force && fresh != null && now - lastRefreshMillis < minIntervalMillis) {
            return fresh
        }

        // queryEvents/queryUsageStats walk the system's event log and must stay off the main thread.
        val scanned = withContext(Dispatchers.IO) {
            if (hasUsageAccess()) scan(now) else null
        }
        val entries = when {
            scanned != null -> {
                lastRefreshMillis = now
                cached = scanned
                persist(scanned, now)
                scanned
            }

            fresh != null -> fresh
            else -> {
                val restored = restore().entries
                cached = restored
                restored
            }
        }
        return entries
    }

    private fun scan(now: Long): List<AppUsageEntry>? {
        val manager = context.getSystemService(UsageStatsManager::class.java) ?: return null
        return try {
            val buckets = scanEvents(manager, now)
            applyForegroundTime(manager, now, buckets)
            buckets.map { (packageName, usage) -> usage.toEntry(packageName) }
                .filter { it.hasSignal }
        } catch (e: Exception) {
            Log.w(TAG, "Usage scan failed", e)
            null
        }
    }

    /**
     * Counts one launch per foreground transition. Consecutive resume events for the same package
     * are activity changes inside a single app and must not inflate the count.
     */
    private fun scanEvents(
        manager: UsageStatsManager,
        now: Long,
    ): MutableMap<String, MutableUsage> {
        val windowStart = now - SCAN_WINDOW_MILLIS
        val recentStart = now - RECENT_WINDOW_MILLIS
        val zone = ZoneId.systemDefault()
        val buckets = mutableMapOf<String, MutableUsage>()

        val events = manager.queryEvents(windowStart, now)
        if (events == null) return buckets

        val event = UsageEvents.Event()
        var previousPackage: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType != UsageEvents.Event.ACTIVITY_RESUMED) continue

            val packageName = event.packageName ?: continue
            if (packageName == previousPackage) continue
            previousPackage = packageName

            // The launcher being resumed is not a suggestion candidate.
            if (packageName == context.packageName) continue

            val timestamp = event.timeStamp
            val usage = buckets.getOrPut(packageName) { MutableUsage() }
            usage.totalLaunches++
            if (timestamp >= recentStart) usage.recentLaunches++
            if (timestamp > usage.lastUsedMillis) usage.lastUsedMillis = timestamp

            usage.hourlyLaunches[bucketOf(timestamp, zone)]++
        }
        return buckets
    }

    /**
     * Maps an instant onto one of [PREDICTION_BUCKETS] parts of the day.
     *
     * With three buckets the boundaries land at roughly 00:00, 08:00 and 16:00 local time, which is
     * the same "morning / afternoon / evening" split Launcher3 uses for its own prediction buckets.
     */
    private fun bucketOf(timestampMillis: Long, zone: ZoneId): Int {
        val hour = Instant.ofEpochMilli(timestampMillis).atZone(zone).hour
        return (hour * PREDICTION_BUCKETS / HOURS_PER_DAY).coerceIn(0, PREDICTION_BUCKETS - 1)
    }

    /**
     * Merges in [UsageStatsManager.queryUsageStats] totals. These carry background/session time the
     * event stream does not, and they cover apps that only ever ran as a service.
     */
    private fun applyForegroundTime(
        manager: UsageStatsManager,
        now: Long,
        buckets: MutableMap<String, MutableUsage>,
    ) {
        val windowStart = now - SCAN_WINDOW_MILLIS
        val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_BEST, windowStart, now)
            ?: return

        for (stat in stats) {
            val packageName = stat.packageName ?: continue
            if (packageName == context.packageName) continue

            val foreground = stat.totalTimeInForeground
            val existing = buckets[packageName]
            if (existing == null) {
                if (foreground < MIN_FOREGROUND_ONLY_MILLIS) continue
                val created = MutableUsage()
                created.foregroundMillis = foreground
                created.lastUsedMillis = stat.lastTimeUsed
                buckets[packageName] = created
            } else {
                existing.foregroundMillis += foreground
                if (stat.lastTimeUsed > existing.lastUsedMillis) {
                    existing.lastUsedMillis = stat.lastTimeUsed
                }
            }
        }
    }

    private fun restore(): AppUsageSnapshot {
        val raw = preferences.appUsageSnapshot
        if (raw.isBlank()) return AppUsageSnapshot()
        return try {
            json.decodeFromString<AppUsageSnapshot>(raw)
        } catch (e: Exception) {
            Log.w(TAG, "Discarding unreadable usage snapshot", e)
            AppUsageSnapshot()
        }
    }

    private fun persist(entries: List<AppUsageEntry>, now: Long) {
        try {
            preferences.appUsageSnapshot =
                json.encodeToString(AppUsageSnapshot(entries, now))
        } catch (e: Exception) {
            Log.w(TAG, "Unable to persist usage snapshot", e)
        }
    }

    fun invalidate() {
        cached = null
        lastRefreshMillis = 0L
    }

    private class MutableUsage {
        var totalLaunches: Int = 0
        var recentLaunches: Int = 0
        var foregroundMillis: Long = 0L
        var lastUsedMillis: Long = 0L
        val hourlyLaunches = IntArray(PREDICTION_BUCKETS)

        fun toEntry(packageName: String) = AppUsageEntry(
            packageName = packageName,
            totalLaunches = totalLaunches,
            recentLaunches = recentLaunches,
            foregroundMillis = foregroundMillis,
            lastUsedMillis = lastUsedMillis,
            hourlyLaunches = hourlyLaunches.toList(),
        )
    }

    private companion object {
        const val TAG = "AppUsageRepository"
        const val DAY_MILLIS = 24L * 60 * 60 * 1000
        const val SCAN_WINDOW_MILLIS = 21 * DAY_MILLIS
        const val RECENT_WINDOW_MILLIS = 7 * DAY_MILLIS
        const val DEFAULT_REFRESH_INTERVAL_MS = 15L * 60 * 1000
        const val MIN_FOREGROUND_ONLY_MILLIS = 60_000L
    }
}
