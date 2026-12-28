package io.github.kvxrlixd.thedaybetween

import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DayClockTest {
    @Test
    fun beforeFourAmCountsAsPreviousDay() {
        val now = LocalDateTime.of(2026, 12, 29, 3, 59)
        assertEquals(LocalDate.of(2026, 12, 28), DayClock.today(now))
    }

    @Test
    fun fromFourAmIsTheNewDay() {
        val now = LocalDateTime.of(2026, 12, 29, 4, 0)
        assertEquals(LocalDate.of(2026, 12, 29), DayClock.today(now))
    }

    @Test
    fun newYearNightBelongsToOldYear() {
        val now = LocalDateTime.of(2027, 1, 1, 0, 30)
        assertEquals(LocalDate.of(2026, 12, 31), DayClock.today(now))
    }

    @Test
    fun timeOfDayBucketsMatchClock() {
        assertEquals(DayClock.TimeOfDay.MORNING, DayClock.timeOfDay(LocalDateTime.of(2026, 12, 29, 8, 0)))
        assertEquals(DayClock.TimeOfDay.AFTERNOON, DayClock.timeOfDay(LocalDateTime.of(2026, 12, 29, 14, 0)))
        assertEquals(DayClock.TimeOfDay.EVENING, DayClock.timeOfDay(LocalDateTime.of(2026, 12, 29, 20, 0)))
        assertEquals(DayClock.TimeOfDay.LATE_NIGHT, DayClock.timeOfDay(LocalDateTime.of(2026, 12, 29, 2, 15)))
    }

    @Test
    fun dayProgressRunsFromFourAmToFourAm() {
        assertEquals(0f, DayClock.dayProgress(LocalDateTime.of(2026, 12, 29, 4, 0)), 0.001f)
        assertEquals(0.5f, DayClock.dayProgress(LocalDateTime.of(2026, 12, 29, 16, 0)), 0.001f)
    }

    @Test
    fun streakCountsConsecutiveDaysIncludingGraceForToday() {
        val today = LocalDate.of(2026, 12, 29)
        assertEquals(0, DayClock.calculateStreak(emptySet(), today))
        assertEquals(3, DayClock.calculateStreak(setOf("2026-12-29", "2026-12-28", "2026-12-27"), today))
        // Still counts yesterday + day before when today isn't written yet
        assertEquals(2, DayClock.calculateStreak(setOf("2026-12-28", "2026-12-27", "2026-12-25"), today))
    }

    @Test
    fun relativeDayHelpersWork() {
        val today = LocalDate.of(2026, 12, 29)
        assertTrue(DayClock.isToday("2026-12-29", today))
        assertTrue(DayClock.isYesterday("2026-12-28", today))
        assertFalse(DayClock.isYesterday("2026-12-27", today))
    }
}
