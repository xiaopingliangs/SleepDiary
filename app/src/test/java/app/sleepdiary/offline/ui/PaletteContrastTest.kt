package app.sleepdiary.offline.ui

import androidx.compose.ui.graphics.Color
import app.sleepdiary.offline.ui.theme.DarkOrangePalette
import app.sleepdiary.offline.ui.theme.LightOrangePalette
import app.sleepdiary.offline.ui.theme.SleepDiaryPalette
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteContrastTest {
    private fun channel(value: Float): Double {
        val v = value.toDouble()
        return if (v <= 0.04045) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }

    private fun luminance(color: Color): Double =
        0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun ratio(a: Color, b: Color): Double {
        val x = luminance(a)
        val y = luminance(b)
        val lighter = maxOf(x, y)
        val darker = minOf(x, y)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertReadable(palette: SleepDiaryPalette, name: String) {
        val pairs = listOf(
            "onBackground/background" to (palette.onBackground to palette.background),
            "onSurface/surface" to (palette.onSurface to palette.surface),
            "onSurface/surfaceAccent" to (palette.onSurface to palette.surfaceAccent),
            "onSurfaceVariant/background" to (palette.onSurfaceVariant to palette.background),
            "onSurfaceVariant/surface" to (palette.onSurfaceVariant to palette.surface),
            "onSurfaceVariant/surfaceVariant" to (palette.onSurfaceVariant to palette.surfaceVariant),
            "primary/background" to (palette.primary to palette.background),
            "onPrimary/primary" to (palette.onPrimary to palette.primary),
            "buttonText/buttonStart" to (Color.White to palette.primaryGradientStart),
            "buttonText/buttonEnd" to (Color.White to palette.primaryGradientEnd),
            "onPrimaryContainer/primaryContainer" to (palette.onPrimaryContainer to palette.primaryContainer),
            "onSuccessContainer/successContainer" to (palette.onSuccessContainer to palette.successContainer),
            "onWarningContainer/warningContainer" to (palette.onWarningContainer to palette.warningContainer),
            "onErrorContainer/errorContainer" to (palette.onErrorContainer to palette.errorContainer),
            "title/background" to (palette.titleGradientStart to palette.background),
        )
        pairs.forEach { (label, colors) ->
            val value = ratio(colors.first, colors.second)
            assertTrue("$name $label contrast $value is below 4.5", value >= 4.5)
        }
    }

    @Test fun lightPaletteRemainsReadable() = assertReadable(LightOrangePalette, "light")

    @Test fun darkPaletteRemainsReadable() = assertReadable(DarkOrangePalette, "dark")
}
