package io.github.kvxrlixd.thedaybetween.ui.insights

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.ui.components.MoodOptions
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.YearMonth
import io.github.kvxrlixd.thedaybetween.util.JournalStats
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun InsightsScreen(
    entries: List<DayEntry>,
) {
    val extras = DayBetweenTheme.extras
    val insights = remember(entries) { JournalStats.compute(entries) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.insights),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        // Top 2x2 metric grid
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            MetricCard(
                label = "Avg mood",
                value = insights.averageMood?.let { String.format(Locale.US, "%.1f", it) } ?: "-",
                sub = "out of 5",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Best streak",
                value = "${insights.bestStreak}",
                sub = if (insights.bestStreak == 1) "day" else "days",
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            MetricCard(
                label = "This month",
                value = "${insights.daysThisMonth}",
                sub = if (insights.daysThisMonth == 1) "entry" else "entries",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Words written",
                value = "${insights.totalWords}",
                sub = "${insights.totalDays} total days",
                modifier = Modifier.weight(1f),
            )
        }

        // Last 14 days trend chart
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Last 14 days",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                val hasMoodData = insights.trendPoints.any { it.second != null }
                if (!hasMoodData) {
                    Text(
                        text = "Pick moods over a few days to see your trend line here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.subtleText,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                    MoodTrendChart(points = insights.trendPoints)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "2 weeks ago",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.subtleText,
                        )
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.subtleText,
                        )
                    }
                }
            }
        }

        // Mood breakdown bars
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "Mood breakdown",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                val maxCount = (insights.moodCounts.values.maxOrNull() ?: 0).coerceAtLeast(1)
                val totalMoods = insights.moodCounts.values.sum()
                MoodOptions.reversed().forEach { option ->
                    val count = insights.moodCounts[option.value] ?: 0
                    val targetFraction = if (totalMoods == 0) 0f else count.toFloat() / maxCount.toFloat()
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(420),
                        label = "bar_${option.value}",
                    )
                    val barColor = extras.moodStrong[option.value - 1]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = option.emoji, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            if (animatedFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedFraction)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.subtleText,
                            modifier = Modifier.width(24.dp),
                        )
                    }
                }
            }
        }

        // Year in Pixels
        YearInPixelsCard(entries = entries)

        // Best weekday card
        if (insights.bestWeekday != null && insights.bestWeekdayAvg != null) {
            val dayName = insights.bestWeekday.getDisplayName(TextStyle.FULL, Locale.getDefault())
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extras.goldContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Column {
                        Text(
                            text = "Best day of the week",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.onGoldContainer,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.1f / 5", insights.bestWeekdayAvg),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extras.onGoldContainer,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    val extras = DayBetweenTheme.extras
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = extras.subtleText,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = extras.subtleText,
            )
        }
    }
}

@Composable
private fun MoodTrendChart(points: List<Pair<LocalDate, Int?>>) {
    val extras = DayBetweenTheme.extras
    val gridColor = extras.cardBorder
    val lineColor = MaterialTheme.colorScheme.primary
    val moodColors = extras.moodStrong

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        val padX = 12.dp.toPx()
        val padY = 14.dp.toPx()
        val usableW = (size.width - padX * 2).coerceAtLeast(1f)
        val usableH = (size.height - padY * 2).coerceAtLeast(1f)

        // Subtle horizontal guide lines for moods 1, 3, 5
        listOf(1, 3, 5).forEach { level ->
            val y = padY + usableH * (1f - (level - 1) / 4f)
            drawLine(
                color = gridColor,
                start = Offset(padX, y),
                end = Offset(size.width - padX, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val stepX = if (points.size <= 1) usableW else usableW / (points.size - 1)
        val coords = points.mapIndexedNotNull { idx, (_, mood) ->
            if (mood == null) null
            else {
                val x = padX + stepX * idx
                val y = padY + usableH * (1f - (mood - 1) / 4f)
                Triple(x, y, mood)
            }
        }

        if (coords.size >= 2) {
            val path = Path().apply {
                moveTo(coords.first().first, coords.first().second)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].first, coords[i].second)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        coords.forEach { (x, y, mood) ->
            drawCircle(
                color = moodColors[(mood - 1).coerceIn(0, 4)],
                radius = 5.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Composable
private fun YearInPixelsCard(entries: List<DayEntry>) {
    val extras = DayBetweenTheme.extras
    val currentYear = remember { DayClock.today().year }
    var year by rememberSaveable { mutableIntStateOf(currentYear) }
    val byDate = remember(entries) { entries.associateBy { it.date } }
    val monthLetters = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Year in pixels",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { year-- }, modifier = Modifier.size(32.dp)) {
                        Icon(AppIcons.ChevronLeft, contentDescription = "Previous year", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = year.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(
                        onClick = { year++ },
                        enabled = year < currentYear,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            AppIcons.ChevronRight,
                            contentDescription = "Next year",
                            tint = if (year < currentYear) MaterialTheme.colorScheme.onSurface
                            else extras.subtleText.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Month headers
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(20.dp))
                monthLetters.forEach { letter ->
                    Text(
                        text = letter,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extras.subtleText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            for (day in 1..31) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                ) {
                    Text(
                        text = if (day == 1 || day % 5 == 0) day.toString() else "",
                        fontSize = 9.sp,
                        color = extras.subtleText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(18.dp),
                    )
                    for (month in 1..12) {
                        val ym = YearMonth.of(year, month)
                        if (day > ym.lengthOfMonth()) {
                            Spacer(modifier = Modifier.weight(1f).height(9.dp))
                        } else {
                            val date = ym.atDay(day)
                            val entry = byDate[date.toString()]
                            val color = when {
                                entry?.mood != null -> extras.moodStrong[(entry.mood - 1).coerceIn(0, 4)]
                                entry != null && !entry.isEmpty -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(color),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Rough", fontSize = 10.sp, color = extras.subtleText)
                (0..4).forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(extras.moodStrong[idx]),
                    )
                }
                Text("Great", fontSize = 10.sp, color = extras.subtleText)
            }
        }
    }
}
