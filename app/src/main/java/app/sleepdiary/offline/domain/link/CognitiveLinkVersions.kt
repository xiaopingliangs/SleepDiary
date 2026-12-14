package app.sleepdiary.offline.domain.link

import app.sleepdiary.offline.domain.education.EducationContentRegistry

object CognitiveLinkVersions {
    const val RULE = "COGNITIVE_LINK_RULE_1.0"
    const val TOPIC_CATALOG = "TOPIC_CATALOG_1.0"
    const val DIARY_SIGNAL = "DIARY_NEUTRAL_SIGNAL_1.0"
    const val LEARNING_SIGNAL = "LEARNING_SIGNAL_1.0"
    const val TOPIC_SUGGESTION = "TOPIC_SUGGESTION_1.0"

    const val BAD_NIGHT_RULE_ID = "RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_2"
    const val BAD_NIGHT_RULE_VERSION = "1.0"
    const val LOW_QUALITY_RULE_ID = "RECENT_LOW_SUBJECTIVE_QUALITY_TO_COGNITIVE_EXPERIENCE_1"
    const val LOW_QUALITY_RULE_VERSION = "1.0"
    const val BAD_NIGHT_TOPIC_ID = "TOPIC-BAD-NIGHT"
    const val BAD_NIGHT_BELIEF_ID = "BELIEF-BAD-NIGHT-CATASTROPHIC-1"
    const val BAD_NIGHT_EXPERIENCE_ID = "bad_night"

    const val CONTENT_VERSION = EducationContentRegistry.PUBLIC_CANDIDATE_CONTENT_VERSION
}
