package com.xenonware.launcher.data

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.min

const val HOURS_PER_DAY = 24

/** Number of daily buckets tracked per app. Launcher3 uses three; more adds noise, not signal. */
const val PREDICTION_BUCKETS = 3

private const val DAY_MILLIS = 24L * 60 * 60 * 1000
private const val LN_2 = 0.6931471805599453

/**
 * One app's aggregated usage over the engine's observation window.
 *
 * [hourlyLaunches] is a coarse histogram of when the app gets opened, which is what lets the engine
 * tell "Calendar in the morning" apart from "YouTube at night". It is deliberately three buckets
 * rather than twenty-four: a launcher only needs to know which part of the day an app belongs to,
 * and a coarse histogram produces stable rankings from a few weeks of data instead of noise.
 */
@Serializable
data class AppUsageEntry(
    val packageName: String,
    val totalLaunches: Int = 0,
    val recentLaunches: Int = 0,
    val foregroundMillis: Long = 0L,
    val lastUsedMillis: Long = 0L,
    val hourlyLaunches: List<Int> = List(PREDICTION_BUCKETS) { 0 },
) {
    val hasSignal: Boolean
        get() = totalLaunches > 0 || foregroundMillis > 0L
}

/** Persisted form of the last successful scan, used as a fallback when usage access is revoked. */
@Serializable
data class AppUsageSnapshot(
    val entries: List<AppUsageEntry> = emptyList(),
    val lastRefreshMillis: Long = 0L,
)

/** The three lifetimes a dismissal can cover, mirroring how Launcher3 scopes its own removals. */
enum class DismissDuration(val id: String) {
    /** Suppressed until the clock moves to the next hour, then allowed to resurface. */
    CURRENT_HOUR("hour"),

    /** Suppressed for the rest of the day. */
    TODAY("today"),

    /** Suppressed until the user explicitly resets suggestions. */
    ALWAYS("always");

    companion object {
        fun fromId(id: String): DismissDuration? = entries.find { it.id == id }
    }
}

/**
 * A user's explicit "not now" for one app.
 *
 * [expiresAtMillis] is exclusive; [Long.MAX_VALUE] means it never lapses on its own. Dismissals are
 * the only negative-feedback signal available to a launcher, and they must outrank the usage
 * statistics that produced the suggestion in the first place.
 */
@Serializable
data class DismissedPrediction(
    val packageName: String,
    val dismissedAtMillis: Long = 0L,
    val expiresAtMillis: Long = Long.MAX_VALUE,
) {
    fun isActive(nowMillis: Long): Boolean = nowMillis < expiresAtMillis
}

/** A ranked suggestion with the two signals the caller needs to decide whether to show it. */
data class AppPrediction(
    val packageName: String,
    val score: Double,
    val confidence: Double,
)

/**
 * Ranks apps the way a Pixel launcher does: a blend of how often, how long, how recently and
 * — most importantly — *when* an app gets used. No Android dependencies, so it is fully unit
 * testable on the JVM.
 */
