package app.sleepdiary.offline.data.export.opendata

import app.sleepdiary.offline.data.entity.SleepDiaryEntry
import app.sleepdiary.offline.data.entity.WeeklySummarySnapshot
import app.sleepdiary.offline.data.entity.WorkspaceRecord
import app.sleepdiary.offline.data.repository.EducationUserDataSnapshot
import app.sleepdiary.offline.domain.export.opendata.OpenDataManifest
import app.sleepdiary.offline.domain.export.opendata.OpenDataPackage
import app.sleepdiary.offline.domain.export.opendata.OpenDiaryEntry
import app.sleepdiary.offline.domain.export.opendata.OpenLearningChoice
import app.sleepdiary.offline.domain.export.opendata.OpenLearningData
import app.sleepdiary.offline.domain.export.opendata.OpenLearningProgress
import app.sleepdiary.offline.domain.export.opendata.OpenLearningRecord
import app.sleepdiary.offline.domain.export.opendata.OpenLearningReview
import app.sleepdiary.offline.domain.export.opendata.OpenSleepQuality
import app.sleepdiary.offline.domain.export.opendata.OpenWeeklySummary
import app.sleepdiary.offline.domain.model.Versions
import org.json.JSONArray
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/**
 * Projects internal Room entities into the portable Open Data model.
 * Full backup/restore remains a separate contract.
 */
class OpenDataExportBuilder(
    private val clock: Clock = Clock.systemUTC(),
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val locale: String = "zh-CN",
    private val appVersion: String = Versions.APP
) {
    fun build(
        entries: List<SleepDiaryEntry>,
        weeklySummaries: List<WeeklySummarySnapshot>,
        education: EducationUserDataSnapshot? = null,
        workspaceRecords: List<WorkspaceRecord> = emptyList()
    ): OpenDataPackage {
        val diary = entries.map(::diaryEntry)
        val weekly = weeklySummaries.map(::weeklySummary)
        val learning = education?.let { learningData(it, workspaceRecords) }
        return OpenDataPackage(
            manifest = OpenDataManifest(
                exportedAt = Instant.now(clock).toString(),
                appVersion = appVersion,
                locale = locale,
                timezone = zoneId.id,
                diaryEntryCount = diary.size,
                weeklySummaryCount = weekly.size,
                learningProgressCount = learning?.progress?.size ?: 0,
                learningRecordCount = learning?.records?.size ?: 0
            ),
            diaryEntries = diary,
            weeklySummaries = weekly,
            learning = learning
        )
    }

    private fun diaryEntry(value: SleepDiaryEntry) = OpenDiaryEntry(
        sleepDate = value.sleepDate,
        timezone = value.timeZoneIdAtEntry,
        bedEnteredAtLocal = value.bedEnteredAtLocal,
        trySleepAtLocal = value.trySleepAtLocal,
        sleepOnsetLatencyMin = value.sleepOnsetLatencyMin,
        awakeningCount = value.awakeningCount,
        wakeAfterSleepOnsetMin = value.wakeAfterSleepOnsetMin,
        finalAwakeningAtLocal = value.finalAwakeningAtLocal,
        outOfBedAtLocal = value.outOfBedAtLocal,
        sleepQuality = OpenSleepQuality(value.sleepQuality, qualityLabel(value.sleepQuality)),
        comment = value.comment?.takeIf { it.isNotBlank() },
        consistencyWarning = value.consistencyWarning,
        createdAt = value.createdAtUtc,
        updatedAt = value.updatedAtUtc
    )

    private fun weeklySummary(value: WeeklySummarySnapshot) = OpenWeeklySummary(
        periodIndex = value.periodIndex,
        periodStartDate = value.periodStartDate,
        periodEndDate = value.periodEndDate,
        validEntryCount = value.validEntryCount,
        avgSleepOnsetLatencyMin = value.avgSolMin,
        avgAwakeningCount = value.avgAwakeningCount,
        avgWakeAfterSleepOnsetMin = value.avgWasoMin,
        avgTerminalWakefulnessMin = value.avgTerminalWakefulnessMin,
        avgTimeInBedMin = value.avgTibMin,
        avgSleepQuality = value.avgSleepQuality,
        sourceEntryIds = parseStringArray(value.sourceEntryIdsJson),
        ruleVersion = value.weeklySummaryRuleVersion,
        generatedAt = value.generatedAtUtc,
        revision = value.revision,
        isCurrent = value.isCurrent,
        supersedesSummaryId = value.supersedesSummaryId
    )

    private fun learningData(
        snapshot: EducationUserDataSnapshot,
        workspaceRecords: List<WorkspaceRecord>
    ): OpenLearningData {
        val workspaceById = workspaceRecords.associateBy { it.id }
        val records = snapshot.records.map { link ->
            val text = checkNotNull(workspaceById[link.workspaceRecordId]) {
                "Missing workspace record ${link.workspaceRecordId} for learning export"
            }
            OpenLearningRecord(
                recordId = text.id,
                contentId = link.contentId,
                contentVersion = link.contentVersionId,
                promptId = link.promptId,
                recordKind = link.recordKind,
                title = text.title,
                text = text.body,
                createdAt = text.createdAtUtc,
                updatedAt = text.updatedAtUtc,
                revision = text.revision
            )
        }
        val versions = buildSet {
            snapshot.progress.forEach { add(it.contentVersionId) }
            snapshot.committedChoices.forEach { add(it.contentVersionId) }
            snapshot.reviewStates.forEach { add(it.contentVersionId) }
            snapshot.records.forEach { add(it.contentVersionId) }
        }.sorted()
        return OpenLearningData(
            contentVersions = versions,
            progress = snapshot.progress.map {
                OpenLearningProgress(
                    contentId = it.contentId,
                    contentVersion = it.contentVersionId,
                    state = it.state,
                    updatedAt = it.updatedAtUtc,
                    completedAt = it.completedAtUtc
                )
            },
            choices = snapshot.committedChoices.map {
                OpenLearningChoice(
                    contentId = it.promptContentId,
                    contentVersion = it.contentVersionId,
                    optionId = it.optionId,
                    committedAt = it.committedAtUtc,
                    updatedAt = it.updatedAtUtc
                )
            },
            records = records,
            reviewStates = snapshot.reviewStates.map {
                OpenLearningReview(
                    contentId = it.contentId,
                    contentVersion = it.contentVersionId,
                    reviewState = it.reviewState,
                    updatedAt = it.updatedAtUtc,
                    reviewedAt = it.reviewedAtUtc
                )
            }
        )
    }

    private fun parseStringArray(json: String): List<String> = runCatching {
        val array = JSONArray(json)
        ArrayList<String>(array.length()).apply {
            for (i in 0 until array.length()) add(array.getString(i))
        }
    }.getOrDefault(emptyList())

    private fun qualityLabel(code: Int): String = when (code) {
        1 -> "很差"
        2 -> "较差"
        3 -> "一般"
        4 -> "较好"
        5 -> "很好"
        else -> "未知"
    }
}
