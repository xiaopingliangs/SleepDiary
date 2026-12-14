package app.sleepdiary.offline.data.education

import app.sleepdiary.offline.domain.link.CognitiveLinkVersions
import app.sleepdiary.offline.ui.education.EducationExperienceDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TopicCatalogLoaderTest {
    @Test
    fun packagedCatalogMatchesExistingBadNightExperience() {
        val catalog = TopicCatalogLoader.fromAssets(RuntimeEnvironment.getApplication().assets)
        val topic = catalog.topics.single()
        val experience = EducationExperienceDefinitions.all.first { it.id == topic.experienceId }

        assertEquals(CognitiveLinkVersions.TOPIC_CATALOG, catalog.catalogVersion)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID, topic.topicId)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_BELIEF_ID, topic.beliefId)
        assertEquals(CognitiveLinkVersions.BAD_NIGHT_EXPERIENCE_ID, topic.experienceId)
        assertEquals(CognitiveLinkVersions.CONTENT_VERSION, topic.contentVersionId)
        assertEquals(experience.contentIds, topic.contentIds)
        assertNotNull(catalog.activeById(CognitiveLinkVersions.BAD_NIGHT_TOPIC_ID))
    }

    @Test
    fun unsupportedCatalogVersionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            TopicCatalogLoader.parse(
                """
                {
                  "catalogVersion": "TOPIC_CATALOG_9.9",
                  "topics": []
                }
                """.trimIndent()
            )
        }
    }

    @Test
    fun emptyCatalogIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            TopicCatalogLoader.parse(
                """
                {
                  "catalogVersion": "TOPIC_CATALOG_1.0",
                  "topics": []
                }
                """.trimIndent()
            )
        }
    }

    @Test
    fun contentVersionMismatchIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            TopicCatalogLoader.parse(
                """
                {
                  "catalogVersion": "TOPIC_CATALOG_1.0",
                  "topics": [
                    {
                      "topicId": "TOPIC-BAD-NIGHT",
                      "beliefId": "BELIEF-BAD-NIGHT-CATASTROPHIC-1",
                      "experienceId": "bad_night",
                      "contentVersionId": "OLD_VERSION",
                      "contentIds": ["SCENE-CH05-CARD1"],
                      "boundaryNotice": "一般教育内容；不诊断、不根据个人数据给建议、不创建或改变治疗。",
                      "active": true
                    }
                  ]
                }
                """.trimIndent()
            )
        }
    }
}
