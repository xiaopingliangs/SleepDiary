package app.sleepdiary.offline.ui.publicnav

import app.sleepdiary.offline.data.entity.SleepDiaryEntry
import app.sleepdiary.offline.domain.education.ContextualEducationMatcher
import app.sleepdiary.offline.domain.link.DiaryNeutralSignal
import java.time.LocalDate

/**
 * Builds the read-only diary signal used by the cognitive link layer.
 *
 * The existing neutral estimate remains the single source of the duration
 * calculation. Invalid legacy rows are skipped and raw entries are never rewritten.
 */
object DiaryNeutralSignalAdapter {
    const val WINDOW_DAYS = 7
    const val SHORT_SLEEP_THRESHOLD_MINUTES = 240
    const val LOW_QUALITY_MAX_SCORE = 2

    fun build(
        referenceDate: LocalDate,
        entries: List<SleepDiaryEntry>
    ): DiaryNeutralSignal {
        val windowStart = referenceDate.minusDays((WINDOW_DAYS - 1).toLong())
        val validDays = entries.mapNotNull { entry ->
            val sleepDate = runCatching { LocalDate.parse(entry.sleepDate) }.getOrNull()
                ?: return@mapNotNull null
            if (sleepDate.isBefore(windowStart) || sleepDate.isAfter(referenceDate)) {
                return@mapNotNull null
            }
            val minutes = ContextualEducationMatcher.estimatedSleepDurationMinutes(entry)
                ?: return@mapNotNull null
            DiaryDay(entry.id, sleepDate, minutes, entry.updatedAtUtc, entry.sleepQuality)
        }.groupBy { it.sleepDate }
            .map { (_, rows) -> rows.maxWithOrNull(DIARY_DAY_ORDER) ?: rows.first() }
            .sortedBy { it.sleepDate }

        val shortDays = validDays.filter {
            it.minutes <= SHORT_SLEEP_THRESHOLD_MINUTES
        }
        val lowQualityDays = validDays.filter {
            it.quality <= LOW_QUALITY_MAX_SCORE
        }
        val mostRecentShort = shortDays.maxByOrNull { it.sleepDate }
        val mostRecentLowQuality = lowQualityDays.maxByOrNull { it.sleepDate }

        return DiaryNeutralSignal(
            referenceDate = referenceDate,
            windowStart = windowStart,
            windowEnd = referenceDate,
            validDiaryDayCount = validDays.size,
            shortSleepDayCount = shortDays.size,
            mostRecentShortSleepEntryId = mostRecentShort?.entryId,
            mostRecentShortSleepDate = mostRecentShort?.sleepDate,
            mostRecentShortSleepMinutes = mostRecentShort?.minutes,
            lowQualityDayCount = lowQualityDays.size,
            mostRecentLowQualityEntryId = mostRecentLowQuality?.entryId,
            mostRecentLowQualityDate = mostRecentLowQuality?.sleepDate,
            mostRecentLowQualityScore = mostRecentLowQuality?.quality,
            mostRecentLowQualityMinutes = mostRecentLowQuality?.minutes
        )
    }

    private data class DiaryDay(
        val entryId: String,
        val sleepDate: LocalDate,
        val minutes: Int,
        val updatedAtUtc: String,
        val quality: Int
    )

    private val DIARY_DAY_ORDER =
        compareBy<DiaryDay> { it.updatedAtUtc }.thenBy { it.entryId }
}
