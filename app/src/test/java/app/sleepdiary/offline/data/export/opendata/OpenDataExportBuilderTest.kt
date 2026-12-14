package app.sleepdiary.offline.data.export.opendata

import app.sleepdiary.offline.data.entity.EducationCommittedChoice
import app.sleepdiary.offline.data.entity.EducationProgress
import app.sleepdiary.offline.data.entity.EducationRecord
import app.sleepdiary.offline.data.entity.EducationReviewState
import app.sleepdiary.offline.data.entity.SleepDiaryEntry
import app.sleepdiary.offline.data.entity.WeeklySummarySnapshot
import app.sleepdiary.offline.data.entity.WorkspaceRecord
import app.sleepdiary.offline.data.repository.EducationUserDataSnapshot
import app.sleepdiary.offline.domain.export.opendata.OpenDataCsv
import app.sleepdiary.offline.domain.export.opendata.OpenDataJson
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OpenDataExportBuilderTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"), ZoneOffset.UTC)
    private val builder = OpenDataExportBuilder(clock, ZoneId.of("Asia/Shanghai"), "zh-CN", "0.4.0-test")

    private val entry = SleepDiaryEntry(
        id = "e1",
        sleepDate = "2026-11-18",
        bedEnteredAtLocal = "2026-11-18T23:00:00",
        trySleepAtLocal = "2026-11-18T23:20:00",
        sleepOnsetLatencyMin = 30,
        awakeningCount = 2,
        wakeAfterSleepOnsetMin = 45,
        finalAwakeningAtLocal = "2026-11-19T06:10:00",
        outOfBedAtLocal = "2026-11-19T07:00:00",
        sleepQuality = 3,
        comment = "看手机, 很久",
        timeZoneIdAtEntry = "Asia/Shanghai",
        createdAtUtc = "2026-11-19T07:05:00Z",
        updatedAtUtc = "2026-11-19T07:05:00Z",
        consistencyWarning = false
    )

    private val weekly = WeeklySummarySnapshot(
        id = "w1",
        periodIndex = 1,
        periodStartDate = "2026-11-12",
        periodEndDate = "2026-11-18",
        validEntryCount = 1,
        avgSolMin = 30.0,
        avgAwakeningCount = 2.0,
        avgWasoMin = 45.0,
        avgTerminalWakefulnessMin = 50.0,
        avgTibMin = 480.0,
        avgSleepQuality = 3.0,
        sourceEntryIdsJson = "[\"e1\"]",
        generatedAtUtc = "2026-11-19T00:00:00Z",
        revision = 1,
        isCurrent = true,
        supersedesSummaryId = null
    )

    private val workspace = WorkspaceRecord(
        id = "n1",
        kind = "REFLECTION",
        title = "我的想法",
        body = "今天发现，越逼自己睡越清醒。",
        createdAtUtc = "2026-11-19T09:00:00Z",
        updatedAtUtc = "2026-11-19T09:00:00Z",
        revision = 1
    )

    private val education = EducationUserDataSnapshot(
        contentVersions = emptyList(),
        progress = listOf(
            EducationProgress(
                contentVersionId = "EDUCATION_CONTENT_2.0-DRAFT",
                contentId = "S1-01",
                state = "COMPLETED",
                updatedAtUtc = "2026-11-19T09:30:00Z",
                completedAtUtc = "2026-11-19T09:30:00Z"
            )
        ),
        committedChoices = listOf(
            EducationCommittedChoice(
                contentVersionId = "EDUCATION_CONTENT_2.0-DRAFT",
                promptContentId = "S1-01",
                choiceContentId = "S1-01",
                optionId = "B",
                committedAtUtc = "2026-11-19T09:20:00Z",
                updatedAtUtc = "2026-11-19T09:20:00Z"
            )
        ),
        reviewStates = listOf(
            EducationReviewState(
                contentVersionId = "EDUCATION_CONTENT_2.0-DRAFT",
                contentId = "S1-01",
                reviewState = "SAVED_FOR_REVIEW",
                createdAtUtc = "2026-11-19T09:25:00Z",
                updatedAtUtc = "2026-11-19T09:25:00Z"
            )
        ),
        records = listOf(
            EducationRecord(
                workspaceRecordId = "n1",
                contentVersionId = "EDUCATION_CONTENT_2.0-DRAFT",
                contentId = "S1-01",
                promptId = null,
                recordKind = "REFLECTION",
                createdAtUtc = "2026-11-19T09:20:00Z"
            )
        ),
        positions = emptyList()
    )

    @Test
    fun projectionCarriesPortableFieldsAndLabels() {
        val value = builder.build(listOf(entry), listOf(weekly), education, listOf(workspace))
        assertEquals("SLEEPDIARY_OPEN_DATA", value.manifest.format)
        assertEquals("1.0", value.manifest.schemaVersion)
        assertEquals("CORE", value.manifest.privacyScope)
        assertEquals(1, value.manifest.diaryEntryCount)
        assertEquals(1, value.manifest.weeklySummaryCount)
        assertEquals(1, value.manifest.learningProgressCount)
        assertEquals(1, value.manifest.learningRecordCount)
        assertEquals("一般", value.diaryEntries.single().sleepQuality.label)
        assertEquals(listOf("e1"), value.weeklySummaries.single().sourceEntryIds)
        assertEquals("今天发现，越逼自己睡越清醒。", value.learning?.records?.single()?.text)
    }

    @Test
    fun jsonIsReadableAndContainsNoSafetySection() {
        val value = builder.build(listOf(entry), listOf(weekly), education, listOf(workspace))
        val json = OpenDataJson.encode(value)
        val root = JSONObject(json)
        assertEquals("SLEEPDIARY_OPEN_DATA", root.getJSONObject("manifest").getString("format"))
        assertEquals("一般", root.getJSONArray("diaryEntries").getJSONObject(0)
            .getJSONObject("sleepQuality").getString("label"))
        assertEquals("B", root.getJSONObject("learning").getJSONArray("choices")
            .getJSONObject(0).getString("optionId"))
        assertFalse(json.contains("\"safety\""))
    }

    @Test
    fun csvEscapesCommasAndKeepsUtf8Bom() {
        val value = builder.build(listOf(entry), listOf(weekly), education, listOf(workspace))
        val csv = OpenDataCsv.diary(value.diaryEntries)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("sleepDate,timezone,bedEnteredAtLocal"))
        assertTrue(csv.contains("\"看手机, 很久\""))
        val learning = OpenDataCsv.learningRecords(value.learning)
        assertTrue(learning.contains("越逼自己睡越清醒"))
    }

    @Test
    fun oneYearOfEntriesStaysSmall() {
        val entries = (1..365).map { day ->
            entry.copy(
                id = "e$day",
                sleepDate = "2026-01-01",
                comment = null
            )
        }
        val value = builder.build(entries, emptyList())
        val json = OpenDataJson.encode(value)
        assertTrue("one year should stay under 1 MB", json.toByteArray(Charsets.UTF_8).size < 1_000_000)
    }
}
