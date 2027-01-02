package io.github.kvxrlixd.thedaybetween.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kvxrlixd.thedaybetween.ui.theme.DayBetweenTheme
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

enum class SkyMode(val label: String) {
    AUTO("Auto (by time)"),
    SUN("Sun"),
    DAWN("Dawn"),
    DUSK("Dusk"),
    CLOUD("Cloudy"),
    RAIN("Rain"),
    THUNDERSTORM("Thunderstorm"),
    MOON("Night moon"),
}

enum class ResolvedSky { DAWN, SUN, DUSK, MOON, CLOUD, RAIN, THUNDERSTORM }

fun resolveSky(mode: SkyMode, hour: Int): ResolvedSky = when (mode) {
    SkyMode.AUTO -> when (hour) {
        in 5..7 -> ResolvedSky.DAWN
        in 8..16 -> ResolvedSky.SUN
        in 17..19 -> ResolvedSky.DUSK
        else -> ResolvedSky.MOON
    }
    SkyMode.SUN -> ResolvedSky.SUN
    SkyMode.DAWN -> ResolvedSky.DAWN
    SkyMode.DUSK -> ResolvedSky.DUSK
    SkyMode.CLOUD -> ResolvedSky.CLOUD
    SkyMode.RAIN -> ResolvedSky.RAIN
    SkyMode.THUNDERSTORM -> ResolvedSky.THUNDERSTORM
    SkyMode.MOON -> ResolvedSky.MOON
}

private fun skyLabel(sky: ResolvedSky): String = when (sky) {
    ResolvedSky.DAWN -> "Dawn"
    ResolvedSky.SUN -> "Day"
    ResolvedSky.DUSK -> "Dusk"
    ResolvedSky.MOON -> "Night"
    ResolvedSky.CLOUD -> "Cloudy"
    ResolvedSky.RAIN -> "Rain"
    ResolvedSky.THUNDERSTORM -> "Storm"
}

