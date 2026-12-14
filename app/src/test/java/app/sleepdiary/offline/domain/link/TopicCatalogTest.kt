package app.sleepdiary.offline.domain.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopicCatalogTest {
    private fun topic(
        topicId: String = CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID,
        active: Boolean = true
    ) = TopicDefinition(
        topicId = topicId,
        beliefId = CognitiveLinkVersions.BAD_NIGHT_BELIEF_ID,
        experienceId = CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID,
        contentVersionId = CognitiveLinkVersions.CONTENT_VERSION,
        contentIds = listOf("SCENE-CH05-CARD1"),
        boundaryNotice = "一般教育内容；不诊断、不根据个人数据给建议、不创建或改变治疗。",
        active = active
    )

    @Test(expected = IllegalArgumentException::class)
    fun duplicateTopicIdsAreRejected() {
        TopicCatalog(listOf(topic(), topic()))
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankTopicFieldIsRejected() {
        topic().copy(beliefId = " ")
    }

    @Test
    fun activeByIdReturnsOnlyActiveTopic() {
        val catalog = TopicCatalog(listOf(topic(active = false)))

        assertNull(catalog.activeById(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID))
        assertEquals(
            CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID,
            TopicCatalog(listOf(topic())).activeById(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID)?.topicId
        )
    }
}
