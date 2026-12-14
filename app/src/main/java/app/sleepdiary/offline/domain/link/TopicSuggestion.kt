package app.sleepdiary.offline.domain.link

import java.time.LocalDate

/** A pre-authored education topic suggestion; never a diagnosis or personal advice. */
data class TopicSuggestion(
    val ruleId: String,
    val ruleVersion: String,
    val topicId: String,
    val experienceId: String,
    val reasonCodes: List<String>,
    val explanation: String,
    val boundaryNotice: String,
    val sourceEntryId: String,
    val sourceSleepDate: LocalDate,
    val estimatedSleepDurationMinutes: Int,
    val contractVersion: String = CognitiveLinkVersions.TOPIC_SUGGESTION
) {
    init {
        require(ruleId.isNotBlank()) { "ruleId must not be blank" }
        require(ruleVersion.isNotBlank()) { "ruleVersion must not be blank" }
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        require(experienceId.isNotBlank()) { "experienceId must not be blank" }
        require(reasonCodes.isNotEmpty()) { "reasonCodes must not be empty" }
        require(explanation.isNotBlank()) { "explanation must not be blank" }
        require(boundaryNotice.isNotBlank()) { "boundaryNotice must not be blank" }
        require(sourceEntryId.isNotBlank()) { "sourceEntryId must not be blank" }
        require(estimatedSleepDurationMinutes >= 0) {
            "estimatedSleepDurationMinutes must not be negative"
        }
    }
}

object CognitiveLinkReasonCodes {
    const val RECENT_SHORT_SLEEP = "RECENT_SHORT_SLEEP"
    const val RECENT_LOW_QUALITY = "RECENT_LOW_QUALITY"
    const val NO_SAVED_PROGRESS = "NO_SAVED_PROGRESS"
}
