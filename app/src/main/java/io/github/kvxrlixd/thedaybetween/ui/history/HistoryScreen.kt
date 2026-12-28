package io.github.kvxrlixd.thedaybetween.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import io.github.kvxrlixd.thedaybetween.ui.components.moodEmoji
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.DayClock

@Composable
fun HistoryScreen(
    entries: List<DayEntry>,
    starredEntries: List<DayEntry>,
    streak: Int,
    onBack: () -> Unit,
    onSelectEntry: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    var showStarredOnly by rememberSaveable { mutableStateOf(false) }
    val visibleEntries = if (showStarredOnly) starredEntries else entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            ) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.memories),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Spacer(Modifier.height(16.dp))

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
                    .padding(vertical = 14.dp),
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

        Spacer(Modifier.height(14.dp))

        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = !showStarredOnly,
                onClick = { showStarredOnly = false },
                label = { Text(stringResource(R.string.all_days)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
            FilterChip(
                selected = showStarredOnly,
                onClick = { showStarredOnly = true },
                label = { Text(stringResource(R.string.starred)) },
                leadingIcon = {
                    Icon(
                        imageVector = if (showStarredOnly) AppIcons.StarFilled else AppIcons.StarOutline,
                        contentDescription = null,
                        tint = extras.gold,
                        modifier = Modifier.size(16.dp),
                    )
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = extras.goldContainer,
                    selectedLabelColor = extras.onGoldContainer,
                ),
            )
        }

        Spacer(Modifier.height(10.dp))

        if (visibleEntries.isEmpty()) {
            EmptyHistoryState(showStarredOnly = showStarredOnly)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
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
    val dateLabel = remember(entry.date) {
        when {
            DayClock.isToday(entry.date) -> null
            DayClock.isYesterday(entry.date) -> R.string.yesterday
            else -> null
        }
    }
    val isToday = remember(entry.date) { DayClock.isToday(entry.date) }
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
            modifier = Modifier.padding(16.dp),
        ) {
            // Mood badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBg),
            ) {
                if (emoji != null) {
                    Text(text = emoji, fontSize = 24.sp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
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
                    } else if (dateLabel != null) {
                        Text(
                            text = stringResource(dateLabel),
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
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.previewText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.subtleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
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
private fun EmptyHistoryState(showStarredOnly: Boolean) {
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
                .size(64.dp)
                .clip(CircleShape)
                .background(if (showStarredOnly) extras.goldContainer else MaterialTheme.colorScheme.primaryContainer),
        ) {
            Icon(
                imageVector = if (showStarredOnly) AppIcons.StarOutline else AppIcons.History,
                contentDescription = null,
                tint = if (showStarredOnly) extras.gold else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(if (showStarredOnly) R.string.no_starred_title else R.string.no_entries_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(if (showStarredOnly) R.string.no_starred_body else R.string.no_entries_body),
            style = MaterialTheme.typography.bodyMedium,
            color = extras.subtleText,
            textAlign = TextAlign.Center,
        )
    }
}
