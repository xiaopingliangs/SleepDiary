package app.sleepdiary.offline.domain.link

import java.time.LocalDate

/**
 * Deterministic rule that selects at most one pre-authored Education topic.
 *
 * The rule consumes already-derived, read-only signals. It does not read diaries,
 * repositories, notes, Safety or Treatment data, and it never writes user state.
 */
class CognitiveLinkRule(
    val ruleId: String,
    val ruleVersion: String,
    val topicId: String,
    val priority: Int = 0,
    val windowDays: Int = 7,
    val minimumValidDiaryDays: Int = 3,
    val shortSleepThresholdMinutes: Int = 240,
    val minimumShortSleepDays: Int = 1,
    val minimumLowQualityDays: Int = 0,
    val lowQualityMaxScore: Int = 2,
    val dismissalCooldownDays: Long = 7
) {
    init {
        require(ruleId.isNotBlank()) { "ruleId must not be blank" }
        require(ruleVersion.isNotBlank()) { "ruleVersion must not be blank" }
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        require(windowDays > 0) { "windowDays must be positive" }
        require(minimumValidDiaryDays > 0) { "minimumValidDiaryDays must be positive" }
        require(shortSleepThresholdMinutes > 0) { "shortSleepThresholdMinutes must be positive" }
        require(minimumShortSleepDays >= 0) { "minimumShortSleepDays must not be negative" }
        require(minimumLowQualityDays >= 0) { "minimumLowQualityDays must not be negative" }
        require(minimumShortSleepDays > 0 || minimumLowQualityDays > 0) {
            "At least one trigger must be configured"
        }
        require(lowQualityMaxScore in 1..5) { "lowQualityMaxScore must be in 1..5" }
        require(dismissalCooldownDays > 0) { "dismissalCooldownDays must be positive" }
    }

    fun evaluate(
        signal: DiaryNeutralSignal,
        learning: LearningSignal,
        catalog: TopicCatalog,
        dismissedTopicIds: Set<String>,
        enabled: Boolean
    ): TopicSuggestion? {
        if (!enabled) return null
        if (signal.windowEnd != signal.referenceDate) return null
        if (signal.windowStart != signal.referenceDate.minusDays((windowDays - 1).toLong())) {
            return null
        }
        if (signal.validDiaryDayCount < minimumValidDiaryDays) return null

        val shortTriggered =
            minimumShortSleepDays > 0 && signal.shortSleepDayCount >= minimumShortSleepDays
        val qualityTriggered =
            minimumLowQualityDays > 0 && signal.lowQualityDayCount >= minimumLowQualityDays
        if (!shortTriggered && !qualityTriggered) return null

        val topic = catalog.activeById(topicId) ?: return null
        val experienceId = topic.experienceId

        if (experienceId in learning.inProgressExperienceIds) return null
        if (experienceId in learning.completedExperienceIds) return null
        if (experienceId in learning.savedForReviewExperienceIds) return null
        if (experienceId in learning.linkedNoteExperienceIds) return null
        if (topicId in dismissedTopicIds) return null

        val sourceEntryId: String
        val sourceSleepDate: LocalDate
        val minutes: Int
        val reasonCode: String
        val explanation: String

        if (qualityTriggered) {
            sourceEntryId = signal.mostRecentLowQualityEntryId ?: return null
            sourceSleepDate = signal.mostRecentLowQualityDate ?: return null
            minutes = signal.mostRecentLowQualityMinutes ?: return null
            val score = signal.mostRecentLowQualityScore
            if (score != null && score > lowQualityMaxScore) return null
            reasonCode = CognitiveLinkReasonCodes.RECENT_LOW_QUALITY
            explanation = "过去 $windowDays 天你有 ${signal.validDiaryDayCount} 天记录，" +
                "其中 ${signal.lowQualityDayCount} 天你给自己的睡眠质量评分较低。" +
                "你还没有保存过这个话题的学习进度。"
        } else {
            sourceEntryId = signal.mostRecentShortSleepEntryId ?: return null
            sourceSleepDate = signal.mostRecentShortSleepDate ?: return null
            minutes = signal.mostRecentShortSleepMinutes ?: return null
            if (minutes > shortSleepThresholdMinutes) return null
            reasonCode = CognitiveLinkReasonCodes.RECENT_SHORT_SLEEP
            explanation = "过去 $windowDays 天你有 ${signal.validDiaryDayCount} 天记录，" +
                "其中 ${signal.shortSleepDayCount} 天估计睡眠较少。" +
                "你还没有保存过这个话题的学习进度。"
        }

        return TopicSuggestion(
            ruleId = ruleId,
            ruleVersion = ruleVersion,
            topicId = topic.topicId,
            experienceId = experienceId,
            reasonCodes = listOf(
                reasonCode,
                CognitiveLinkReasonCodes.NO_SAVED_PROGRESS
            ),
            explanation = explanation,
            boundaryNotice = topic.boundaryNotice,
            sourceEntryId = sourceEntryId,
            sourceSleepDate = sourceSleepDate,
            estimatedSleepDurationMinutes = minutes
        )
    }
}
