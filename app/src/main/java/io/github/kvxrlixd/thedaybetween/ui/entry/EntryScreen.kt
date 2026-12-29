package io.github.kvxrlixd.thedaybetween.ui.entry

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.data.DayEntry
import io.github.kvxrlixd.thedaybetween.ui.components.AppIcons
import io.github.kvxrlixd.thedaybetween.ui.components.MoodPicker
import io.github.kvxrlixd.thedaybetween.ui.components.SaveStatusBadge
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import io.github.kvxrlixd.thedaybetween.util.DayClock
import io.github.kvxrlixd.thedaybetween.util.JournalExporter
import io.github.kvxrlixd.thedaybetween.util.JournalStats

@Composable
fun EntryScreen(
    entry: DayEntry,
    onChange: ((DayEntry) -> DayEntry) -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val extras = DayBetweenTheme.extras
    val displayDate = remember(entry.date) { DayClock.formatFullDate(entry.date) }
    val relativeLabel = remember(entry.date) {
        when {
            DayClock.isToday(entry.date) -> R.string.today
            DayClock.isYesterday(entry.date) -> R.string.yesterday
            else -> null
        }
    }
    val words = remember(entry) { JournalStats.wordCount(entry) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = onDone,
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
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (relativeLabel != null) {
                        Text(
                            text = stringResource(relativeLabel),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (words > 0) {
                        Text(
                            text = "$words ${if (words == 1) "word" else "words"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.subtleText,
                        )
                    }
                }
            }
            if (!entry.isEmpty) {
                IconButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Entry", JournalExporter.formatEntryText(entry)))
                        Toast.makeText(context, context.getString(R.string.copied), Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Icon(
                        imageVector = AppIcons.Copy,
                        contentDescription = stringResource(R.string.copy_entry),
                        tint = extras.subtleText,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = stringResource(R.string.delete_entry),
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        modifier = Modifier.size(19.dp),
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

        PromptCard(
            labelRes = R.string.field_did,
            value = entry.did,
            accentColor = MaterialTheme.colorScheme.primary,
            onValueChange = { v -> onChange { it.copy(did = v) } },
        )

        PromptCard(
            labelRes = R.string.field_remember,
            value = entry.toRemember,
            accentColor = extras.gold,
            starred = entry.rememberStarred,
            onToggleStar = { onChange { it.copy(rememberStarred = !it.rememberStarred) } },
            onValueChange = { v -> onChange { it.copy(toRemember = v) } },
        )

        PromptCard(
            labelRes = R.string.field_happy,
            value = entry.happy,
            accentColor = extras.savedGreen,
            starred = entry.happyStarred,
            onToggleStar = { onChange { it.copy(happyStarred = !it.happyStarred) } },
            onValueChange = { v -> onChange { it.copy(happy = v) } },
        )

        PromptCard(
            labelRes = R.string.field_frustration,
            value = entry.frustration,
            accentColor = Color(0xFFB56E66),
            onValueChange = { v -> onChange { it.copy(frustration = v) } },
        )

        PromptCard(
            labelRes = R.string.field_plan,
            value = entry.plan,
            accentColor = MaterialTheme.colorScheme.secondary,
            onValueChange = { v -> onChange { it.copy(plan = v) } },
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SaveStatusBadge(visible = !entry.isEmpty)
        }

        Button(
            onClick = onDone,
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
                imageVector = AppIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.done), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PromptCard(
    @StringRes labelRes: Int,
    value: String,
    accentColor: Color,
    starred: Boolean? = null,
    onToggleStar: (() -> Unit)? = null,
    onValueChange: (String) -> Unit,
) {
    val extras = DayBetweenTheme.extras
    val haptics = LocalHapticFeedback.current
    val isStarred = starred == true

    val starTint by animateColorAsState(
        targetValue = if (isStarred) extras.gold else extras.subtleText.copy(alpha = 0.65f),
        label = "starTint",
    )
    val starScale by animateFloatAsState(
        targetValue = if (isStarred) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "starScale",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isStarred) extras.gold.copy(alpha = 0.45f) else extras.cardBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 18.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentColor),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (starred != null && onToggleStar != null) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleStar()
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (isStarred) AppIcons.StarFilled else AppIcons.StarOutline,
                            contentDescription = stringResource(
                                if (isStarred) R.string.unstar_memory else R.string.star_memory,
                            ),
                            tint = starTint,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(starScale),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                textStyle = MaterialTheme.typography.bodyLarge,
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = extras.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
