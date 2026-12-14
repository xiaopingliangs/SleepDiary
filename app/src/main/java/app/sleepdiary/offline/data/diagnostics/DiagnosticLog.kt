package app.sleepdiary.offline.data.diagnostics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.time.Clock
import java.time.Instant
import java.util.UUID

data class DiagnosticEvent(
    val eventId: String,
    val traceId: String,
    val occurredAtUtc: String,
    val module: String,
    val code: String,
    val severity: String,
    val context: Map<String, String>
)

/**
 * Local, bounded JSONL diagnostic log. It is excluded from Room and complete
 * backups, never uploaded, and must contain technical fields only.
 */
class DiagnosticLog(
    directory: File,
    private val clock: Clock = Clock.systemUTC(),
    private val maxEvents: Int = 200,
    private val maxBytes: Long = 256 * 1024
) {
    private val lock = Any()
    private val file = File(directory, "diagnostics.jsonl").also { it.parentFile?.mkdirs() }

    suspend fun record(
        module: String,
        code: String,
        severity: String,
        traceId: String = UUID.randomUUID().toString(),
        context: Map<String, String> = emptyMap()
    ): DiagnosticEvent = withContext(Dispatchers.IO) {
        val event = DiagnosticEvent(
            eventId = UUID.randomUUID().toString(),
            traceId = traceId,
            occurredAtUtc = Instant.now(clock).toString(),
            module = module,
            code = code,
            severity = severity,
            context = context.filterKeys {
                it.matches(Regex("[a-zA-Z][a-zA-Z0-9_]{0,63}")) &&
                    it.lowercase() !in FORBIDDEN_CONTEXT_KEYS
            }.mapValues { (_, value) -> value.take(200) }
        )
        synchronized(lock) {
            append(event)
            trim()
        }
        event
    }

    suspend fun recent(limit: Int = 20): List<DiagnosticEvent> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            readLines().takeLast(limit.coerceAtLeast(1)).mapNotNull(::parse)
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        synchronized(lock) { if (file.exists()) file.delete() }
    }

    private fun append(event: DiagnosticEvent) {
        file.appendText(event.toJson().toString() + "\n", Charsets.UTF_8)
    }

    private fun trim() {
        val lines = readLines()
        val keep = lines.takeLast(maxEvents)
        if (keep.size != lines.size || file.length() > maxBytes) {
            file.writeText(keep.joinToString("\n", postfix = if (keep.isEmpty()) "" else "\n"), Charsets.UTF_8)
        }
    }

    private fun readLines(): List<String> =
        if (file.exists()) file.readLines(Charsets.UTF_8).filter { it.isNotBlank() } else emptyList()

    private fun parse(line: String): DiagnosticEvent? = runCatching {
        val item = JSONObject(line)
        val context = mutableMapOf<String, String>()
        item.optJSONObject("context")?.keys()?.forEach { key ->
            context[key] = item.getJSONObject("context").optString(key)
        }
        DiagnosticEvent(
            eventId = item.getString("eventId"),
            traceId = item.getString("traceId"),
            occurredAtUtc = item.getString("occurredAtUtc"),
            module = item.getString("module"),
            code = item.getString("code"),
            severity = item.getString("severity"),
            context = context
        )
    }.getOrNull()

    private fun DiagnosticEvent.toJson(): JSONObject = JSONObject().apply {
        put("eventId", eventId)
        put("traceId", traceId)
        put("occurredAtUtc", occurredAtUtc)
        put("module", module)
        put("code", code)
        put("severity", severity)
        put("context", JSONObject().apply { context.forEach { (key, value) -> put(key, value) } })
    }

    private companion object {
        val FORBIDDEN_CONTEXT_KEYS = setOf(
            "comment", "body", "title", "note", "notes", "text", "description",
            "answer", "answers", "name", "path", "file", "content", "message"
        )
    }
}
