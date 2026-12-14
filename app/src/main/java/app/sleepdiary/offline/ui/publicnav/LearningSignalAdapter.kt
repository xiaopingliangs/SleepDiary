package app.sleepdiary.offline.ui.publicnav

import app.sleepdiary.offline.data.repository.EducationUserDataSnapshot
import app.sleepdiary.offline.domain.education.EducationContentRegistry
import app.sleepdiary.offline.domain.link.LearningSignal
import app.sleepdiary.offline.ui.education.EducationExperienceDefinitions

/**
 * Maps explicit Education user state to the read-only learning signal.
 *
 * Only progress, saved-for-review state and explicit EducationRecord associations
 * are used. WorkspaceRecord bodies are never read here.
 */
object LearningSignalAdapter {
    fun build(snapshot: EducationUserDataSnapshot?): LearningSignal {
        if (snapshot == null) return LearningSignal.EMPTY

        val version = EducationContentRegistry.PUBLIC_CANDIDATE_CONTENT_VERSION
        val progress = snapshot.progress.filter { it.contentVersionId == version }
        val reviews = snapshot.reviewStates.filter {
            it.contentVersionId == version && it.reviewState == "SAVED_FOR_REVIEW"
        }
        val records = snapshot.records.filter { it.contentVersionId == version }

        val inProgress = linkedSetOf<String>()
        val completed = linkedSetOf<String>()
        val savedForReview = linkedSetOf<String>()
        val linkedNotes = linkedSetOf<String>()

        EducationExperienceDefinitions.all.forEach { experience ->
            val state = progress.firstOrNull { it.contentId == experience.sceneId }?.state
            if (state == "IN_PROGRESS") inProgress += experience.id
            if (state == "COMPLETED") completed += experience.id

            val contentIds = (experience.contentIds + experience.sceneId).toSet()
            if (reviews.any { it.contentId in contentIds }) savedForReview += experience.id
            if (records.any { it.contentId in contentIds }) linkedNotes += experience.id
        }

        return LearningSignal(
            inProgressExperienceIds = inProgress,
            completedExperienceIds = completed,
            savedForReviewExperienceIds = savedForReview,
            linkedNoteExperienceIds = linkedNotes
        )
    }
}
