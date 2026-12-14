package app.sleepdiary.offline.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.SavedStateHandle
import app.sleepdiary.offline.clockOn
import app.sleepdiary.offline.data.dao.AssessmentWithAnswers
import app.sleepdiary.offline.data.entity.AppState
import app.sleepdiary.offline.data.entity.SleepDiaryEntry
import app.sleepdiary.offline.data.entity.WeeklySummarySnapshot
import app.sleepdiary.offline.data.repository.DiaryUiStore
import app.sleepdiary.offline.data.repository.SaveResult
import app.sleepdiary.offline.diary
import app.sleepdiary.offline.domain.education.ContextualEducationMatcher
import app.sleepdiary.offline.ui.diary.DiaryField
import app.sleepdiary.offline.ui.diary.DiaryForm
import app.sleepdiary.offline.ui.diary.DiaryScreen
import app.sleepdiary.offline.ui.diary.DiaryUiState
import app.sleepdiary.offline.ui.diary.DiaryViewModel
import app.sleepdiary.offline.ui.diary.HomePage
import app.sleepdiary.offline.ui.education.PublicEducationExperience
import app.sleepdiary.offline.ui.publicnav.DiaryDetailScreen
import app.sleepdiary.offline.ui.publicnav.PublicMeHome
import app.sleepdiary.offline.ui.publicnav.PublicSleepScreen
import app.sleepdiary.offline.ui.publicnav.PublicTodayScreen
import app.sleepdiary.offline.ui.theme.OrangeBackground
import app.sleepdiary.offline.ui.theme.SleepDiaryTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/**
 * Robolectric renders for the visual audit. These are not device screenshots.
 * Output: work/orange-ui-renders/current (PNG files)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OrangeUiScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val todayEntry = diary("2026-09-09")

    private class Store(private val rows: List<SleepDiaryEntry>) : DiaryUiStore {
        override suspend fun entries() = rows
        override suspend fun state() = AppState(hasCompletedOnboarding = true)
        override suspend fun currentSafety(): AssessmentWithAnswers? = null
        override suspend fun save(entry: SleepDiaryEntry, confirmed: Boolean): SaveResult = SaveResult.Success(entry, null)
        override suspend fun acknowledgeExplanation() {}
    }

    private fun weeklySummary() = WeeklySummarySnapshot(
        id = "week-12",
        periodIndex = 12,
        periodStartDate = "2026-08-31",
        periodEndDate = "2026-09-06",
        validEntryCount = 6,
        avgSolMin = 22.5,
        avgAwakeningCount = 1.8,
        avgWasoMin = 28.0,
        avgTerminalWakefulnessMin = 25.0,
        avgTibMin = 480.0,
        avgSleepQuality = 3.2,
        sourceEntryIdsJson = "[]",
        generatedAtUtc = "2026-09-07T00:00:00Z",
        revision = 1,
        isCurrent = true,
        supersedesSummaryId = null
    )

    private fun content(dark: Boolean, block: @Composable () -> Unit) {
        compose.setContent {
            SleepDiaryTheme(darkTheme = dark) {
                OrangeBackground(Modifier.fillMaxSize()) { block() }
            }
        }
        compose.waitForIdle()
    }

    private fun captureView(name: String, view: android.view.View) {
        compose.waitForIdle()
        lateinit var image: android.graphics.Bitmap
        compose.runOnIdle {
            image = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(image))
        }
        check(image.width > 0 && image.height > 0)
        val directory = File("../work/orange-ui-renders/current").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use {
            image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun capture(name: String) = captureView(name, compose.activity.window.decorView)

    private fun captureDialog(name: String) {
        compose.waitForIdle()
        val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        captureView(name, dialog.window!!.decorView)
    }

    private fun todayScreen(dark: Boolean, name: String) {
        val state = DiaryUiState(
            form = DiaryForm.from(todayEntry),
            page = HomePage.TODAY,
            entries = listOf(todayEntry),
            today = todayEntry,
            referenceDate = LocalDate.parse("2026-09-09")
        )
        val suggestion = ContextualEducationMatcher.match(LocalDate.parse("2026-09-09"), listOf(todayEntry), true)
        content(dark) {
            PublicTodayScreen(state, onCreate = {}, suggestion = suggestion, onContextWhy = {}, onLearnSuggestion = {}, onShare = {}, shareEnabled = true, onView = {})
        }
        capture(name)
    }

    private fun historyScreen(dark: Boolean, name: String) {
        val entries = listOf(todayEntry, diary("2026-09-08"), diary("2026-09-07"))
        content(dark) {
            PublicSleepScreen(
                entries = entries,
                referenceDate = "2026-09-09",
                summaries = listOf(weeklySummary()),
                onHistory = {},
                onShare = {},
                shareEnabled = true
            )
        }
        capture(name)
    }

    private fun learnScreen(dark: Boolean, name: String) {
        content(dark) { PublicEducationExperience(repository = null, workspace = null) }
        capture(name)
    }

    private fun meScreen(dark: Boolean, name: String) {
        content(dark) {
            PublicMeHome(
                onWorkspace = {},
                onBackupExport = {},
                onBackupImport = {},
                onCsvExport = {},
                onEducationJson = {},
                onEducationText = {},
                onClinicianSummary = {},
                onPrivacy = {},
                onMethods = {},
                onTerms = {},
                onVersions = {},
                onUsageGuide = {},
                recordBasedMatchingEnabled = true,
                onRecordBasedMatchingChanged = {}
            )
        }
        capture(name)
    }

    private fun diaryScreen(dark: Boolean, name: String) {
        content(dark) {
            DiaryScreen(
                state = DiaryUiState(DiaryForm.from(todayEntry), page = HomePage.FORM),
                onTime = { _, _ -> },
                onNumber = { _, _ -> },
                onComment = {},
                onSave = {},
                onDismissWarning = {},
                onSettings = {}
            )
        }
        capture(name)
    }

    private fun durationChoicesScreen(dark: Boolean, name: String, field: DiaryField = DiaryField.SOL) {
        content(dark) {
            DiaryScreen(
                state = DiaryUiState(DiaryForm.from(todayEntry), page = HomePage.FORM),
                onTime = { _, _ -> },
                onNumber = { _, _ -> },
                onComment = {},
                onSave = {},
                onDismissWarning = {},
                onSettings = {}
            )
        }
        compose.onNodeWithTag("diary_fields").performScrollToIndex(field.ordinal)
        compose.onNodeWithTag("input_${field.name}").performClick()
        captureDialog(name)
    }

    private fun detailScreen(dark: Boolean, name: String) {
        content(dark) { DiaryDetailScreen(todayEntry, onBack = {}, onCorrect = {}) }
        capture(name)
    }

    private fun emptyDiaryScreen(dark: Boolean, name: String) {
        content(dark) {
            DiaryScreen(
                state = DiaryUiState(
                    DiaryForm(referenceDate = LocalDate.parse("2026-09-09"), zoneId = "Asia/Shanghai"),
                    page = HomePage.FORM
                ),
                onTime = { _, _ -> },
                onNumber = { _, _ -> },
                onComment = {},
                onSave = {},
                onDismissWarning = {},
                onSettings = {}
            )
        }
        capture(name)
    }

    private fun shellScreen(dark: Boolean, name: String) {
        lateinit var model: DiaryViewModel
        compose.runOnUiThread {
            model = DiaryViewModel(Store(listOf(todayEntry)), SavedStateHandle(), clockOn("2026-09-09"))
        }
        content(dark) { SleepDiaryApp(model, {}) }
        compose.waitUntil(5_000) { model.state.value.page != HomePage.LOADING }
        capture(name)
    }

    @Test fun shellLight() = shellScreen(dark = false, name = "shell-light")
    @Test fun shellDark() = shellScreen(dark = true, name = "shell-dark")
    @Test fun todayLight() = todayScreen(dark = false, name = "today-light")
    @Test fun todayDark() = todayScreen(dark = true, name = "today-dark")
    @Test fun historyLight() = historyScreen(dark = false, name = "history-light")
    @Test fun historyDark() = historyScreen(dark = true, name = "history-dark")
    @Test fun learnLight() = learnScreen(dark = false, name = "learn-light")
    @Test fun learnDark() = learnScreen(dark = true, name = "learn-dark")
    @Test fun meLight() = meScreen(dark = false, name = "me-light")
    @Test fun meDark() = meScreen(dark = true, name = "me-dark")
    @Test fun diaryLight() = diaryScreen(dark = false, name = "diary-light")
    @Test fun diaryDark() = diaryScreen(dark = true, name = "diary-dark")
    @Test fun diaryEmptyLight() = emptyDiaryScreen(dark = false, name = "diary-empty-light")
    @Test fun diaryEmptyDark() = emptyDiaryScreen(dark = true, name = "diary-empty-dark")
    @Test fun durationChoicesLight() = durationChoicesScreen(dark = false, name = "duration-choices-light")
    @Test fun durationChoicesDark() = durationChoicesScreen(dark = true, name = "duration-choices-dark")
    @Test fun relativeDurationChoicesLight() = durationChoicesScreen(dark = false, name = "relative-choices-light", field = DiaryField.TRY)
    @Test fun relativeDurationChoicesDark() = durationChoicesScreen(dark = true, name = "relative-choices-dark", field = DiaryField.TRY)
    @Test fun detailLight() = detailScreen(dark = false, name = "detail-light")
    @Test fun detailDark() = detailScreen(dark = true, name = "detail-dark")
}
