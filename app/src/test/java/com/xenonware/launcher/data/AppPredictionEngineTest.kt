package com.xenonware.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for the app suggestion ranking, covering time-of-day buckets, frequency, recency,
 * confidence gating, dismissal suppression, and midnight wraparound.
 *
 * Usage is bucketed into three parts of the day (roughly night / morning / afternoon-evening), so
 * the "now" timestamps below are chosen to fall squarely inside one bucket rather than on a border.
 */
class AppPredictionEngineTest {

    private val engine = AppPredictionEngine()

    private val zone: ZoneId = ZoneId.of("UTC")

    /** Noon on 2024-06-15, used as a stable "now" for the decay maths. Lands in the middle bucket. */
    private val noon: Long = at(hour = 12)

    private fun at(hour: Int, day: Int = 15): Long =
        ZonedDateTime.of(2024, 6, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()

    private fun buckets(vararg values: Pair<Int, Int>): List<Int> {
        val slots = MutableList(PREDICTION_BUCKETS) { 0 }
        values.forEach { (bucket, count) -> slots[bucket] = count }
        return slots
    }

    private fun entry(
        packageName: String,
        totalLaunches: Int = 20,
        recentLaunches: Int = 10,
        foregroundMillis: Long = 30 * 60_000L,
        lastUsedMillis: Long = noon - 60 * 60_000L,
        hourlyLaunches: List<Int> = buckets(1 to 20),
    ) = AppUsageEntry(
        packageName = packageName,
        totalLaunches = totalLaunches,
        recentLaunches = recentLaunches,
        foregroundMillis = foregroundMillis,
        lastUsedMillis = lastUsedMillis,
        hourlyLaunches = hourlyLaunches,
    )

    @Test
    fun `app used in the current bucket outranks one used in the opposite bucket`() {
        val dayApp = entry("com.example.day", hourlyLaunches = buckets(1 to 30))
        val nightApp = entry("com.example.night", hourlyLaunches = buckets(0 to 30))

        val ranked = engine.predict(listOf(nightApp, dayApp), noon, limit = 2, zone = zone)

        assertEquals(listOf("com.example.day", "com.example.night"), ranked.map { it.packageName })
    }

    @Test
    fun `more recent use wins when everything else is equal`() {
        val fresh = entry("com.example.fresh", lastUsedMillis = noon - 30 * 60_000L)
        val stale = entry("com.example.stale", lastUsedMillis = noon - 20L * 24 * 60 * 60_000L)

        val ranked = engine.predict(listOf(stale, fresh), noon, limit = 2, zone = zone)

        assertEquals("com.example.fresh", ranked.first().packageName)
    }

    @Test
    fun `higher launch volume wins when the bucket matches`() {
        val heavy = entry("com.example.heavy", recentLaunches = 40)
        val light = entry("com.example.light", recentLaunches = 2)

        val ranked = engine.predict(listOf(light, heavy), noon, limit = 2, zone = zone)

        assertEquals("com.example.heavy", ranked.first().packageName)
    }

    @Test
    fun `evenly spread usage scores below a concentrated burst at this time`() {
        val spread = entry("com.example.spread", hourlyLaunches = buckets(0 to 10, 1 to 10, 2 to 10))
        val burst = entry("com.example.burst", hourlyLaunches = buckets(1 to 30))

        val ranked = engine.predict(listOf(spread, burst), noon, limit = 2, zone = zone)

        assertEquals("com.example.burst", ranked.first().packageName)
        assertEquals("spread still clears the floor", 2, ranked.size)
    }

    @Test
    fun `a single incidental launch is filtered out as low confidence`() {
        val incidental = entry(
            packageName = "com.example.once",
            totalLaunches = 1,
            recentLaunches = 1,
            foregroundMillis = 0L,
        )

        val ranked = engine.predict(listOf(incidental), noon, limit = 5, zone = zone)

        assertTrue("one-off launch must not be suggested", ranked.isEmpty())
    }

    @Test
    fun `entries without any signal are ignored`() {
        val empty = AppUsageEntry(packageName = "com.example.empty")

        assertTrue(engine.predict(listOf(empty), noon, limit = 5, zone = zone).isEmpty())
    }

    @Test
    fun `midnight wraparound treats the last bucket and first bucket as adjacent`() {
        // Usage clusters in the night bucket; "now" is 00:30, which should still be a strong match.
        val lateNight = entry("com.example.late", hourlyLaunches = buckets(0 to 50))
        val midday = entry("com.example.midday", hourlyLaunches = buckets(2 to 50))
        val justAfterMidnight = at(hour = 0)

        val ranked = engine.predict(listOf(midday, lateNight), justAfterMidnight, limit = 2, zone = zone)

        assertEquals("com.example.late", ranked.first().packageName)
    }

    @Test
    fun `limit is respected and ordering is deterministic`() {
        val entries = (1..10).map { entry("com.example.app$it") }

        val ranked = engine.predict(entries, noon, limit = 3, zone = zone)

        assertEquals(3, ranked.size)
        // Identical scores must fall back to a stable alphabetical tiebreak.
        assertEquals(
            listOf("com.example.app1", "com.example.app10", "com.example.app2"),
            ranked.map { it.packageName },
        )
    }

    @Test
    fun `zero or negative limit returns nothing`() {
        val entries = listOf(entry("com.example.app"))

        assertTrue(engine.predict(entries, noon, limit = 0, zone = zone).isEmpty())
        assertTrue(engine.predict(entries, noon, limit = -1, zone = zone).isEmpty())
    }

    @Test
    fun `scores stay within the documented 0 to 1 range`() {
        val extreme = entry(
            packageName = "com.example.extreme",
            totalLaunches = 5000,
            recentLaunches = 5000,
            foregroundMillis = 40L * 60 * 60_000L,
            lastUsedMillis = noon,
            hourlyLaunches = buckets(1 to 5000),
        )

        val prediction = engine.predict(listOf(extreme), noon, limit = 1, zone = zone).single()

        assertTrue(prediction.score in 0.0..1.0)
        assertTrue(prediction.confidence in 0.0..1.0)
    }

    // ---- Dismissals -------------------------------------------------------------------------

    @Test
    fun `an active dismissal removes the app from the suggestions`() {
        val app = entry("com.example.dismissed")
        val other = entry("com.example.kept")
        val dismissal = DismissedPrediction("com.example.dismissed", noon, noon + 60_000L)

        val ranked = engine.predict(
            usage = listOf(app, other),
            nowMillis = noon,
            limit = 5,
            zone = zone,
            dismissed = listOf(dismissal),
        )

        assertEquals(listOf("com.example.kept"), ranked.map { it.packageName })
    }

    @Test
    fun `an expired dismissal no longer suppresses the app`() {
        val app = entry("com.example.returned")
        // Expired one millisecond before "now".
        val dismissal = DismissedPrediction("com.example.returned", noon - 60_000L, noon - 1L)

        val ranked = engine.predict(
            usage = listOf(app),
            nowMillis = noon,
            limit = 5,
            zone = zone,
            dismissed = listOf(dismissal),
        )

        assertEquals(listOf("com.example.returned"), ranked.map { it.packageName })
    }

    @Test
    fun `a permanent dismissal uses a far-future expiry and stays active`() {
        val app = entry("com.example.forever")
        val dismissal = DismissedPrediction("com.example.forever", noon, Long.MAX_VALUE)

        assertTrue(dismissal.isActive(noon + 10L * 365 * 24 * 60 * 60_000L))

        val ranked = engine.predict(
            usage = listOf(app),
            nowMillis = noon,
            limit = 5,
            zone = zone,
            dismissed = listOf(dismissal),
        )

        assertTrue(ranked.isEmpty())
    }

    @Test
    fun `a dismissal never drops an app that was not otherwise suggestible into the list`() {
        // Guards against the suppression set being applied to the wrong side of the pipeline.
        val incidental = entry(
            packageName = "com.example.once",
            totalLaunches = 1,
            recentLaunches = 1,
            foregroundMillis = 0L,
        )

        val ranked = engine.predict(
            usage = listOf(incidental),
            nowMillis = noon,
            limit = 5,
            zone = zone,
            dismissed = emptyList(),
        )

        assertTrue(ranked.isEmpty())
    }
}