class AppPredictionEngine(
    private val weights: Weights = Weights(),
) {
    /**
     * @param contextWeight how much time-of-day affinity matters (the strongest Pixel-like signal)
     * @param frequencyWeight recent launch volume
     * @param recencyWeight how recently the app was last used
     * @param dwellWeight total foreground time
     * @param recencyHalfLifeDays age at which the recency component halves
     * @param contextSigmaHours width of the time-of-day kernel; ~2.5h gives generous but distinct slots
     * @param contextEvidenceSamples sample count at which the time-of-day signal is trusted fully
     * @param minLaunches launches required before an app can be suggested at all
     */
    data class Weights(
        val contextWeight: Double = 0.40,
        val frequencyWeight: Double = 0.25,
        val recencyWeight: Double = 0.20,
        val dwellWeight: Double = 0.15,
        val recencyHalfLifeDays: Double = 4.0,
        val contextSigmaHours: Double = 2.5,
        val contextEvidenceSamples: Double = 4.0,
        val frequencySoftCap: Double = 24.0,
        val dwellSoftCapMinutes: Double = 240.0,
        val minLaunches: Int = 3,
        val minScore: Double = 0.06,
        val minConfidence: Double = 0.12,
    )

    fun predict(
        usage: List<AppUsageEntry>,
        nowMillis: Long,
        limit: Int,
        zone: ZoneId = ZoneId.systemDefault(),
        dismissed: List<DismissedPrediction> = emptyList(),
    ): List<AppPrediction> {
        if (limit <= 0) return emptyList()
        val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
        val hourOfDay = now.hour + now.minute / 60.0

        // A dismissal is explicit negative feedback, so it beats any score the usage data produces.
        val suppressed = dismissed
            .asSequence()
            .filter { it.isActive(nowMillis) }
            .map { it.packageName }
            .toHashSet()

        return usage.asSequence()
            .filter { it.hasSignal && it.totalLaunches >= weights.minLaunches }
            .filter { it.packageName !in suppressed }
            .map { scoreEntry(it, nowMillis, hourOfDay) }
            .filter { it.score >= weights.minScore && it.confidence >= weights.minConfidence }
            .sortedWith(
                compareByDescending<AppPrediction> { it.score }
                    .thenByDescending { it.confidence }
                    .thenBy { it.packageName }
            )
            .take(limit)
            .toList()
    }

    private fun scoreEntry(
        entry: AppUsageEntry,
        nowMillis: Long,
        hourOfDay: Double,
    ): AppPrediction {
        val frequency = saturatingLog(entry.recentLaunches.toDouble(), weights.frequencySoftCap)
        val dwellMinutes = entry.foregroundMillis / 60_000.0
        val dwell = saturatingLog(dwellMinutes, weights.dwellSoftCapMinutes)
        val recency = recencyDecay(entry.lastUsedMillis, nowMillis)
        val context = contextAffinity(entry.hourlyLaunches, entry.totalLaunches, hourOfDay)

        val score = weights.contextWeight * context +
                weights.frequencyWeight * frequency +
                weights.recencyWeight * recency +
                weights.dwellWeight * dwell

        // Confidence models how much evidence backs the score, so a single incidental launch
        // never surfaces as a suggestion.
        val support = (entry.totalLaunches / 8.0).coerceIn(0.0, 1.0)
        val confidence = (support * 0.6 + recency * 0.4).coerceIn(0.0, 1.0)

        return AppPrediction(entry.packageName, score.coerceIn(0.0, 1.0), confidence)
    }

    /** Logarithmic saturation so the 40th launch of an app is not worth 10x the 4th. */
    private fun saturatingLog(value: Double, cap: Double): Double {
        if (value <= 0.0 || cap <= 0.0) return 0.0
        return (ln(1.0 + value) / ln(1.0 + cap)).coerceIn(0.0, 1.0)
    }

    /** Exponential decay with a half-life; future timestamps clamp to fully recent. */
    private fun recencyDecay(lastUsedMillis: Long, nowMillis: Long): Double {
        if (lastUsedMillis <= 0L) return 0.0
        val ageDays = (nowMillis - lastUsedMillis).coerceAtLeast(0L) / DAY_MILLIS.toDouble()
        return exp(-LN_2 * ageDays / weights.recencyHalfLifeDays).coerceIn(0.0, 1.0)
    }

    /**
     * Circular (midnight-wrapping) kernel over the hourly histogram.
     *
     * Returns 0.5 when the app's usage is spread evenly across the day, below 0.5 when it is used
     * at other times, and approaching 1.0 when its usage clusters around the current hour.
     *
     * The raw result is then shrunk toward neutral based on how many samples back it, because a
     * histogram built from one or two launches always looks perfectly clustered and would otherwise
     * score maximum affinity on no evidence.
     */
    private fun contextAffinity(
        hourlyBucket: List<Int>,
        sampleCount: Int,
        hourOfDay: Double,
    ): Double {
        // Snapshots written by an older build may carry a 24-slot histogram; treat those as absent
        // rather than silently reading the wrong slots.
        val hourly = if (hourlyBucket.size == PREDICTION_BUCKETS) hourlyBucket else emptyList()
        val total = hourly.sum()
        if (total <= 0) return NEUTRAL_AFFINITY

        val sigma = weights.contextSigmaHours
        val twoSigmaSquared = 2.0 * sigma * sigma
        var weighted = 0.0
        var kernelSum = 0.0

        for (slot in 0 until BUCKET_COUNT) {
            // Out-of-range buckets (past the requested resolution) contribute nothing.
            val bucket = hourly.getOrNull(slot) ?: 0
            if (bucket == 0) continue
            val slotHour = slot * HOURS_PER_BUCKET
            val rawDistance = abs(slotHour - hourOfDay)
            val distance = min(rawDistance, HOURS_PER_DAY - rawDistance)
            val window = exp(-(distance * distance) / twoSigmaSquared)
            weighted += bucket * window
        }

        // The kernel's own mass, used to normalise a uniformly-distributed app back to neutral.
        for (slot in 0 until BUCKET_COUNT) {
            val rawDistance = abs(slot * HOURS_PER_BUCKET - hourOfDay)
            val distance = min(rawDistance, HOURS_PER_DAY - rawDistance)
            kernelSum += exp(-(distance * distance) / twoSigmaSquared)
        }
        if (kernelSum <= 0.0) return NEUTRAL_AFFINITY

        val observedFraction = weighted / total
        val uniformFraction = kernelSum / BUCKET_COUNT
        val lift = observedFraction / uniformFraction
        val raw = (lift / 2.0).coerceIn(0.0, 1.0)

        val evidence = (sampleCount / (sampleCount + weights.contextEvidenceSamples)).coerceIn(0.0, 1.0)
        return NEUTRAL_AFFINITY + (raw - NEUTRAL_AFFINITY) * evidence
    }

    private companion object {
        const val NEUTRAL_AFFINITY = 0.5

        /** Buckets per day in the histogram: three, i.e. one bucket every eight hours. */
        const val BUCKET_COUNT = 3
        const val HOURS_PER_BUCKET = HOURS_PER_DAY / BUCKET_COUNT
    }
}
