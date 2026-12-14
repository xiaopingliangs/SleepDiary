package app.sleepdiary.offline.core.contracts

import app.sleepdiary.offline.domain.education.scenario.ConceptCatalog
import app.sleepdiary.offline.domain.education.scenario.ScenarioCatalog
import app.sleepdiary.offline.domain.education.scenario.ScenarioLesson
import kotlinx.coroutines.flow.Flow

/** UI-facing diary snapshot; never a Room entity. */
data class DiaryEntrySnapshot(
    val id: String,
    val sleepDate: String,
    val bedEnteredAtLocal: String,
    val trySleepAtLocal: String,
    val sleepOnsetLatencyMin: Int,
    val awakeningCount: Int,
    val wakeAfterSleepOnsetMin: Int,
    val finalAwakeningAtLocal: String,
    val outOfBedAtLocal: String,
    val sleepQuality: Int,
    val comment: String?,
    val timeZoneIdAtEntry: String,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val consistencyWarning: Boolean
)

data class DiaryDraft(
    val sleepDate: String,
    val bedEnteredAtLocal: String,
    val trySleepAtLocal: String,
    val sleepOnsetLatencyMin: Int,
    val awakeningCount: Int,
    val wakeAfterSleepOnsetMin: Int,
    val finalAwakeningAtLocal: String,
    val outOfBedAtLocal: String,
    val sleepQuality: Int,
    val comment: String?,
    val timeZoneIdAtEntry: String,
    val consistencyWarning: Boolean
)

sealed interface SaveResult {
    data class Saved(val id: String) : SaveResult
    data class Rejected(val reason: String) : SaveResult
}

interface DiaryPort {
    fun observeRecent(limit: Int): Flow<List<DiaryEntrySnapshot>>
    suspend fun today(): DiaryEntrySnapshot?
    suspend fun save(draft: DiaryDraft): SaveResult
}

interface EducationPort {
    fun catalog(): ScenarioCatalog
    fun concepts(): ConceptCatalog
    fun lesson(scenarioId: String): ScenarioLesson?
    suspend fun saveChoice(scenarioId: String, optionId: String): SaveResult
}

data class BoundaryAnswer(
    val questionId: String,
    val answerCode: String,
    val detailJson: String? = null
)

data class BoundarySummary(
    val status: String,
    val reviewSuggested: Boolean,
    val treatmentDelaySuggested: Boolean,
    val answeredCount: Int,
    val totalCount: Int
)

interface BoundaryPort {
    fun observeSummary(): Flow<BoundarySummary>
    suspend fun submit(answer: BoundaryAnswer): BoundarySummary
}

data class TreatmentAvailability(
    val enabled: Boolean,
    val reason: String
)

interface TreatmentPort {
    fun availability(): TreatmentAvailability
}

/** Public edition: no treatment engine is wired in. */
class DisabledTreatmentPort : TreatmentPort {
    override fun availability(): TreatmentAvailability = TreatmentAvailability(
        enabled = false,
        reason = "CBT-I Protocol = NONE; treatment engine is not enabled."
    )
}

data class ExportDocument(
    val kind: String,
    val mimeType: String,
    val bytes: ByteArray
)

interface ExportPort {
    suspend fun openDataJson(): ExportDocument
    suspend fun diaryCsv(): ExportDocument
    suspend fun fullBackup(): ExportDocument
}
