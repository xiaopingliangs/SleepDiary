package app.sleepdiary.offline.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Semantic warm-orange palette. See docs/ORANGE_UI_SPEC.md.
 * Raw values stay here; screens consume semantic tokens only.
 */
data class SleepDiaryPalette(
    val background: Color,
    val backgroundBottom: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceAccent: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val primaryGradientStart: Color,
    val primaryGradientEnd: Color,
    val secondaryGradientStart: Color,
    val secondaryGradientEnd: Color,
    val onSecondaryGradient: Color,
    val titleGradientStart: Color,
    val titleGradientEnd: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val ripple: Color,
)

val LightOrangePalette = SleepDiaryPalette(
    background = Color(0xFFFFF9F1),
    backgroundBottom = Color(0xFFF4E3D1),
    surface = Color(0xFFFFFCF7),
    surfaceVariant = Color(0xFFF2E2D1),
    surfaceAccent = Color(0xFFF8E4D3),
    onBackground = Color(0xFF2B1C14),
    onSurface = Color(0xFF2B1C14),
    onSurfaceVariant = Color(0xFF6D5748),
    primary = Color(0xFFA34F30),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF5DDC9),
    onPrimaryContainer = Color(0xFF4A2414),
    primaryGradientStart = Color(0xFFB65E39),
    primaryGradientEnd = Color(0xFF8E3E24),
    secondaryGradientStart = Color(0xFF8A5D46),
    secondaryGradientEnd = Color(0xFF6E4632),
    onSecondaryGradient = Color(0xFFFFFFFF),
    titleGradientStart = Color(0xFF7A3422),
    titleGradientEnd = Color(0xFFA34F30),
    outline = Color(0xFFA98B77),
    outlineVariant = Color(0xFFE6D2C0),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    success = Color(0xFF5A6B45),
    successContainer = Color(0xFFE9EBD8),
    onSuccessContainer = Color(0xFF30391F),
    warning = Color(0xFF8A5A00),
    warningContainer = Color(0xFFFBE7C3),
    onWarningContainer = Color(0xFF4A2A00),
    ripple = Color(0x33A34F30),
)

val DarkOrangePalette = SleepDiaryPalette(
    background = Color(0xFF1C1310),
    backgroundBottom = Color(0xFF120C0A),
    surface = Color(0xFF261A15),
    surfaceVariant = Color(0xFF34241C),
    surfaceAccent = Color(0xFF38251C),
    onBackground = Color(0xFFF6EAE1),
    onSurface = Color(0xFFF6EAE1),
    onSurfaceVariant = Color(0xFFD8C0AD),
    primary = Color(0xFFF0B28A),
    onPrimary = Color(0xFF4A2414),
    primaryContainer = Color(0xFF5A3020),
    onPrimaryContainer = Color(0xFFFFE1CC),
    primaryGradientStart = Color(0xFFB65E39),
    primaryGradientEnd = Color(0xFF8E3E24),
    secondaryGradientStart = Color(0xFF5A3A2A),
    secondaryGradientEnd = Color(0xFF3A251B),
    onSecondaryGradient = Color(0xFFFFF1E5),
    titleGradientStart = Color(0xFFF4C6A4),
    titleGradientEnd = Color(0xFFE6A37B),
    outline = Color(0xFFB08A72),
    outlineVariant = Color(0xFF4B3428),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1A16),
    onErrorContainer = Color(0xFFFFDAD6),
    success = Color(0xFFC3D5A4),
    successContainer = Color(0xFF2F3B23),
    onSuccessContainer = Color(0xFFE6EFD6),
    warning = Color(0xFFF2C47E),
    warningContainer = Color(0xFF4A2E00),
    onWarningContainer = Color(0xFFFFDDA6),
    ripple = Color(0x40FFFFFF),
)

val LocalSleepDiaryPalette = staticCompositionLocalOf { LightOrangePalette }

internal fun SleepDiaryPalette.toColorScheme(dark: Boolean): ColorScheme {
    val scheme = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondaryGradientStart,
            onSecondary = onSecondaryGradient,
            secondaryContainer = secondaryGradientEnd,
            onSecondaryContainer = onSecondaryGradient,
            tertiary = primary,
            onTertiary = onPrimary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceTint = primary,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            onError = onError,
            errorContainer = errorContainer,
            onErrorContainer = onErrorContainer,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondaryGradientStart,
            onSecondary = onSecondaryGradient,
            secondaryContainer = secondaryGradientEnd,
            onSecondaryContainer = onSecondaryGradient,
            tertiary = primary,
            onTertiary = onPrimary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceTint = primary,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            onError = onError,
            errorContainer = errorContainer,
            onErrorContainer = onErrorContainer,
        )
    }
    return scheme.copy(
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceVariant,
        surfaceContainerHighest = surfaceVariant,
        inverseSurface = onSurface,
        inverseOnSurface = surface,
        scrim = Color.Black,
    )
}

val SleepDiaryTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 44.sp,
        lineHeight = 54.sp,
        letterSpacing = (-0.02).em,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.02).em,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.02).em,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.02).em,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.01).em,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.em,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.em,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.em,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.em,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.01.em,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.01.em,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.01.em,
    ),
)

val SleepDiaryShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
