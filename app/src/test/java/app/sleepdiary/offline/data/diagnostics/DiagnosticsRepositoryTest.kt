package app.sleepdiary.offline.data.diagnostics

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.sleepdiary.offline.data.db.SleepDiaryDatabase
import app.sleepdiary.offline.data.entity.EducationBeliefRating
import app.sleepdiary.offline.diary
import app.sleepdiary.offline.domain.education.EducationContentRegistry
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiagnosticsRepositoryTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var db: SleepDiaryDatabase
    private lateinit var repository: DiagnosticsRepository
    private lateinit var log: DiagnosticLog
    private lateinit var logDirectory: java.io.File

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(context, SleepDiaryDatabase::class.java).build()
        val clock = Clock.fixed(Instant.parse("2026-11-10T00:00:00Z"), ZoneOffset.UTC)
        logDirectory = java.io.File(context.cacheDir, "diagnostics-test").also { it.deleteRecursively() }
        log = DiagnosticLog(logDirectory, clock)
        repository = DiagnosticsRepository(db, clock, log)
    }

    @After fun close() {
        db.close()
        logDirectory.deleteRecursively()
    }

    @Test fun snapshotContainsCountsAndVersionsOnly() = runBlocking {
        db.diaryDao().insert(diary("2026-11-10"))
        db.educationDao().putBeliefRating(
            EducationBeliefRating(
                contentVersionId = EducationContentRegistry.PUBLIC_CANDIDATE_CONTENT_VERSION,
                beliefId = "BELIEF-SLEEP-EFFORT-1",
                experienceId = "sleep_effort",
                beforeValue = 4,
                beforeAtUtc = "2026-11-10T00:00:00Z"
            )
        )

        val snapshot = repository.snapshot()

        assertEquals(1, snapshot.diaryCount)
        assertEquals(1, snapshot.beliefRatingCount)
        assertEquals(9, snapshot.roomVersion)
        assertEquals("BACKUP_3.2", snapshot.backupFormatVersion)
        assertEquals("EDUCATION_DATA_1.1", snapshot.educationDataSchemaVersion)
        assertEquals("EDUCATION_EXPORT_1.1", snapshot.educationExportVersion)
        assertEquals(EducationContentRegistry.PUBLIC_CANDIDATE_CONTENT_VERSION, snapshot.contentVersionId)
    }

    @Test fun reportContainsOnlyVersionsCountsAndExplicitDescription() = runBlocking {
        db.diaryDao().insert(diary("2026-11-10").copy(comment = "private comment"))
        log.record(
            module = "DIARY",
            code = "DIARY_WRITE_FAILED",
            severity = "ERROR",
            traceId = "trace-1",
            context = mapOf("errorClass" to "SQLiteException")
        )
        val text = repository.report("测试问题描述")
        val json = JSONObject(text)

        assertEquals("DIAGNOSTIC_REPORT_1.0", json.getString("reportFormatVersion"))
        assertEquals("测试问题描述", json.getString("userDescription"))
        assertEquals(1, json.getJSONObject("dataCounts").getInt("diaryEntries"))
        assertEquals(1, json.getJSONArray("recentDiagnosticEvents").length())
        assertEquals("DIARY_WRITE_FAILED", json.getJSONArray("recentDiagnosticEvents").getJSONObject(0).getString("code"))
        assertFalse(text.contains("private comment"))
        assertFalse(text.contains("comment"))
        assertFalse(text.contains("\"answers\""))
        assertFalse(text.contains("\"body\""))
        assertTrue(text.contains("contentHashSha256"))
    }

    @Test fun blankDescriptionIsOmitted() = runBlocking {
        val json = JSONObject(repository.report("   "))
        assertFalse(json.has("userDescription"))
    }
}
