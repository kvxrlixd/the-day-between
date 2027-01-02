package io.github.kvxrlixd.thedaybetween

import io.github.kvxrlixd.thedaybetween.ui.components.ResolvedSky
import io.github.kvxrlixd.thedaybetween.ui.components.SkyMode
import io.github.kvxrlixd.thedaybetween.ui.components.resolveSky
import io.github.kvxrlixd.thedaybetween.util.RepeatMode
import io.github.kvxrlixd.thedaybetween.util.TaskReminder
import io.github.kvxrlixd.thedaybetween.util.TaskReminderStore
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskReminderTest {
    @Test
    fun formattedTimeRespects24HourSetting() {
        val reminder = TaskReminder(title = "Walk", hour = 20, minute = 5)
        assertEquals("20:05", reminder.formattedTime(use24Hour = true))
    }

    @Test
    fun weekdayReminderSkipsWeekend() {
        val zone = ZoneId.of("Asia/Kolkata")
        // Friday 2027-01-01 at 20:00 -> next 09:00 weekday must be Monday 2027-01-04
        val fridayNight = ZonedDateTime.of(2027, 1, 1, 20, 0, 0, 0, zone)
        val reminder = TaskReminder(title = "Standup", hour = 9, minute = 0, repeat = RepeatMode.WEEKDAYS)
        val trigger = Instant.ofEpochMilli(TaskReminderStore.nextTriggerMillis(reminder, fridayNight)).atZone(zone)
        assertEquals(DayOfWeek.MONDAY, trigger.dayOfWeek)
        assertEquals(4, trigger.dayOfMonth)
        assertEquals(9, trigger.hour)
    }

    @Test
    fun autoSkyMatchesTimeOfDay() {
        assertEquals(ResolvedSky.DAWN, resolveSky(SkyMode.AUTO, 6))
        assertEquals(ResolvedSky.SUN, resolveSky(SkyMode.AUTO, 13))
        assertEquals(ResolvedSky.DUSK, resolveSky(SkyMode.AUTO, 18))
        assertEquals(ResolvedSky.MOON, resolveSky(SkyMode.AUTO, 23))
        assertEquals(ResolvedSky.THUNDERSTORM, resolveSky(SkyMode.THUNDERSTORM, 13))
    }
}
