package app.sleepdiary.offline.domain.link

/**
 * Explicit, structured learning state only.
 *
 * Note bodies are deliberately absent: they live in WorkspaceRecord and are never
 * read by the cognitive link layer. Belief ratings are reserved and stay empty in v1.
 */
data class LearningSignal(
    val inProgressExperienceIds: Set<String> = emptySet(),
    val completedExperienceIds: Set<String> = emptySet(),
    val savedForReviewExperienceIds: Set<String> = emptySet(),
    val linkedNoteExperienceIds: Set<String> = emptySet(),
    val beliefRatings: Map<String, Int> = emptyMap(),
    val contractVersion: String = CognitiveLinkVersions.LEARNING_SIGNAL
) {
    init {
        require(beliefRatings.values.all { it in 0..10 }) {
            "belief ratings must stay within 0..10"
        }
    }

    companion object {
        val EMPTY = LearningSignal()
    }
}
