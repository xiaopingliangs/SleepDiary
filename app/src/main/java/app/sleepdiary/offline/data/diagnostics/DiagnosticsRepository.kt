package app.sleepdiary.offline.data.diagnostics

import app.sleepdiary.offline.data.db.SleepDiaryDatabase
import app.sleepdiary.offline.domain.education.EducationContentRegistry
import app.sleepdiary.offline.domain.model.Versions
import org.json.JSONArray
import org.json.JSONObject
import java.time.Clock
import java.time.Instant

/**
 * Read-only, local diagnostic snapshot and user-triggered problem report.
 *
 * The report contains versions and row counts only. It never reads or writes
 * diary comments, workspace/note bodies, Safety answers, treatment plans or
 * Education content bodies.
 */
class DiagnosticsRepository(
    private val db: SleepDiaryDatabase,
    private val clock: Clock = Clock.systemUTC(),
    private val diagnosticLog: DiagnosticLog? = null
) {
    suspend fun snapshot(): DiagnosticSnapshot {
        val safety = db.safetyDao().all()
        val state = db.stateAndSummaryDao()
        val education = db.educationDao()
        return DiagnosticSnapshot(
            appVersion = Versions.APP,
            specVersion = Versions.SPEC,
            roomVersion = Versions.ROOM_TECHNICAL_VERSION,
            backupFormatVersion = Versions.BACKUP_FORMAT,
            educationDataSchemaVersion = Versions.EDUCATION_DATA_SCHEMA,
            educationExportVersion = Versions.EDUCATION_EXPORT,
            cbtiProtocolVersion = Versions.CBTI_PROTOCOL,
            contentVersionId = EducationContentRegistry.PUBLIC_CANDIDATE_CONTENT_VERSION,
            contentHashSha256 = EducationContentRegistry.PUBLIC_MANIFEST_CONTENT_HASH_SHA256,
            diaryCount = db.diaryDao().all().size,
            safetyAssessmentCount = safety.size,
            weeklySummaryCount = state.summaries().size,
            workspaceRecordCount = db.workspaceDao().all().size,
            inputSnapshotCount = db.inputSnapshotDao().all().size,
            treatmentEpisodeCount = db.treatmentDao().episodes().size,
            treatmentAuditEventCount = db.treatmentDao().audits().size,
            educationProgressCount = education.progress().size,
            educationChoiceCount = education.choices().size,
            educationReviewCount = education.reviewStates().size,
            educationRecordCount = education.records().size,
            educationPositionCount = education.positions().size,
            beliefRatingCount = education.beliefRatings().size,
            recentEvents = diagnosticLog?.recent(20).orEmpty()
        )
    }

    suspend fun report(userDescription: String? = null): String =
        snapshot().toJson(userDescription, clock.instant())
}

data class DiagnosticSnapshot(
    val appVersion: String,
    val specVersion: String,
    val roomVersion: Int,
    val backupFormatVersion: String,
    val educationDataSchemaVersion: String,
    val educationExportVersion: String,
    val cbtiProtocolVersion: String,
    val contentVersionId: String,
    val contentHashSha256: String,
    val diaryCount: Int,
    val safetyAssessmentCount: Int,
    val weeklySummaryCount: Int,
    val workspaceRecordCount: Int,
    val inputSnapshotCount: Int,
    val treatmentEpisodeCount: Int,
    val treatmentAuditEventCount: Int,
    val educationProgressCount: Int,
    val educationChoiceCount: Int,
    val educationReviewCount: Int,
    val educationRecordCount: Int,
    val educationPositionCount: Int,
    val beliefRatingCount: Int,
    val recentEvents: List<DiagnosticEvent> = emptyList()
) {
    fun toJson(userDescription: String? = null, generatedAt: Instant = Instant.now()): String =
        JSONObject().apply {
            put("reportFormatVersion", "DIAGNOSTIC_REPORT_1.0")
            put("generatedAtUtc", generatedAt.toString())
            put("appVersion", appVersion)
            put("specVersion", specVersion)
            put("roomVersion", roomVersion)
            put("backupFormatVersion", backupFormatVersion)
            put("educationDataSchemaVersion", educationDataSchemaVersion)
            put("educationExportVersion", educationExportVersion)
            put("cbtiProtocolVersion", cbtiProtocolVersion)
            put("contentVersionId", contentVersionId)
            put("contentHashSha256", contentHashSha256)
            put("dataCounts", JSONObject().apply {
                put("diaryEntries", diaryCount)
                put("safetyAssessments", safetyAssessmentCount)
                put("weeklySummaries", weeklySummaryCount)
                put("workspaceRecords", workspaceRecordCount)
                put("inputSnapshots", inputSnapshotCount)
                put("treatmentEpisodes", treatmentEpisodeCount)
                put("treatmentAuditEvents", treatmentAuditEventCount)
                put("educationProgress", educationProgressCount)
                put("educationCommittedChoices", educationChoiceCount)
                put("educationReviewStates", educationReviewCount)
                put("educationRecords", educationRecordCount)
                put("educationPositions", educationPositionCount)
                put("educationBeliefRatings", beliefRatingCount)
            })
            put("recentDiagnosticEvents", JSONArray().apply {
                recentEvents.forEach { event ->
                    put(JSONObject().apply {
                        put("eventId", event.eventId)
                        put("traceId", event.traceId)
                        put("occurredAtUtc", event.occurredAtUtc)
                        put("module", event.module)
                        put("code", event.code)
                        put("severity", event.severity)
                        put("context", JSONObject().apply {
                            event.context.forEach { (key, value) -> put(key, value) }
                        })
                    })
                }
            })
            userDescription?.trim()?.takeIf { it.isNotEmpty() }?.let {
                put("userDescription", it)
            }
        }.toString(2)
}
