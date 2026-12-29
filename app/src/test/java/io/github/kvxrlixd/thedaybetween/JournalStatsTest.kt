package io.github.kvxrlixd.thedaybetween

import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.util.DailyPrompts
import io.github.kvxrlixd.thedaybetween.util.JournalStats
import io.github.kvxrlixd.thedaybetween.util.ReminderScheduler
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalStatsTest {
    @Test
    fun wordCountCountsAcrossAllFields() {
        val entry = DayEntry(
            date = "2026-12-29",
            did = "Went for a long walk",
            happy = "Good coffee",
        )
        assertEquals(7, JournalStats.wordCount(entry))
    }

    @Test
    fun computeTracksStreaksAndMoodAverage() {
        val today = LocalDate.of(2026, 12, 29)
        val entries = listOf(
            DayEntry(date = "2026-12-29", mood = 5, did = "Great day"),
            DayEntry(date = "2026-12-28", mood = 3, did = "Fine"),
            DayEntry(date = "2026-12-20", mood = 4, toRemember = "Trip", rememberStarred = true),
            DayEntry(date = "2026-12-19", mood = 4, did = "Prep"),
            DayEntry(date = "2026-12-18", mood = 2, did = "Busy"),
        )
        val insights = JournalStats.compute(entries, today)
        assertEquals(5, insights.totalDays)
        assertEquals(2, insights.currentStreak)
        assertEquals(3, insights.bestStreak)
        assertEquals(1, insights.starredCount)
        assertEquals(3.6f, insights.averageMood ?: 0f, 0.01f)
    }

    @Test
    fun nextTriggerSchedulesSameDayOrTomorrow() {
        val zone = ZoneId.of("Asia/Kolkata")
        val beforeEight = ZonedDateTime.of(2026, 12, 29, 18, 30, 0, 0, zone)
        val afterEight = ZonedDateTime.of(2026, 12, 29, 20, 5, 0, 0, zone)

        val expectedSameDay = ZonedDateTime.of(2026, 12, 29, 20, 0, 0, 0, zone).toInstant().toEpochMilli()
        val expectedNextDay = ZonedDateTime.of(2026, 12, 30, 20, 0, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals(expectedSameDay, ReminderScheduler.nextTriggerMillis(20, 0, beforeEight))
        assertEquals(expectedNextDay, ReminderScheduler.nextTriggerMillis(20, 0, afterEight))
    }

    @Test
    fun dailyPromptChangesWithOffset() {
        val date = LocalDate.of(2026, 12, 29)
        val p1 = DailyPrompts.forDate(date, 0)
        val p2 = DailyPrompts.forDate(date, 1)
        assertTrue(p1.isNotBlank())
        assertNotEquals(p1, p2)
    }
}
