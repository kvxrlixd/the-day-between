package io.github.kvxrlixd.thedaybetween.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class DayBetweenExtras(
    val cardBorder: Color,
    val subtleText: Color,
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val savedGreen: Color,
    val savedGreenContainer: Color,
    val moodTints: List<Color>,
    val moodBorders: List<Color>,
)

private val LightExtras = DayBetweenExtras(
    cardBorder = Color(0xFFE5DDD0),
    subtleText = Color(0xFF66737C),
    gold = Color(0xFFC58A29),
    goldContainer = Color(0xFFFDF0D5),
    onGoldContainer = Color(0xFF5D3F0B),
    savedGreen = Color(0xFF2F6F4E),
    savedGreenContainer = Color(0xFFE3F2E9),
    moodTints = listOf(
        Color(0xFFF5E6E4), // 1 - Very bad
        Color(0xFFF5ECE0), // 2 - Bad
        Color(0xFFEBEFF2), // 3 - Okay
        Color(0xFFE3F0E8), // 4 - Good
        Color(0xFFFDF0D5), // 5 - Great
    ),
    moodBorders = listOf(
        Color(0xFFD9B2AD),
        Color(0xFFDCC4A6),
        Color(0xFFB8C7D1),
        Color(0xFFA7CEB6),
        Color(0xFFE7C57D),
    ),
)

private val DarkExtras = DayBetweenExtras(
    cardBorder = Color(0xFF2B353C),
    subtleText = Color(0xFF9AA8B2),
    gold = Color(0xFFF4C77B),
    goldContainer = Color(0xFF3A301F),
    onGoldContainer = Color(0xFFF8DFA8),
    savedGreen = Color(0xFF7BC89D),
    savedGreenContainer = Color(0xFF1E3328),
    moodTints = listOf(
        Color(0xFF3A2524),
        Color(0xFF382D20),
        Color(0xFF253038),
        Color(0xFF1F3328),
        Color(0xFF3A301F),
    ),
    moodBorders = listOf(
        Color(0xFF7D4B48),
        Color(0xFF7A6142),
        Color(0xFF4F6778),
        Color(0xFF46785C),
        Color(0xFF8C723C),
    ),
)

val LocalDayBetweenExtras = staticCompositionLocalOf { LightExtras }

private val Light: ColorScheme = lightColorScheme(
    primary = Color(0xFF3B5B6E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E4EE),
    onPrimaryContainer = Color(0xFF162C38),
    secondary = Color(0xFF5D727F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE7DC),
    onSecondaryContainer = Color(0xFF243139),
    tertiary = Color(0xFFC58A29),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFDF0D5),
    onTertiaryContainer = Color(0xFF5D3F0B),
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF1D272E),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF1D272E),
    surfaceVariant = Color(0xFFF2ECE2),
    onSurfaceVariant = Color(0xFF58656E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDFBF8),
    surfaceContainer = Color(0xFFF4EFE7),
    surfaceContainerHigh = Color(0xFFEDE6DA),
    outline = Color(0xFFB7C0C6),
    outlineVariant = Color(0xFFE5DDD0),
)

private val Dark: ColorScheme = darkColorScheme(
    primary = Color(0xFFA9CBE0),
    onPrimary = Color(0xFF102A3A),
    primaryContainer = Color(0xFF284354),
    onPrimaryContainer = Color(0xFFD5E9F6),
    secondary = Color(0xFF9EB4C2),
    onSecondary = Color(0xFF1A2933),
    secondaryContainer = Color(0xFF222B31),
    onSecondaryContainer = Color(0xFFD7E3EA),
    tertiary = Color(0xFFF4C77B),
    onTertiary = Color(0xFF3D2800),
    tertiaryContainer = Color(0xFF3A301F),
    onTertiaryContainer = Color(0xFFF8DFA8),
    background = Color(0xFF12171B),
    onBackground = Color(0xFFE7EDF1),
    surface = Color(0xFF12171B),
    onSurface = Color(0xFFE7EDF1),
    surfaceVariant = Color(0xFF1E262C),
    onSurfaceVariant = Color(0xFF9AA8B2),
    surfaceContainerLowest = Color(0xFF161C20),
    surfaceContainerLow = Color(0xFF1A2126),
    surfaceContainer = Color(0xFF1F272D),
    surfaceContainerHigh = Color(0xFF263038),
    outline = Color(0xFF4A5862),
    outlineVariant = Color(0xFF2B353C),
)

private val base = Typography()

private val LargeText = Typography(
    headlineLarge = base.headlineLarge.copy(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = base.headlineMedium.copy(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = base.titleLarge.copy(
        fontSize = 21.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = base.titleMedium.copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
    ),
    bodyLarge = base.bodyLarge.copy(
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = base.bodyMedium.copy(
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = base.labelLarge.copy(
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = base.labelMedium.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
    ),
)

private val AppShapes = Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
)

object DayBetweenTheme {
    val extras: DayBetweenExtras
        @Composable
        get() = LocalDayBetweenExtras.current
}

@Composable
fun DayBetweenTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalDayBetweenExtras provides if (dark) DarkExtras else LightExtras) {
        MaterialTheme(
            colorScheme = if (dark) Dark else Light,
            typography = LargeText,
            shapes = AppShapes,
            content = content,
        )
    }
}
