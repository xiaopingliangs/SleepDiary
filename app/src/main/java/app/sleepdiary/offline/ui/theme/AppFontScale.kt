package app.sleepdiary.offline.ui.theme

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * User-controlled text scale for this app.
 *
 * The factor multiplies the system font scale instead of replacing it, so the
 * device accessibility setting keeps working. The choice is a local display
 * preference: it is intentionally excluded from Room data and backups.
 */
enum class AppFontScale(val label: String, val factor: Float) {
    SMALL("小", 0.90f),
    STANDARD("标准", 1.00f),
    LARGE("大", 1.12f),
    EXTRA_LARGE("特大", 1.25f);

    companion object {
        fun fromStored(value: String?): AppFontScale =
            entries.firstOrNull { it.name == value } ?: STANDARD
    }
}

val LocalAppFontScale = staticCompositionLocalOf { AppFontScale.STANDARD }
val LocalAppFontScaleChanged = staticCompositionLocalOf<(AppFontScale) -> Unit> { {} }

class AppFontScalePreference(context: Context) {
    private val preferences = context.getSharedPreferences("public_display", Context.MODE_PRIVATE)

    fun selected(): AppFontScale =
        AppFontScale.fromStored(preferences.getString(KEY_FONT_SCALE, null))

    fun setSelected(scale: AppFontScale) {
        preferences.edit().putString(KEY_FONT_SCALE, scale.name).apply()
    }

    companion object {
        private const val KEY_FONT_SCALE = "font_scale"
    }
}

@Composable
fun AppFontScaleSetting(
    selected: AppFontScale,
    onSelected: (AppFontScale) -> Unit,
) {
    val palette = LocalSleepDiaryPalette.current
    OrangeCard {
        Text("字体大小", style = MaterialTheme.typography.titleMedium)
        Text(
            "只改变本应用的文字大小，会叠加系统字体设置。",
            style = MaterialTheme.typography.bodySmall,
            color = palette.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppFontScale.entries.chunked(2).forEach { rowScales ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowScales.forEach { scale ->
                        FilterChip(
                            selected = selected == scale,
                            onClick = { onSelected(scale) },
                            label = {
                                Text(
                                    text = scale.label,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("font_scale_${scale.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = palette.surfaceVariant,
                                labelColor = palette.onSurfaceVariant,
                                selectedContainerColor = palette.primaryContainer,
                                selectedLabelColor = palette.onPrimaryContainer,
                            ),
                        )
                    }
                }
            }
        }
    }
}
