package app.sleepdiary.offline.data.diagnostics

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiagnosticLogTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var directory: File

    @Before fun setup() {
        directory = File(context.cacheDir, "diagnostic-log-test").also { it.deleteRecursively() }
    }

    @After fun tearDown() {
        directory.deleteRecursively()
    }

    @Test fun recordsAndReturnsRecentEvents() = runBlocking {
        val log = DiagnosticLog(directory)
        log.record("DIARY", "DIARY_WRITE_FAILED", "ERROR", context = mapOf("errorClass" to "SQLiteException"))
        log.record("BACKUP", "BACKUP_EXPORT_FAILED", "ERROR")

        val events = log.recent()

        assertEquals(listOf("DIARY_WRITE_FAILED", "BACKUP_EXPORT_FAILED"), events.map { it.code })
        assertEquals("SQLiteException", events.first().context["errorClass"])
    }

    @Test fun boundedLogKeepsLatestEvents() = runBlocking {
        val log = DiagnosticLog(directory, maxEvents = 2)
        log.record("A", "ONE", "INFO")
        log.record("A", "TWO", "INFO")
        log.record("A", "THREE", "INFO")

        assertEquals(listOf("TWO", "THREE"), log.recent(10).map { it.code })
    }

    @Test fun malformedLinesAreIgnoredAndContextKeysAreRestricted() = runBlocking {
        directory.mkdirs()
        File(directory, "diagnostics.jsonl").writeText("not-json\n", Charsets.UTF_8)
        val log = DiagnosticLog(directory)
        log.record(
            "DIARY",
            "DIARY_READBACK_MISMATCH",
            "ERROR",
            context = mapOf("errorClass" to "ReadBackFailure", "bad key!" to "ignored", "comment" to "ignored")
        )

        val event = log.recent().single()
        assertEquals("DIARY_READBACK_MISMATCH", event.code)
        assertTrue(event.context.containsKey("errorClass"))
        assertFalse(event.context.containsKey("bad key!"))
        assertFalse(event.context.containsKey("comment"))
    }
}
