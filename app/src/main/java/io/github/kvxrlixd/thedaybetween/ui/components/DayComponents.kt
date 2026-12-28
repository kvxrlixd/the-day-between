package io.github.kvxrlixd.thedaybetween.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.kvxrlixd.thedaybetween.R
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import kotlin.math.PI
import kotlin.math.sin

/** Shows where you are in the current 4 am to 4 am day. */
@Composable
fun DayHorizonArc(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val extras = DayBetweenTheme.extras
    val lineColor = extras.cardBorder
    val gold = extras.gold
    val accentTrack = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

    val transition = rememberInfiniteTransition(label = "orbPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
    ) {
        val horizontalPad = 12.dp.toPx()
        val trackStart = horizontalPad
        val trackEnd = size.width - horizontalPad
        val trackWidth = (trackEnd - trackStart).coerceAtLeast(1f)
        val centerY = size.height * 0.68f
        val clamped = progress.coerceIn(0f, 1f)
        val orbX = trackStart + trackWidth * clamped
        val arcLift = sin(clamped * PI).toFloat() * 11.dp.toPx()
        val orbY = centerY - arcLift

        // Base horizon line
        drawLine(
            color = lineColor,
            start = Offset(trackStart, centerY),
            end = Offset(trackEnd, centerY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Passed portion of the day
        drawLine(
            color = accentTrack,
            start = Offset(trackStart, centerY),
            end = Offset(orbX, centerY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Soft glowing aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(orbX, orbY),
                radius = 13.dp.toPx() * pulse,
            ),
            radius = 13.dp.toPx() * pulse,
            center = Offset(orbX, orbY),
        )

        // Golden sun/orb
        drawCircle(
            color = gold,
            radius = 4.8.dp.toPx(),
            center = Offset(orbX, orbY),
        )
    }
}

@Composable
fun SaveStatusBadge(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val extras = DayBetweenTheme.extras
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + scaleIn(tween(240), initialScale = 0.92f),
        exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.95f),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(extras.savedGreenContainer)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                tint = extras.savedGreen,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.saved),
                style = MaterialTheme.typography.labelMedium,
                color = extras.savedGreen,
            )
        }
    }
}

@Composable
fun OfflineBadge(modifier: Modifier = Modifier) {
    val extras = DayBetweenTheme.extras
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = AppIcons.Lock,
            contentDescription = null,
            tint = extras.subtleText,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.offline_note),
            style = MaterialTheme.typography.labelMedium,
            color = extras.subtleText,
        )
    }
}
