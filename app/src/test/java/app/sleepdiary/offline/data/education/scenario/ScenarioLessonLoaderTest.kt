package app.sleepdiary.offline.data.education.scenario

import app.sleepdiary.offline.domain.education.scenario.ScenarioLessonValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScenarioLessonLoaderTest {
    private val assets = RuntimeEnvironment.getApplication().assets
    private val catalog = ScenarioCatalogLoader.fromAssets(assets)
    private val lessons = ScenarioLessonLoader.fromAssets(assets)

    @Test
    fun packagedLessonIsStructurallyValid() {
        ScenarioLessonValidator.requireValid(lessons, catalog.concepts)
    }

    @Test
    fun goldLessonCarriesTheCbtiRecommendationAndTermCards() {
        val lesson = lessons.lessons.single { it.scenarioId == "S1-01" }
        assertEquals("B", lesson.cbtiRecommendedOptionId)
        assertEquals(3, lesson.options.size)
        val recommended = lesson.options.single { it.optionId == "B" }
        assertEquals("CBTI_RECOMMENDED", recommended.role)
        assertEquals(5, recommended.termCards.size)
        assertTrue(recommended.text.contains("等有困意再回床"))
    }

    @Test
    fun lessonConceptRefsMatchCatalog() {
        val lesson = lessons.lessons.single { it.scenarioId == "S1-01" }
        val catalogScenario = catalog.scenarios.scenarios.single { it.scenarioId == "S1-01" }
        assertEquals(catalogScenario.conceptRefs, lesson.conceptRefs)
        assertEquals(catalogScenario.cbtiRecommendedOptionId, lesson.cbtiRecommendedOptionId)
    }

    @Test
    fun lessonHasSourcesAndClaims() {
        val lesson = lessons.lessons.single { it.scenarioId == "S1-01" }
        assertTrue(lesson.sources.isNotEmpty())
        assertTrue(lesson.claims.isNotEmpty())
        assertTrue(lesson.claims.all { it.reviewStatus == "DRAFT" })
    }
}
