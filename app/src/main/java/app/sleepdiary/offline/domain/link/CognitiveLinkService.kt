package app.sleepdiary.offline.domain.link

/**
 * Pure evaluator for pre-authored education topic suggestions.
 *
 * Returns at most one suggestion. It has no Android, Room, repository, Safety or
 * Treatment dependency and performs no writes.
 */
class CognitiveLinkService(
    private val rules: List<CognitiveLinkRule> = listOf(
        CognitiveLinkRule(
            ruleId = CognitiveLinkVersions.LOW_QUALITY_RULE_ID,
            ruleVersion = CognitiveLinkVersions.LOW_QUALITY_RULE_VERSION,
            topicId = CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID,
            priority = 10,
            minimumShortSleepDays = 0,
            minimumLowQualityDays = 2
        ),
        CognitiveLinkRule(
            ruleId = CognitiveLinkVersions.BAD_NIGHT_RULE_ID,
            ruleVersion = CognitiveLinkVersions.BAD_NIGHT_RULE_VERSION,
            topicId = CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID
        )
    )
) {
    fun evaluate(
        signal: DiaryNeutralSignal,
        learning: LearningSignal,
        catalog: TopicCatalog,
        dismissedTopicIds: Set<String> = emptySet(),
        enabled: Boolean = true
    ): TopicSuggestion? {
        for (rule in rules.sortedByDescending { it.priority }) {
            val suggestion = rule.evaluate(signal, learning, catalog, dismissedTopicIds, enabled)
            if (suggestion != null) return suggestion
        }
        return null
    }
}
