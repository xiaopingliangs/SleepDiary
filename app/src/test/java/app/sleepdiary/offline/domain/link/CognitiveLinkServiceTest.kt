package app.sleepdiary.offline.domain.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CognitiveLinkServiceTest {
    private val reference = LocalDate.parse("2026-11-09")
    private val service = CognitiveLinkService()

    private val catalog = TopicCatalog(
        topics = listOf(
            TopicDefinition(
                topicId = CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID,
                beliefId = CognitiveLinkVersions.BAD_NIGHT_BELIEF_ID,
                experienceId = CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID,
                contentVersionId = CognitiveLinkVersions.CONTENT_VERSION,
                contentIds = listOf(
                    "SCENE-CH05-CARD1",
                    "COGNITIVE-EXERCISE-CH05-CARD1",
                    "CONTENT-BLOCK-CH05-CARD1-DETAIL"
                ),
                boundaryNotice = "一般教育内容；不诊断、不根据个人数据给建议、不创建或改变治疗。",
                active = true
            )
        )
    )

    private fun signal(
        validDays: Int = 3,
        shortDays: Int = 1,
        minutes: Int = 180,
        entryId: String? = "entry-1",
        date: LocalDate? = reference.minusDays(1),
        lowQualityDays: Int = 0,
        lowQualityMinutes: Int = 385,
        lowQualityScore: Int? = 2
    ) = DiaryNeutralSignal(
        referenceDate = reference,
        windowStart = reference.minusDays(6),
        windowEnd = reference,
        validDiaryDayCount = validDays,
        shortSleepDayCount = shortDays,
        mostRecentShortSleepEntryId = entryId,
        mostRecentShortSleepDate = date,
        mostRecentShortSleepMinutes = minutes,
        lowQualityDayCount = lowQualityDays,
        mostRecentLowQualityEntryId = if (lowQualityDays > 0) "low-quality-entry" else null,
        mostRecentLowQualityDate = if (lowQualityDays > 0) reference.minusDays(2) else null,
        mostRecentLowQualityScore = if (lowQualityDays > 0) lowQualityScore else null,
        mostRecentLowQualityMinutes = if (lowQualityDays > 0) lowQualityMinutes else null
    )

    private fun evaluate(
        signal: DiaryNeutralSignal = signal(),
        learning: LearningSignal = LearningSignal.EMPTY,
        dismissed: Set<String> = emptySet(),
        enabled: Boolean = true
    ) = service.evaluate(signal, learning, catalog, dismissed, enabled)

    @Test
    fun disabledMatchingReturnsNoSuggestion() {
        assertNull(evaluate(enabled = false))
    }

    @Test
    fun fewerThanThreeValidDiaryDaysReturnsNoSuggestion() {
        assertNull(evaluate(signal(validDays = 2)))
    }

    @Test
    fun noShortSleepDayReturnsNoSuggestion() {
        assertNull(evaluate(signal(shortDays = 0, minutes = 241)))
    }

    @Test
    fun twoLowQualityNightsTriggerTheQualityRule() {
        val suggestion = checkNotNull(
            evaluate(
                signal(
                    shortDays = 0,
                    entryId = null,
                    date = null,
                    lowQualityDays = 2
                )
            )
        )

        assertEquals(CognitiveLinkVersions.LOW_QUALITY_RULE_ID, suggestion.ruleId)
        assertEquals(
            listOf(
                CognitiveLinkReasonCodes.RECENT_LOW_QUALITY,
                CognitiveLinkReasonCodes.NO_SAVED_PROGRESS
            ),
            suggestion.reasonCodes
        )
        assertTrue(suggestion.explanation.contains("2 天你给自己的睡眠质量评分较低"))
        assertFalse(suggestion.explanation.contains("估计睡眠较少"))
    }

    @Test
    fun oneLowQualityNightDoesNotTriggerTheQualityRule() {
        assertNull(
            evaluate(
                signal(
                    shortDays = 0,
                    entryId = null,
                    date = null,
                    lowQualityDays = 1
                )
            )
        )
    }

    @Test
    fun qualityRuleTakesPriorityWhenBothTriggersMatch() {
        val suggestion = checkNotNull(evaluate(signal(shortDays = 1, lowQualityDays = 2)))

        assertEquals(CognitiveLinkVersions.LOW_QUALITY_RULE_ID, suggestion.ruleId)
    }

    @Test
    fun validSignalReturnsOnePreAuthoredTopicSuggestion() {
        val suggestion = checkNotNull(evaluate())

        assertEquals(CognitiveLinkVersions.BAD_NIGHT_RULE_ID, suggestion.ruleId)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_RULE_VERSION, suggestion.ruleVersion)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID, suggestion.topicId)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID, suggestion.experienceId)
        assertEquals(
            listOf(
                CognitiveLinkReasonCodes.RECENT_SHORT_SLEEP,
                CognitiveLinkReasonCodes.NO_SAVED_PROGRESS
            ),
            suggestion.reasonCodes
        )
        assertEquals("entry-1", suggestion.sourceEntryId)
        assertEquals(reference.minusDays(1), suggestion.sourceSleepDate)
        assertEquals(180, suggestion.estimatedSleepDurationMinutes)
        assertTrue(suggestion.explanation.contains("3 天记录"))
        assertTrue(suggestion.explanation.contains("1 天估计睡眠较少"))
        assertTrue(suggestion.explanation.contains("学习进度"))
        assertFalse(suggestion.explanation.contains("180"))
        assertFalse(suggestion.explanation.contains("分钟"))
        assertTrue(suggestion.boundaryNotice.isNotBlank())
    }

    @Test
    fun inProgressExperienceExcludesSuggestion() {
        assertNull(
            evaluate(
                learning = LearningSignal.EMPTY.copy(
                    inProgressExperienceIds = setOf(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID)
                )
            )
        )
    }

    @Test
    fun completedExperienceExcludesSuggestion() {
        assertNull(
            evaluate(
                learning = LearningSignal.EMPTY.copy(
                    completedExperienceIds = setOf(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID)
                )
            )
        )
    }

    @Test
    fun savedForReviewExperienceExcludesSuggestion() {
        assertNull(
            evaluate(
                learning = LearningSignal.EMPTY.copy(
                    savedForReviewExperienceIds = setOf(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID)
                )
            )
        )
    }

    @Test
    fun linkedNoteExperienceExcludesSuggestion() {
        assertNull(
            evaluate(
                learning = LearningSignal.EMPTY.copy(
                    linkedNoteExperienceIds = setOf(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID)
                )
            )
        )
    }

    @Test
    fun dismissedTopicExcludesSuggestion() {
        assertNull(evaluate(dismissed = setOf(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID)))
    }

    @Test
    fun inactiveTopicReturnsNoSuggestion() {
        val inactive = TopicCatalog(topics = catalog.topics.map { it.copy(active = false) })
        assertNull(service.evaluate(signal(), LearningSignal.EMPTY, inactive))
    }

    @Test
    fun missingTopicReturnsNoSuggestion() {
        assertNull(service.evaluate(signal(), LearningSignal.EMPTY, TopicCatalog(emptyList())))
    }

    @Test
    fun missingShortSleepSourceReturnsNoSuggestion() {
        assertNull(evaluate(signal(entryId = null, date = null)))
    }

    @Test
    fun estimateAboveShortSleepThresholdReturnsNoSuggestion() {
        assertNull(evaluate(signal(minutes = 241)))
    }

    @Test
    fun signalOutsideConfiguredWindowReturnsNoSuggestion() {
        assertNull(evaluate(signal().copy(windowStart = reference.minusDays(5))))
        assertNull(evaluate(signal().copy(windowEnd = reference.minusDays(1))))
    }

    @Test
    fun evaluationIsDeterministicAndDoesNotMutateInputs() {
        val signal = signal()
        val learning = LearningSignal.EMPTY

        val first = service.evaluate(signal, learning, catalog)
        val second = service.evaluate(signal, learning, catalog)

        assertEquals(first, second)
        assertEquals(signal, signal())
        assertEquals(LearningSignal.EMPTY, learning)
    }
}
