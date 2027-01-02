package io.github.kvxrlixd.thedaybetween.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.components.AddTaskReminderDialog
import io.github.kvxrlixd.thedaybetween.ui.components.SkyBanner
import io.github.kvxrlixd.thedaybetween.ui.components.SkyMode
import io.github.kvxrlixd.thedaybetween.util.TaskReminder
import io.github.kvxrlixd.thedaybetween.ui.components.MoodPicker
import io.github.kvxrlixd.thedaybetween.ui.components.SaveStatusBadge
import io.github.kvxrlixd.thedaybetween.ui.components.moodEmoji
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.DailyPrompts
import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayScreen(
    entry: DayEntry,
    entriesByDate: Map<String, DayEntry>,
    totalDays: Int,
    streak: Int,
    featuredMemory: DayEntry?,
    skyMode: SkyMode,
    use24HourTime: Boolean,
    taskReminders: List<TaskReminder>,
    showDailyPrompt: Boolean,
    showWeekStrip: Boolean,
    onSkyModeChange: (SkyMode) -> Unit,
    onSaveReminder: (TaskReminder) -> Unit,
    onChange: ((DayEntry) -> DayEntry) -> Unit,
    onAddMore: () -> Unit,
    onOpenDate: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val now = remember { LocalDateTime.now() }
    val greetingRes = when (DayClock.timeOfDay(now)) {
        DayClock.TimeOfDay.MORNING -> R.string.greeting_morning
        DayClock.TimeOfDay.AFTERNOON -> R.string.greeting_afternoon
        DayClock.TimeOfDay.EVENING -> R.string.greeting_evening
        DayClock.TimeOfDay.LATE_NIGHT -> R.string.greeting_night
    }
    val todayDate = remember(entry.date) { LocalDate.parse(entry.date) }
    val displayDate = remember(entry.date) { DayClock.formatFullDate(entry.date) }
    var showAddReminder by remember { mutableStateOf(false) }
    val activeReminders = remember(taskReminders) { taskReminders.filter { it.enabled } }
    val filledCount = entry.filledPromptCount
    var promptOffset by rememberSaveable { mutableIntStateOf(0) }
    val promptText = remember(todayDate, promptOffset) { DailyPrompts.forDate(todayDate, promptOffset) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // Header row: greeting + date + streak pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(greetingRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.titleMedium,
                    color = extras.subtleText,
                )
            }
            if (streak > 0 || totalDays > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(extras.goldContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (streak >= 2) "$streak day streak" else "$totalDays ${if (totalDays == 1) "day" else "days"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extras.onGoldContainer,
                    )
                }
            }
        }

        if (showAddReminder) {
            AddTaskReminderDialog(
                use24HourTime = use24HourTime,
                onSave = { r ->
                    onSaveReminder(r)
                    showAddReminder = false
                },
                onDismiss = { showAddReminder = false },
            )
        }

        SkyBanner(
            skyMode = skyMode,
            use24HourTime = use24HourTime,
            onSkyModeChange = onSkyModeChange,
        )

        Text(
            text = stringResource(R.string.how_was_your_day),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        // Optional 7-day strip
        if (showWeekStrip) {
            WeekStripCard(
                today = todayDate,
                entriesByDate = entriesByDate,
                onSelectDate = onOpenDate,
            )
        }

        // Mood picker card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            MoodPicker(
                selected = entry.mood,
                onSelect = { mood -> onChange { it.copy(mood = mood) } },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            )
        }

        // Quick one-line reflection card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.one_line),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    SaveStatusBadge(visible = !entry.isEmpty)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = entry.did,
                    onValueChange = { text -> onChange { it.copy(did = text) } },
                    placeholder = {
                        Text(
                            stringResource(R.string.one_line_hint),
                            color = extras.subtleText.copy(alpha = 0.75f),
                        )
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = extras.cardBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Quick task reminders card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { showAddReminder = true },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Icon(
                        imageVector = AppIcons.Bell,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeReminders.isEmpty()) "Set a task reminder"
                        else activeReminders.first().title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (activeReminders.isEmpty()) "Tap to get reminded about a task"
                        else "${activeReminders.first().formattedTime(use24HourTime)}  ${activeReminders.first().repeat.label}" +
                            if (activeReminders.size > 1) "  (+${activeReminders.size - 1} more)" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                }
                Text(
                    text = "+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        // Optional daily prompt card
        if (showDailyPrompt) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, extras.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onAddMore() },
                    ) {
                        Text(
                            text = stringResource(R.string.daily_prompt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = { promptOffset++ }) {
                        Icon(
                            imageVector = AppIcons.Refresh,
                            contentDescription = stringResource(R.string.new_prompt),
                            tint = extras.subtleText,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Primary CTA button + progress bar
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onAddMore,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Icon(
                    imageVector = AppIcons.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (filledCount > 1) stringResource(R.string.open_full_entry)
                    else stringResource(R.string.add_more),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            AnimatedVisibility(visible = filledCount > 0, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LinearProgressIndicator(
                        progress = { filledCount / 5f },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = stringResource(R.string.prompts_filled, filledCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                }
            }
        }

        // On this day (1 year ago, or 1 month ago)
        val onThisDay = remember(entriesByDate, todayDate) {
            val yearAgo = entriesByDate[todayDate.minusYears(1).toString()]
            val monthAgo = entriesByDate[todayDate.minusMonths(1).toString()]
            when {
                yearAgo != null && !yearAgo.isEmpty -> "1 year ago" to yearAgo
                monthAgo != null && !monthAgo.isEmpty -> "1 month ago" to monthAgo
                else -> null
            }
        }
        if (onThisDay != null) {
            val (label, past) = onThisDay
            val emoji = moodEmoji(past.mood)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenDate(past.date) },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "On this day, $label",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (emoji != null) Text(text = emoji, fontSize = 16.sp)
                    }
                    if (past.previewText.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = past.previewText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Shows one starred note from an earlier day
        if (featuredMemory != null) {
            val memoryText = if (featuredMemory.happyStarred && featuredMemory.happy.isNotBlank()) {
                featuredMemory.happy.trim()
            } else {
                featuredMemory.toRemember.trim()
            }
            if (memoryText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extras.goldContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenDate(featuredMemory.date) },
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.StarFilled,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(R.string.memory_from_before),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = extras.onGoldContainer,
                                )
                                Text(
                                    text = DayClock.formatShortDate(featuredMemory.date),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extras.onGoldContainer.copy(alpha = 0.78f),
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = memoryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun WeekStripCard(
    today: LocalDate,
    entriesByDate: Map<String, DayEntry>,
    onSelectDate: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }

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
                .padding(horizontal = 8.dp, vertical = 12.dp),
        ) {
            days.forEach { day ->
                val iso = day.toString()
                val dayEntry = entriesByDate[iso]
                val isToday = day == today
                val moodIdx = dayEntry?.mood?.minus(1)?.takeIf { it in extras.moodTints.indices }
                val circleBg = when {
                    moodIdx != null -> extras.moodTints[moodIdx]
                    dayEntry != null && !dayEntry.isEmpty -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                }
                val emoji = moodEmoji(dayEntry?.mood)
                val weekdayLetter = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDate(iso) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = weekdayLetter,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isToday) MaterialTheme.colorScheme.primary else extras.subtleText,
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .then(
                                if (isToday) Modifier.border(
                                    width = 1.6.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape,
                                ) else Modifier
                            ),
                    ) {
                        if (emoji != null) {
                            Text(text = emoji, fontSize = 16.sp)
                        } else {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isToday) MaterialTheme.colorScheme.primary else extras.subtleText,
                            )
                        }
                    }
                }
            }
        }
    }
}
