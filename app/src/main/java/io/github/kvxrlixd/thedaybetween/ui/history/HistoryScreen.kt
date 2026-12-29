package io.github.kvxrlixd.thedaybetween.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.components.MoodOptions
import io.github.kvxrlixd.thedaybetween.ui.components.moodEmoji
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    entries: List<DayEntry>,
    starredEntries: List<DayEntry>,
    streak: Int,
    onSelectEntry: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    var showStarredOnly by rememberSaveable { mutableStateOf(false) }
    var selectedMoodFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var calendarMode by rememberSaveable { mutableStateOf(false) }
    var visibleMonthText by rememberSaveable { mutableStateOf(YearMonth.from(DayClock.today()).toString()) }
    val visibleMonth = remember(visibleMonthText) { YearMonth.parse(visibleMonthText) }
    val entriesByDate = remember(entries) { entries.associateBy { it.date } }

    val visibleEntries = remember(entries, starredEntries, showStarredOnly, selectedMoodFilter, searchQuery) {
        val base = if (showStarredOnly) starredEntries else entries
        val byMood = if (selectedMoodFilter != null) base.filter { it.mood == selectedMoodFilter } else base
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) byMood
        else byMood.filter { e ->
            listOf(e.did, e.toRemember, e.happy, e.frustration, e.plan, e.date)
                .any { it.lowercase(Locale.getDefault()).contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        // Header row with List / Calendar toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.memories),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, extras.cardBorder),
            ) {
                Row(modifier = Modifier.padding(2.dp)) {
                    IconButton(
                        onClick = { calendarMode = false },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (!calendarMode) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLowest,
                            ),
                    ) {
                        Icon(
                            imageVector = AppIcons.ListView,
                            contentDescription = "List view",
                            tint = if (!calendarMode) MaterialTheme.colorScheme.onPrimaryContainer else extras.subtleText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { calendarMode = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (calendarMode) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLowest,
                            ),
                    ) {
                        Icon(
                            imageVector = AppIcons.GridView,
                            contentDescription = "Calendar view",
                            tint = if (calendarMode) MaterialTheme.colorScheme.onPrimaryContainer else extras.subtleText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Stats summary bar
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                StatItem(value = entries.size.toString(), label = stringResource(R.string.stat_days))
                StatItem(value = streak.toString(), label = stringResource(R.string.stat_streak))
                StatItem(
                    value = starredEntries.size.toString(),
                    label = stringResource(R.string.stat_starred),
                    accent = true,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (calendarMode) {
            CalendarMonthCard(
                month = visibleMonth,
                entriesByDate = entriesByDate,
                onPrevMonth = { visibleMonthText = visibleMonth.minusMonths(1).toString() },
                onNextMonth = { visibleMonthText = visibleMonth.plusMonths(1).toString() },
                onSelectDate = onSelectEntry,
            )
            Spacer(Modifier.height(16.dp))
        } else {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.search_hint), color = extras.subtleText) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Search,
                        contentDescription = null,
                        tint = extras.subtleText,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = AppIcons.Close,
                                contentDescription = "Clear search",
                                tint = extras.subtleText,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extras.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            // Filter chips (All, Starred, moods)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = !showStarredOnly && selectedMoodFilter == null,
                        onClick = {
                            showStarredOnly = false
                            selectedMoodFilter = null
                        },
                        label = { Text(stringResource(R.string.all_days)) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
                item {
                    FilterChip(
                        selected = showStarredOnly,
                        onClick = { showStarredOnly = !showStarredOnly },
                        label = { Text(stringResource(R.string.starred)) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showStarredOnly) AppIcons.StarFilled else AppIcons.StarOutline,
                                contentDescription = null,
                                tint = extras.gold,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extras.goldContainer,
                            selectedLabelColor = extras.onGoldContainer,
                        ),
                    )
                }
                items(MoodOptions) { option ->
                    val active = selectedMoodFilter == option.value
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedMoodFilter = if (active) null else option.value
                        },
                        label = { Text(option.emoji, fontSize = 15.sp) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extras.moodTints[option.value - 1],
                        ),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (visibleEntries.isEmpty()) {
                val isFiltered = searchQuery.isNotBlank() || selectedMoodFilter != null
                EmptyHistoryState(
                    titleRes = when {
                        isFiltered -> R.string.no_search_title
                        showStarredOnly -> R.string.no_starred_title
                        else -> R.string.no_entries_title
                    },
                    bodyRes = when {
                        isFiltered -> R.string.no_search_body
                        showStarredOnly -> R.string.no_starred_body
                        else -> R.string.no_entries_body
                    },
                    isStarred = showStarredOnly && !isFiltered,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(visibleEntries, key = { it.date }) { item ->
                        HistoryEntryCard(
                            entry = item,
                            onClick = { onSelectEntry(item.date) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarMonthCard(
    month: YearMonth,
    entriesByDate: Map<String, DayEntry>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val today = remember { DayClock.today() }
    val monthLabel = remember(month) {
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }
    val firstDay = month.atDay(1)
    val startOffset = (firstDay.dayOfWeek.value - 1) // Monday = 0
    val totalDays = month.lengthOfMonth()
    val cells = buildList<LocalDate?> {
        repeat(startOffset) { add(null) }
        for (d in 1..totalDays) add(month.atDay(d))
        while (size % 7 != 0) add(null)
    }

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
                IconButton(onClick = onPrevMonth) {
                    Icon(AppIcons.ChevronLeft, contentDescription = "Previous month")
                }
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = onNextMonth) {
                    Icon(AppIcons.ChevronRight, contentDescription = "Next month")
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            cells.chunked(7).forEach { week ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val iso = date.toString()
                            val entry = entriesByDate[iso]
                            val isToday = date == today
                            val moodIdx = entry?.mood?.minus(1)?.takeIf { it in extras.moodTints.indices }
                            val bg = when {
                                moodIdx != null -> extras.moodTints[moodIdx]
                                entry != null && !entry.isEmpty -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            val emoji = moodEmoji(entry?.mood)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .then(
                                        if (isToday) Modifier.border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(12.dp),
                                        ) else Modifier
                                    )
                                    .clickable { onSelectDate(iso) },
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (emoji != null) emoji else date.dayOfMonth.toString(),
                                        fontSize = if (emoji != null) 15.sp else 13.sp,
                                        color = if (isToday) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, accent: Boolean = false) {
    val extras = DayBetweenTheme.extras
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = if (accent) extras.gold else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = extras.subtleText,
        )
    }
}

@Composable
private fun HistoryEntryCard(
    entry: DayEntry,
    onClick: () -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val isToday = remember(entry.date) { DayClock.isToday(entry.date) }
    val isYesterday = remember(entry.date) { DayClock.isYesterday(entry.date) }
    val moodIndex = entry.mood?.minus(1)?.takeIf { it in extras.moodTints.indices }
    val badgeBg = moodIndex?.let { extras.moodTints[it] } ?: MaterialTheme.colorScheme.surfaceVariant
    val emoji = moodEmoji(entry.mood)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBg),
            ) {
                if (emoji != null) {
                    Text(text = emoji, fontSize = 23.sp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(extras.subtleText.copy(alpha = 0.4f)),
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = DayClock.formatShortDate(entry.date),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isToday) {
                        Text(
                            text = stringResource(R.string.today),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (isYesterday) {
                        Text(
                            text = stringResource(R.string.yesterday),
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.subtleText,
                        )
                    }
                    if (entry.hasStarredMemory) {
                        Icon(
                            imageVector = AppIcons.StarFilled,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                if (entry.previewText.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = entry.previewText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.subtleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = extras.subtleText.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun EmptyHistoryState(titleRes: Int, bodyRes: Int, isStarred: Boolean) {
    val extras = DayBetweenTheme.extras
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(if (isStarred) extras.goldContainer else MaterialTheme.colorScheme.primaryContainer),
        ) {
            Icon(
                imageVector = if (isStarred) AppIcons.StarOutline else AppIcons.History,
                contentDescription = null,
                tint = if (isStarred) extras.gold else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = extras.subtleText,
            textAlign = TextAlign.Center,
        )
    }
}
