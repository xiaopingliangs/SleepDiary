package app.sleepdiary.offline.domain.export.opendata

import org.json.JSONArray
import org.json.JSONObject

/** Deterministic JSON projection of the open data model. */
object OpenDataJson {
    fun encode(value: OpenDataPackage): String {
        val root = JSONObject()
        root.put("manifest", manifestJson(value.manifest))
        root.put("diaryEntries", JSONArray(
            value.diaryEntries.sortedWith(compareBy({ it.sleepDate }, { it.createdAt })).map(::diaryJson)
        ))
        root.put("weeklySummaries", JSONArray(
            value.weeklySummaries.sortedWith(compareBy({ it.periodIndex }, { it.revision })).map(::weeklyJson)
        ))
        value.learning?.let { root.put("learning", learningJson(it)) }
        return root.toString(2)
    }

    private fun manifestJson(value: OpenDataManifest): JSONObject = JSONObject().apply {
        put("format", value.format)
        put("schemaVersion", value.schemaVersion)
        put("exportedAt", value.exportedAt)
        put("appVersion", value.appVersion)
        put("locale", value.locale)
        put("timezone", value.timezone)
        put("privacyScope", value.privacyScope)
        put("counts", JSONObject().apply {
            put("diaryEntries", value.diaryEntryCount)
            put("weeklySummaries", value.weeklySummaryCount)
            put("learningProgress", value.learningProgressCount)
            put("learningRecords", value.learningRecordCount)
        })
    }

    private fun diaryJson(value: OpenDiaryEntry): JSONObject = JSONObject().apply {
        put("sleepDate", value.sleepDate)
        put("timezone", value.timezone)
        put("bedEnteredAtLocal", value.bedEnteredAtLocal)
        put("trySleepAtLocal", value.trySleepAtLocal)
        put("sleepOnsetLatencyMin", value.sleepOnsetLatencyMin)
        put("awakeningCount", value.awakeningCount)
        put("wakeAfterSleepOnsetMin", value.wakeAfterSleepOnsetMin)
        put("finalAwakeningAtLocal", value.finalAwakeningAtLocal)
        put("outOfBedAtLocal", value.outOfBedAtLocal)
        put("sleepQuality", JSONObject().apply {
            put("code", value.sleepQuality.code)
            put("label", value.sleepQuality.label)
        })
        putNullable("comment", value.comment)
        put("source", value.source)
        put("consistencyWarning", value.consistencyWarning)
        put("createdAt", value.createdAt)
        put("updatedAt", value.updatedAt)
    }

    private fun weeklyJson(value: OpenWeeklySummary): JSONObject = JSONObject().apply {
        put("periodIndex", value.periodIndex)
        put("periodStartDate", value.periodStartDate)
        put("periodEndDate", value.periodEndDate)
        put("validEntryCount", value.validEntryCount)
        putNullable("avgSleepOnsetLatencyMin", value.avgSleepOnsetLatencyMin)
        putNullable("avgAwakeningCount", value.avgAwakeningCount)
        putNullable("avgWakeAfterSleepOnsetMin", value.avgWakeAfterSleepOnsetMin)
        putNullable("avgTerminalWakefulnessMin", value.avgTerminalWakefulnessMin)
        putNullable("avgTimeInBedMin", value.avgTimeInBedMin)
        putNullable("avgSleepQuality", value.avgSleepQuality)
        put("sourceEntryIds", JSONArray(value.sourceEntryIds.sorted()))
        put("ruleVersion", value.ruleVersion)
        put("derived", value.derived)
        put("generatedAt", value.generatedAt)
        put("revision", value.revision)
        put("isCurrent", value.isCurrent)
        putNullable("supersedesSummaryId", value.supersedesSummaryId)
    }

    private fun learningJson(value: OpenLearningData): JSONObject = JSONObject().apply {
        put("contentVersions", JSONArray(value.contentVersions.sorted()))
        put("progress", JSONArray(value.progress.sortedWith(compareBy({ it.contentVersion }, { it.contentId })).map {
            JSONObject().apply {
                put("contentId", it.contentId)
                put("contentVersion", it.contentVersion)
                put("state", it.state)
                put("updatedAt", it.updatedAt)
                putNullable("completedAt", it.completedAt)
            }
        }))
        put("choices", JSONArray(value.choices.sortedWith(compareBy({ it.contentVersion }, { it.contentId })).map {
            JSONObject().apply {
                put("contentId", it.contentId)
                put("contentVersion", it.contentVersion)
                put("optionId", it.optionId)
                put("committedAt", it.committedAt)
                put("updatedAt", it.updatedAt)
            }
        }))
        put("records", JSONArray(value.records.sortedWith(compareBy({ it.contentVersion }, { it.contentId }, { it.recordId })).map {
            JSONObject().apply {
                put("recordId", it.recordId)
                put("contentId", it.contentId)
                put("contentVersion", it.contentVersion)
                putNullable("promptId", it.promptId)
                put("recordKind", it.recordKind)
                put("title", it.title)
                put("text", it.text)
                put("createdAt", it.createdAt)
                put("updatedAt", it.updatedAt)
                put("revision", it.revision)
            }
        }))
        put("reviewStates", JSONArray(value.reviewStates.sortedWith(compareBy({ it.contentVersion }, { it.contentId })).map {
            JSONObject().apply {
                put("contentId", it.contentId)
                put("contentVersion", it.contentVersion)
                put("reviewState", it.reviewState)
                put("updatedAt", it.updatedAt)
                putNullable("reviewedAt", it.reviewedAt)
            }
        }))
    }

    private fun JSONObject.putNullable(key: String, value: Any?) {
        put(key, value ?: JSONObject.NULL)
    }
}
