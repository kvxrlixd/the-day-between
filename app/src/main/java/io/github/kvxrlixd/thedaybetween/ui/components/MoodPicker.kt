package io.github.kvxrlixd.thedaybetween.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme

data class MoodOption(val value: Int, val emoji: String, @StringRes val labelRes: Int)

val MoodOptions = listOf(
    MoodOption(1, "😞", R.string.mood_very_bad),
    MoodOption(2, "🙁", R.string.mood_bad),
    MoodOption(3, "😐", R.string.mood_okay),
    MoodOption(4, "🙂", R.string.mood_good),
    MoodOption(5, "😄", R.string.mood_great),
)

fun moodEmoji(value: Int?): String? = MoodOptions.firstOrNull { it.value == value }?.emoji

/** Mood is saved as 1 to 5. Tapping the chosen face again clears it. */
@Composable
fun MoodPicker(
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = DayBetweenTheme.extras
    val haptics = LocalHapticFeedback.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        MoodOptions.forEachIndexed { index, option ->
            val isSelected = selected == option.value
            val hasSelection = selected != null

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) extras.moodTints[index] else Color.Transparent,
                animationSpec = tween(durationMillis = 220),
                label = "moodBg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) extras.moodBorders[index] else Color.Transparent,
                animationSpec = tween(durationMillis = 220),
                label = "moodBorder",
            )
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.06f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "moodScale",
            )
            val emojiScale by animateFloatAsState(
                targetValue = if (isSelected) 1.14f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "moodEmojiScale",
            )
            val itemAlpha by animateFloatAsState(
                targetValue = if (hasSelection && !isSelected) 0.58f else 1f,
                animationSpec = tween(durationMillis = 200),
                label = "moodAlpha",
            )

            val shape = RoundedCornerShape(16.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .alpha(itemAlpha)
                    .clip(shape)
                    .background(bgColor)
                    .border(width = 1.dp, color = borderColor, shape = shape)
                    .selectable(selected = isSelected, role = Role.RadioButton) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(if (isSelected) null else option.value)
                    }
                    .padding(vertical = 12.dp, horizontal = 2.dp),
            ) {
                Text(
                    text = option.emoji,
                    fontSize = 30.sp,
                    modifier = Modifier.scale(emojiScale),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(option.labelRes),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface
                    else extras.subtleText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}