/** Live timezone clock paired with a calm, animated sky scene. Tap to change the sky mood. */
@Composable
fun SkyBanner(
    skyMode: SkyMode,
    use24HourTime: Boolean,
    onSkyModeChange: (SkyMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = DayBetweenTheme.extras
    var now by remember { mutableStateOf(ZonedDateTime.now(ZoneId.systemDefault())) }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now(ZoneId.systemDefault())
            val msToNextMinute = (60 - now.second) * 1000L
            delay(msToNextMinute.coerceIn(1_000L, 60_000L))
        }
    }

    val sky = resolveSky(skyMode, now.hour)
    val pattern = if (use24HourTime) "HH:mm" else "h:mm a"
    val timeText = remember(now.hour, now.minute, use24HourTime) {
        now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    val zoneShort = remember(now.zone) {
        now.format(DateTimeFormatter.ofPattern("z", Locale.getDefault()))
    }

    val targetTopColor = when (sky) {
        ResolvedSky.DAWN -> Color(0xFF4F5D82)
        ResolvedSky.SUN -> Color(0xFF5D8AA8)
        ResolvedSky.DUSK -> Color(0xFF4C4469)
        ResolvedSky.MOON -> Color(0xFF1A2233)
        ResolvedSky.CLOUD -> Color(0xFF5B6B78)
        ResolvedSky.RAIN -> Color(0xFF3E4E5E)
        ResolvedSky.THUNDERSTORM -> Color(0xFF28303D)
    }
    val targetBottomColor = when (sky) {
        ResolvedSky.DAWN -> Color(0xFFE8A87C)
        ResolvedSky.SUN -> Color(0xFFB7D6E8)
        ResolvedSky.DUSK -> Color(0xFFD98A6C)
        ResolvedSky.MOON -> Color(0xFF2D3A54)
        ResolvedSky.CLOUD -> Color(0xFF9AA8B2)
        ResolvedSky.RAIN -> Color(0xFF6B7C8C)
        ResolvedSky.THUNDERSTORM -> Color(0xFF485263)
    }
    val topColor by animateColorAsState(targetTopColor, tween(450), label = "skyTop")
    val bottomColor by animateColorAsState(targetBottomColor, tween(450), label = "skyBottom")

    val infinite = rememberInfiniteTransition(label = "skyAnim")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "drift",
    )
    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    val rainPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "rainPhase",
    )

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Sky scene") },
            text = {
                Column {
                    SkyMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSkyModeChange(mode)
                                    showPicker = false
                                }
                                .padding(vertical = 4.dp),
                        ) {
                            RadioButton(
                                selected = mode == skyMode,
                                onClick = {
                                    onSkyModeChange(mode)
                                    showPicker = false
                                },
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Close") }
            },
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, extras.cardBorder.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { showPicker = true },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.verticalGradient(listOf(topColor, bottomColor)))
                when (sky) {
                    ResolvedSky.SUN -> drawSunScene(drift, breathe)
                    ResolvedSky.DAWN -> drawHorizonSunScene(breathe, isDawn = true)
                    ResolvedSky.DUSK -> drawHorizonSunScene(breathe, isDawn = false)
                    ResolvedSky.MOON -> drawMoonScene(breathe)
                    ResolvedSky.CLOUD -> drawCloudScene(drift, storm = false)
                    ResolvedSky.RAIN -> {
                        drawCloudScene(drift, storm = false)
                        drawRain(rainPhase)
                    }
                    ResolvedSky.THUNDERSTORM -> {
                        drawLightningFlash(drift)
                        drawCloudScene(drift, storm = true)
                        drawRain(rainPhase)
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
            ) {
                Column {
                    Text(
                        text = timeText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = (-0.5).sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = zoneShort,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Text(
                            text = skyLabel(sky),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSunScene(drift: Float, breathe: Float) {
    val cx = size.width * 0.80f
    val cy = size.height * 0.48f
    val r = 15.dp.toPx()

    // Soft halo
    drawCircle(
        color = Color(0xFFFFE599).copy(alpha = 0.25f + 0.1f * breathe),
        radius = r * (1.85f + 0.18f * breathe),
        center = Offset(cx, cy),
    )

    // Slow minimal rays
    val rays = 8
    val angleBase = drift * 2f * PI.toFloat()
    for (i in 0 until rays) {
        val a = angleBase + i * (2f * PI.toFloat() / rays)
        val inner = r * 1.25f
        val outer = r * 1.62f
        drawLine(
            color = Color(0xFFFFF3C4).copy(alpha = 0.8f),
            start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
            end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    drawCircle(color = Color(0xFFFFE082), radius = r, center = Offset(cx, cy))
}

private fun DrawScope.drawHorizonSunScene(breathe: Float, isDawn: Boolean) {
    val cx = size.width * 0.80f
    val horizonY = size.height * 0.72f
    val sunY = if (isDawn) horizonY - 4.dp.toPx() - breathe * 4.dp.toPx()
    else horizonY - 2.dp.toPx() + breathe * 4.dp.toPx()

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD580).copy(alpha = 0.5f), Color.Transparent),
            center = Offset(cx, sunY),
            radius = 40.dp.toPx(),
        ),
        radius = 40.dp.toPx(),
        center = Offset(cx, sunY),
    )
    drawCircle(color = Color(0xFFFFD180), radius = 16.dp.toPx(), center = Offset(cx, sunY))

    // Calm horizon band
    drawRect(
        color = Color.Black.copy(alpha = 0.16f),
        topLeft = Offset(0f, horizonY),
        size = Size(size.width, size.height - horizonY),
    )
    drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(0f, horizonY),
        end = Offset(size.width, horizonY),
        strokeWidth = 1.dp.toPx(),
    )
}

private fun DrawScope.drawMoonScene(breathe: Float) {
    val cx = size.width * 0.81f
    val cy = size.height * 0.45f
    val r = 16.dp.toPx()

    // Twinkling stars
    val stars = listOf(
        Triple(0.56f, 0.25f, 0.0f),
        Triple(0.64f, 0.62f, 0.5f),
        Triple(0.71f, 0.22f, 0.8f),
        Triple(0.90f, 0.26f, 0.3f),
        Triple(0.88f, 0.70f, 0.9f),
        Triple(0.61f, 0.42f, 0.2f),
    )
    stars.forEach { (fx, fy, offset) ->
        val twinkle = 0.35f + 0.65f * ((sin((breathe + offset) * PI).toFloat()).let { it * it })
        drawCircle(
            color = Color(0xFFFDF6DC).copy(alpha = twinkle),
            radius = 1.7.dp.toPx(),
            center = Offset(size.width * fx, size.height * fy),
        )
    }

    // Soft moon halo
    drawCircle(
        color = Color(0xFFE8EEF5).copy(alpha = 0.14f + 0.06f * breathe),
        radius = r * 1.9f,
        center = Offset(cx, cy),
    )

    // Crescent moon drawn cleanly
    drawCircle(color = Color(0xFFF5E6B8), radius = r, center = Offset(cx, cy))
    drawCircle(
        color = Color(0xFF212B40),
        radius = r * 0.86f,
        center = Offset(cx + r * 0.42f, cy - r * 0.28f),
    )
}

private fun DrawScope.drawCloudScene(drift: Float, storm: Boolean) {
    val shift = sin(drift * 2f * PI).toFloat() * 10.dp.toPx()
    val cloudColor = if (storm) Color(0xFFCFD8DC).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.82f)
    val baseCx = size.width * 0.79f + shift
    val baseCy = size.height * 0.42f

    // Back puff
    drawCircle(cloudColor.copy(alpha = 0.5f), radius = 14.dp.toPx(), center = Offset(baseCx - 16.dp.toPx(), baseCy + 2.dp.toPx()))
    // Front cloud body
    drawCircle(cloudColor, radius = 15.dp.toPx(), center = Offset(baseCx - 8.dp.toPx(), baseCy - 2.dp.toPx()))
    drawCircle(cloudColor, radius = 18.dp.toPx(), center = Offset(baseCx + 8.dp.toPx(), baseCy - 5.dp.toPx()))
    drawCircle(cloudColor, radius = 12.dp.toPx(), center = Offset(baseCx + 22.dp.toPx(), baseCy + 2.dp.toPx()))
    drawRoundRect(
        color = cloudColor,
        topLeft = Offset(baseCx - 22.dp.toPx(), baseCy - 1.dp.toPx()),
        size = Size(54.dp.toPx(), 16.dp.toPx()),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
    )
}

private fun DrawScope.drawRain(phase: Float) {
    val dropColor = Color(0xFFCFE8F7).copy(alpha = 0.78f)
    val drops = listOf(0.70f, 0.74f, 0.78f, 0.82f, 0.86f)
    drops.forEachIndexed { idx, fx ->
        val p = (phase + idx * 0.23f) % 1f
        val startX = size.width * fx - p * 6.dp.toPx()
        val startY = size.height * 0.52f + p * 34.dp.toPx()
        drawLine(
            color = dropColor.copy(alpha = (1f - p) * 0.85f),
            start = Offset(startX, startY),
            end = Offset(startX - 3.dp.toPx(), startY + 8.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawLightningFlash(drift: Float) {
    // Subtle occasional soft flash during storm cycle
    val flashWindow = drift in 0.42f..0.445f || drift in 0.86f..0.875f
    if (!flashWindow) return
    drawRect(color = Color(0xFFFFF8D6).copy(alpha = 0.22f))
    val x = size.width * 0.79f
    val bolt = Path().apply {
        moveTo(x + 2.dp.toPx(), size.height * 0.44f)
        lineTo(x - 5.dp.toPx(), size.height * 0.64f)
        lineTo(x + 1.dp.toPx(), size.height * 0.64f)
        lineTo(x - 4.dp.toPx(), size.height * 0.86f)
        lineTo(x + 7.dp.toPx(), size.height * 0.59f)
        lineTo(x + 1.dp.toPx(), size.height * 0.59f)
        close()
    }
    drawPath(bolt, color = Color(0xFFFFE57F).copy(alpha = 0.92f))
}
