package app.sleepdiary.offline.domain.export.opendata

/** Office-friendly projections. UTF-8 BOM keeps Excel/WPS from misreading Chinese. */
object OpenDataCsv {
    private const val BOM = "\uFEFF"

    fun diary(entries: List<OpenDiaryEntry>): String {
        val header = listOf(
            "sleepDate", "timezone",
            "bedEnteredAtLocal", "trySleepAtLocal",
            "sleepOnsetLatencyMin", "awakeningCount", "wakeAfterSleepOnsetMin",
            "finalAwakeningAtLocal", "outOfBedAtLocal",
            "sleepQualityCode", "sleepQualityLabel",
            "comment", "source", "consistencyWarning", "createdAt", "updatedAt"
        )
        return buildString {
            append(BOM)
            append(header.joinToString(","))
            append('\n')
            entries.sortedWith(compareBy({ it.sleepDate }, { it.createdAt })).forEach { entry ->
                append(listOf(
                    entry.sleepDate,
                    entry.timezone,
                    entry.bedEnteredAtLocal,
                    entry.trySleepAtLocal,
                    entry.sleepOnsetLatencyMin.toString(),
                    entry.awakeningCount.toString(),
                    entry.wakeAfterSleepOnsetMin.toString(),
                    entry.finalAwakeningAtLocal,
                    entry.outOfBedAtLocal,
                    entry.sleepQuality.code.toString(),
                    entry.sleepQuality.label,
                    entry.comment.orEmpty(),
                    entry.source,
                    entry.consistencyWarning.toString(),
                    entry.createdAt,
                    entry.updatedAt
                ).joinToString(",") { escape(it) })
                append('\n')
            }
        }
    }

    fun learningRecords(learning: OpenLearningData?): String {
        val header = listOf(
            "recordId", "contentId", "contentVersion", "promptId",
            "recordKind", "title", "text", "createdAt", "updatedAt", "revision"
        )
        return buildString {
            append(BOM)
            append(header.joinToString(","))
            append('\n')
            learning?.records
                ?.sortedWith(compareBy({ it.contentVersion }, { it.contentId }, { it.recordId }))
                ?.forEach { record ->
                    append(listOf(
                        record.recordId,
                        record.contentId,
                        record.contentVersion,
                        record.promptId.orEmpty(),
                        record.recordKind,
                        record.title,
                        record.text,
                        record.createdAt,
                        record.updatedAt,
                        record.revision.toString()
                    ).joinToString(",") { escape(it) })
                    append('\n')
                }
        }
    }

    private fun escape(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuotes) return value
        return '"' + value.replace("\"", "\"\"") + '"'
    }
}
