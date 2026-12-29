package io.github.kvxrlixd.thedaybetween.util

import io.github.kvxrlixd.thedaybetween.data.DayEntry
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class JournalInsights(
    val totalDays: Int,
    val daysThisMonth: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val starredCount: Int,
    val totalWords: Int,
    val averageMood: Float?,
    val moodCounts: Map<Int, Int>,
    val trendPoints: List<Pair<LocalDate, Int?>>,
    val bestWeekday: DayOfWeek?,
    val bestWeekdayAvg: Float?,
)

object JournalStats {
    fun wordCount(entry: DayEntry): Int = listOf(
        entry.did,
        entry.toRemember,
        entry.happy,
        entry.frustration,
        entry.plan,
    ).sumOf { text ->
        val trimmed = text.trim()
        if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
    }

    fun compute(
        entries: List<DayEntry>,
        today: LocalDate = DayClock.today(),
    ): JournalInsights {
        val nonEmpty = entries.filter { !it.isEmpty }
        val dates = nonEmpty.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.sorted()
        val dateSet = dates.map { it.toString() }.toSet()
        val byDate = nonEmpty.associateBy { it.date }

        val currentMonth = YearMonth.from(today)
        val daysThisMonth = dates.count { YearMonth.from(it) == currentMonth }
        val bestStreak = computeBestStreak(dates)
        val currentStreak = DayClock.calculateStreak(dateSet, today)

        val moods = nonEmpty.mapNotNull { it.mood }
        val avgMood = if (moods.isEmpty()) null else moods.average().toFloat()
        val moodCounts = (1..5).associateWith { level -> moods.count { it == level } }

        val trendPoints = (13 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            d to byDate[d.toString()]?.mood
        }

        val weekdayAvgs = nonEmpty
            .mapNotNull { entry ->
                val mood = entry.mood ?: return@mapNotNull null
                val d = runCatching { LocalDate.parse(entry.date) }.getOrNull() ?: return@mapNotNull null
                d.dayOfWeek to mood
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, list) -> list.average().toFloat() }
        val bestWeekdayEntry = weekdayAvgs.maxByOrNull { it.value }

        return JournalInsights(
            totalDays = nonEmpty.size,
            daysThisMonth = daysThisMonth,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            starredCount = nonEmpty.count { it.hasStarredMemory },
            totalWords = nonEmpty.sumOf { wordCount(it) },
            averageMood = avgMood,
            moodCounts = moodCounts,
            trendPoints = trendPoints,
            bestWeekday = bestWeekdayEntry?.key,
            bestWeekdayAvg = bestWeekdayEntry?.value,
        )
    }

    private fun computeBestStreak(sortedUniqueDates: List<LocalDate>): Int {
        if (sortedUniqueDates.isEmpty()) return 0
        val distinct = sortedUniqueDates.distinct().sorted()
        var best = 1
        var run = 1
        for (i in 1 until distinct.size) {
            if (distinct[i] == distinct[i - 1].plusDays(1)) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }
        return best
    }
}
