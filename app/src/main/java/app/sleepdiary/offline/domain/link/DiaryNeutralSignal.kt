package app.sleepdiary.offline.domain.link

import java.time.LocalDate

/** Read-only neutral facts derived from valid diary rows. */
data class DiaryNeutralSignal(
    val referenceDate: LocalDate,
    val windowStart: LocalDate,
    val windowEnd: LocalDate,
    val validDiaryDayCount: Int,
    val shortSleepDayCount: Int,
    val mostRecentShortSleepEntryId: String?,
    val mostRecentShortSleepDate: LocalDate?,
    val mostRecentShortSleepMinutes: Int?,
    val lowQualityDayCount: Int = 0,
    val mostRecentLowQualityEntryId: String? = null,
    val mostRecentLowQualityDate: LocalDate? = null,
    val mostRecentLowQualityScore: Int? = null,
    val mostRecentLowQualityMinutes: Int? = null,
    val contractVersion: String = CognitiveLinkVersions.DIARY_SIGNAL
) {
    init {
        require(validDiaryDayCount >= 0) { "validDiaryDayCount must not be negative" }
        require(shortSleepDayCount >= 0) { "shortSleepDayCount must not be negative" }
        require(shortSleepDayCount <= validDiaryDayCount) {
            "shortSleepDayCount cannot exceed validDiaryDayCount"
        }
        require(lowQualityDayCount >= 0) { "lowQualityDayCount must not be negative" }
        require(lowQualityDayCount <= validDiaryDayCount) {
            "lowQualityDayCount cannot exceed validDiaryDayCount"
        }
        require(!windowStart.isAfter(windowEnd)) { "windowStart must not be after windowEnd" }
    }
}
