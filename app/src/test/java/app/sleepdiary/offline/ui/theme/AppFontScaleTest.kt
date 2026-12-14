package app.sleepdiary.offline.ui.theme

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AppFontScaleTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun clearPreference() {
        context.getSharedPreferences("public_display", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun defaultsToStandard() {
        assertEquals(AppFontScale.STANDARD, AppFontScalePreference(context).selected())
    }

    @Test
    fun selectionPersistsAcrossPreferenceInstances() {
        AppFontScalePreference(context).setSelected(AppFontScale.EXTRA_LARGE)

        assertEquals(AppFontScale.EXTRA_LARGE, AppFontScalePreference(context).selected())
    }

    @Test
    fun unknownStoredValueFallsBackToStandard() {
        context.getSharedPreferences("public_display", Context.MODE_PRIVATE)
            .edit().putString("font_scale", "unknown").commit()

        assertEquals(AppFontScale.STANDARD, AppFontScalePreference(context).selected())
    }

    @Test
    fun smallerAndLargerChoicesStayInOrder() {
        val factors = AppFontScale.entries.map { it.factor }

        assertEquals(factors.sorted(), factors)
        assertTrue(AppFontScale.SMALL.factor < 1f)
        assertTrue(AppFontScale.STANDARD.factor == 1f)
        assertTrue(AppFontScale.EXTRA_LARGE.factor > AppFontScale.LARGE.factor)
    }
}
