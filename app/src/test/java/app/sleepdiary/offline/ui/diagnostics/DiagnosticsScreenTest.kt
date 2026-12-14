package app.sleepdiary.offline.ui.diagnostics

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.sleepdiary.offline.data.db.SleepDiaryDatabase
import app.sleepdiary.offline.data.diagnostics.DiagnosticsRepository
import app.sleepdiary.offline.diary
import app.sleepdiary.offline.ui.theme.SleepDiaryTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class DiagnosticsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var db: SleepDiaryDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(context, SleepDiaryDatabase::class.java).build()
        runBlocking { db.diaryDao().insert(diary("2026-11-10")) }
    }

    @After fun close() = db.close()

    @Test fun showsCountsAndExportsExplicitDescription() {
        var exported: String? = null
        compose.setContent {
            SleepDiaryTheme {
                DiagnosticsScreen(DiagnosticsRepository(db), {}, { exported = it })
            }
        }
        compose.waitUntil(5000) {
            compose.onAllNodesWithTag("diagnostics_counts").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("睡眠日记").assertExists()
        compose.onNodeWithTag("diagnostics_description").performTextInput("测试问题")
        compose.onNodeWithTag("diagnostics_export").performScrollTo().performClick()
        assertEquals("测试问题", exported)
    }

    @Test fun longVersionValuesDoNotCollapseTheirLabels() {
        compose.setContent {
            SleepDiaryTheme {
                DiagnosticsScreen(DiagnosticsRepository(db), {}, {})
            }
        }
        compose.waitUntil(5000) {
            compose.onAllNodesWithTag("diagnostics_versions").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("内容版本").assertWidthIsAtLeast(40.dp)
        compose.onNodeWithText("PUBLIC_EDUCATION_CONTENT_1.0-CANDIDATE").assertExists()
    }
}
