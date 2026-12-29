package io.github.kvxrlixd.thedaybetween.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Configurable day start hour (default 4 am) so late-night writing counts for yesterday. */
object DayClock {
    @Volatile
    var dayStartsAtHour: Long = 4L

    enum class TimeOfDay { MORNING, AFTERNOON, EVENING, LATE_NIGHT }

    fun today(now: LocalDateTime = LocalDateTime.now()): LocalDate =
        now.minusHours(dayStartsAtHour).toLocalDate()

    fun timeOfDay(now: LocalDateTime = LocalDateTime.now()): TimeOfDay = when (now.hour) {
        in 4..11 -> TimeOfDay.MORNING
        in 12..16 -> TimeOfDay.AFTERNOON
        in 17..22 -> TimeOfDay.EVENING
        else -> TimeOfDay.LATE_NIGHT
    }

    /** Progress through the current cutoff-to-cutoff day, from 0f to 1f. */
    fun dayProgress(now: LocalDateTime = LocalDateTime.now()): Float {
        val cutoff = dayStartsAtHour.toInt()
        val shiftedMinutes = ((now.hour - cutoff + 24) % 24) * 60 + now.minute
        return (shiftedMinutes / 1440f).coerceIn(0f, 1f)
    }

    /** Counts consecutive saved days ending on [today] (or yesterday if today is still blank). */
    fun calculateStreak(savedDates: Set<String>, today: LocalDate = today()): Int {
        if (savedDates.isEmpty()) return 0
        var cursor = if (today.toString() in savedDates) today else today.minusDays(1)
        var streak = 0
        while (cursor.toString() in savedDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun formatFullDate(dateIso: String, locale: Locale = Locale.getDefault()): String {
        val date = LocalDate.parse(dateIso)
        return date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
    }

    fun formatShortDate(dateIso: String, locale: Locale = Locale.getDefault()): String {
        val date = LocalDate.parse(dateIso)
        return date.format(DateTimeFormatter.ofPattern("EEE, d MMM", locale))
    }

    fun isToday(dateIso: String, today: LocalDate = today()): Boolean =
        dateIso == today.toString()

    fun isYesterday(dateIso: String, today: LocalDate = today()): Boolean =
        dateIso == today.minusDays(1).toString()

    fun formatCutoffLabel(hour: Int): String = when (hour) {
        0 -> "Midnight"
        12 -> "12 pm"
        in 1..11 -> "$hour am"
        else -> "${hour - 12} pm"
    }
}
