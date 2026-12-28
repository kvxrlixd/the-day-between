package io.github.kvxrlixd.thedaybetween.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.components.DayHorizonArc
import io.github.kvxrlixd.thedaybetween.ui.components.MoodPicker
import io.github.kvxrlixd.thedaybetween.ui.components.OfflineBadge
import io.github.kvxrlixd.thedaybetween.ui.components.SaveStatusBadge
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.DayClock
import java.time.LocalDateTime

@Composable
fun TodayScreen(
    entry: DayEntry,
    totalDays: Int,
    streak: Int,
    featuredMemory: DayEntry?,
    onChange: ((DayEntry) -> DayEntry) -> Unit,
    onAddMore: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMemory: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val now = remember { LocalDateTime.now() }
    val greetingRes = when (DayClock.timeOfDay(now)) {
        DayClock.TimeOfDay.MORNING -> R.string.greeting_morning
        DayClock.TimeOfDay.AFTERNOON -> R.string.greeting_afternoon
        DayClock.TimeOfDay.EVENING -> R.string.greeting_evening
        DayClock.TimeOfDay.LATE_NIGHT -> R.string.greeting_night
    }
    val displayDate = remember(entry.date) { DayClock.formatFullDate(entry.date) }
    val progress = remember(now) { DayClock.dayProgress(now) }
    val filledCount = entry.filledPromptCount

    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        // Header row: greeting + memories button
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

            Surface(
                onClick = onOpenHistory,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, extras.cardBorder),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = stringResource(R.string.past_days),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Horizon arc showing where we are in the 4am-4am day
        DayHorizonArc(progress = progress)

        // Hero prompt + subtle streak pill
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.how_was_your_day),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (streak > 0 || totalDays > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(extras.goldContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (streak >= 2) "$streak day streak" else "$totalDays ${if (totalDays == 1) "day" else "days"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.onGoldContainer,
                    )
                }
            }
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
                Text(
                    text = stringResource(R.string.one_line),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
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

        // Primary CTA button
        Button(
            onClick = onAddMore,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(
                imageVector = AppIcons.Edit,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (filledCount > 1) stringResource(R.string.open_full_entry)
                else stringResource(R.string.add_more),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        // Status row: prompt count + animated saved pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            AnimatedVisibility(visible = filledCount > 0, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    text = stringResource(R.string.prompts_filled, filledCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.subtleText,
                )
            }
            SaveStatusBadge(visible = !entry.isEmpty)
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
                        .clickable { onOpenMemory(featuredMemory.date) },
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

        Spacer(Modifier.height(4.dp))
        OfflineBadge(modifier = Modifier.padding(bottom = 8.dp))
    }
}
