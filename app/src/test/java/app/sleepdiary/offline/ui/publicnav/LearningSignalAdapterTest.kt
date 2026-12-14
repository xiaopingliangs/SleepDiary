package app.sleepdiary.offline.ui.publicnav

import app.sleepdiary.offline.data.entity.EducationProgress
import app.sleepdiary.offline.data.entity.EducationRecord
import app.sleepdiary.offline.data.entity.EducationReviewState
import app.sleepdiary.offline.data.repository.EducationUserDataSnapshot
import app.sleepdiary.offline.domain.link.CognitiveLinkVersions
import app.sleepdiary.offline.domain.link.LearningSignal
import app.sleepdiary.offline.ui.education.EducationExperienceDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningSignalAdapterTest {
    private val version = CognitiveLinkVersions.CONTENT_VERSION
    private val experience = EducationExperienceDefinitions.all.first { it.id == "bad_night" }

    private fun snapshot(
        progress: List<EducationProgress> = emptyList(),
        reviews: List<EducationReviewState> = emptyList(),
        records: List<EducationRecord> = emptyList()
    ) = EducationUserDataSnapshot(
        contentVersions = emptyList(),
        progress = progress,
        committedChoices = emptyList(),
        reviewStates = reviews,
        records = records,
        positions = emptyList()
    )

    private fun progress(state: String) = EducationProgress(
        contentVersionId = version,
        contentId = experience.sceneId,
        state = state,
        updatedAtUtc = "2026-11-09T00:00:00Z"
    )

    private fun review(contentId: String) = EducationReviewState(
        contentVersionId = version,
        contentId = contentId,
        reviewState = "SAVED_FOR_REVIEW",
        createdAtUtc = "2026-11-09T00:00:00Z",
        updatedAtUtc = "2026-11-09T00:00:00Z"
    )

    private fun record(contentId: String) = EducationRecord(
        workspaceRecordId = "record-1",
        contentVersionId = version,
        contentId = contentId,
        recordKind = "NOTE",
        createdAtUtc = "2026-11-09T00:00:00Z"
    )

    @Test
    fun nullSnapshotProducesEmptySignal() {
        assertEquals(LearningSignal.EMPTY, LearningSignalAdapter.build(null))
    }

    @Test
    fun progressOnSceneMapsToExperienceState() {
        val inProgress = LearningSignalAdapter.build(snapshot(progress = listOf(progress("IN_PROGRESS"))))
        val completed = LearningSignalAdapter.build(snapshot(progress = listOf(progress("COMPLETED"))))

        assertEquals(setOf(experience.id), inProgress.inProgressExperienceIds)
        assertTrue(inProgress.completedExperienceIds.isEmpty())
        assertEquals(setOf(experience.id), completed.completedExperienceIds)
        assertTrue(completed.inProgressExperienceIds.isEmpty())
    }

    @Test
    fun reviewOnChildContentMapsToSavedForReview() {
        val signal = LearningSignalAdapter.build(
            snapshot(reviews = listOf(review(experience.contentIds.first())))
        )

        assertEquals(setOf(experience.id), signal.savedForReviewExperienceIds)
    }

    @Test
    fun explicitRecordAssociationMapsToLinkedNote() {
        val signal = LearningSignalAdapter.build(
            snapshot(records = listOf(record(experience.sceneId)))
        )

        assertEquals(setOf(experience.id), signal.linkedNoteExperienceIds)
    }

    @Test
    fun oldContentVersionIsIgnored() {
        val old = snapshot(
            progress = listOf(progress("COMPLETED").copy(contentVersionId = "OLD_VERSION")),
            reviews = listOf(review(experience.sceneId).copy(contentVersionId = "OLD_VERSION")),
            records = listOf(record(experience.sceneId).copy(contentVersionId = "OLD_VERSION"))
        )

        assertEquals(LearningSignal.EMPTY, LearningSignalAdapter.build(old))
    }

    @Test
    fun beliefRatingsStayEmptyInV1() {
        val signal = LearningSignalAdapter.build(snapshot(progress = listOf(progress("IN_PROGRESS"))))

        assertTrue(signal.beliefRatings.isEmpty())
    }
}
