package app.sleepdiary.offline.data.diagnostics

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.sleepdiary.offline.clockOn
import app.sleepdiary.offline.data.db.SleepDiaryDatabase
import app.sleepdiary.offline.data.repository.RoomDiaryUiStore
import app.sleepdiary.offline.data.repository.SaveResult
import app.sleepdiary.offline.diary
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiaryDiagnosticLoggingTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var db: SleepDiaryDatabase
    private lateinit var directory: File
    private lateinit var log: DiagnosticLog

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(context, SleepDiaryDatabase::class.java).build()
        directory = File(context.cacheDir, "diary-diagnostics-test").also { it.deleteRecursively() }
        log = DiagnosticLog(directory, clockOn("2026-11-10"))
    }

    @After fun close() {
        db.close()
        directory.deleteRecursively()
    }

    @Test fun invalidDiarySaveRecordsTechnicalEventWithoutDiaryContent() = runBlocking {
        val store = RoomDiaryUiStore(db, clockOn("2026-11-10"), log)
        val result = store.save(diary("2026-11-10").copy(comment = "private text", sleepQuality = 9), false)
        assertTrue(result is SaveResult.Failure)

        val event = log.recent().single()
        assertEquals("DIARY", event.module)
        assertEquals("DIARY_INVALID_INPUT", event.code)
        assertEquals("WARN", event.severity)
        assertTrue(event.context.keys.none { it.contains("comment", ignoreCase = true) })
    }
}
