package app.sleepdiary.offline.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

@Composable
fun SleepDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: AppFontScale = LocalAppFontScale.current,
    onFontScaleChanged: (AppFontScale) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkOrangePalette else LightOrangePalette
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalSleepDiaryPalette provides palette,
        LocalAppFontScale provides fontScale,
        LocalAppFontScaleChanged provides onFontScaleChanged,
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale * fontScale.factor,
        ),
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(darkTheme),
            typography = SleepDiaryTypography,
            shapes = SleepDiaryShapes,
            content = content,
        )
    }
}
