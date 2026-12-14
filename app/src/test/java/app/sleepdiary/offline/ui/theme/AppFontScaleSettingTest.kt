package app.sleepdiary.offline.ui.theme

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AppFontScaleSettingTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun everyChoiceIsSelectableAndAppliesImmediately() {
        var selected by mutableStateOf(AppFontScale.STANDARD)
        compose.setContent {
            SleepDiaryTheme(fontScale = selected, onFontScaleChanged = { selected = it }) {
                AppFontScaleSetting(selected, { selected = it })
            }
        }

        AppFontScale.entries.forEach { scale ->
            compose.onNodeWithTag("font_scale_${scale.name.lowercase()}").performClick()
            compose.runOnIdle { assertEquals(scale, selected) }
        }
        assertEquals(AppFontScale.EXTRA_LARGE, selected)
    }
}
