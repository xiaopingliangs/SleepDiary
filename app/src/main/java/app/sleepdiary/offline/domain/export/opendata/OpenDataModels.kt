package app.sleepdiary.offline.domain.export.opendata

/**
 * Portable, self-describing export model.
 * This is a projection, not the internal Room schema and not the full backup format.
 */
data class OpenDataPackage(
    val manifest: OpenDataManifest,
    val diaryEntries: List<OpenDiaryEntry>,
    val weeklySummaries: List<OpenWeeklySummary>,
    val learning: OpenLearningData? = null
)

data class OpenDataManifest(
    val format: String = "SLEEPDIARY_OPEN_DATA",
    val schemaVersion: String = "1.0",
    val exportedAt: String,
    val appVersion: String,
    val locale: String,
    val timezone: String,
    val privacyScope: String = "CORE",
    val diaryEntryCount: Int,
    val weeklySummaryCount: Int,
    val learningProgressCount: Int,
    val learningRecordCount: Int
)

data class OpenSleepQuality(
    val code: Int,
    val label: String
)

data class OpenDiaryEntry(
    val sleepDate: String,
    val timezone: String,
    val bedEnteredAtLocal: String,
    val trySleepAtLocal: String,
    val sleepOnsetLatencyMin: Int,
    val awakeningCount: Int,
    val wakeAfterSleepOnsetMin: Int,
    val finalAwakeningAtLocal: String,
    val outOfBedAtLocal: String,
    val sleepQuality: OpenSleepQuality,
    val comment: String?,
    val source: String = "USER_ESTIMATE",
    val consistencyWarning: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class OpenWeeklySummary(
    val periodIndex: Int,
    val periodStartDate: String,
    val periodEndDate: String,
    val validEntryCount: Int,
    val avgSleepOnsetLatencyMin: Double?,
    val avgAwakeningCount: Double?,
    val avgWakeAfterSleepOnsetMin: Double?,
    val avgTerminalWakefulnessMin: Double?,
    val avgTimeInBedMin: Double?,
    val avgSleepQuality: Double?,
    val sourceEntryIds: List<String>,
    val ruleVersion: String,
    val derived: Boolean = true,
    val generatedAt: String,
    val revision: Int,
    val isCurrent: Boolean,
    val supersedesSummaryId: String?
)

data class OpenLearningData(
    val contentVersions: List<String>,
    val progress: List<OpenLearningProgress>,
    val choices: List<OpenLearningChoice>,
    val records: List<OpenLearningRecord>,
    val reviewStates: List<OpenLearningReview>
)

data class OpenLearningProgress(
    val contentId: String,
    val contentVersion: String,
    val state: String,
    val updatedAt: String,
    val completedAt: String?
)

data class OpenLearningChoice(
    val contentId: String,
    val contentVersion: String,
    val optionId: String,
    val committedAt: String,
    val updatedAt: String
)

data class OpenLearningRecord(
    val recordId: String,
    val contentId: String,
    val contentVersion: String,
    val promptId: String?,
    val recordKind: String,
    val title: String,
    val text: String,
    val createdAt: String,
    val updatedAt: String,
    val revision: Int
)

data class OpenLearningReview(
    val contentId: String,
    val contentVersion: String,
    val reviewState: String,
    val updatedAt: String,
    val reviewedAt: String?
)
