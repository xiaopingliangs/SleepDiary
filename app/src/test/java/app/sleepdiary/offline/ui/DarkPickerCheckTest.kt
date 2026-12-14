package app.sleepdiary.offline.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import app.sleepdiary.offline.ui.diary.DiaryField
import app.sleepdiary.offline.ui.diary.TimePickerDialog
import app.sleepdiary.offline.ui.theme.SleepDiaryTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.time.LocalDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DarkPickerCheckTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun advancedDatePickerUsesVisibleTextColourInDarkTheme() {
        compose.setContent {
            SleepDiaryTheme(darkTheme = true) {
                TimePickerDialog(
                    DiaryField.BED,
                    LocalDateTime.parse("2026-09-09T22:00"),
                    advancedInitially = true,
                    onDismiss = {},
                    onConfirm = {},
                )
            }
        }
        compose.waitForIdle()
        val dialog = checkNotNull(ShadowDialog.getLatestDialog())
        val pickers = mutableListOf<android.widget.NumberPicker>()
        fun walk(view: android.view.View) {
            if (view is android.widget.NumberPicker) pickers += view
            if (view is android.view.ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        walk(checkNotNull(dialog.window).decorView)
        assertTrue("expected spinner NumberPickers inside DatePicker", pickers.isNotEmpty())
        val expected = 0xFFF6EAE1.toInt()
        pickers.forEach { assertEquals(expected, it.textColor) }
    }
}
