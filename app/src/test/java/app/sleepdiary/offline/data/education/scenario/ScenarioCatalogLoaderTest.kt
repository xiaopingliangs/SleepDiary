package app.sleepdiary.offline.data.education.scenario

import app.sleepdiary.offline.domain.education.scenario.ScenarioCatalogValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScenarioCatalogLoaderTest {
    private val snapshot = ScenarioCatalogLoader.fromAssets(RuntimeEnvironment.getApplication().assets)

    @Test
    fun packagedCatalogIsStructurallyValid() {
        ScenarioCatalogValidator.requireValid(snapshot)
    }

    @Test
    fun catalogContains43ScenariosAnd28Concepts() {
        assertEquals(43, snapshot.scenarios.scenarios.size)
        assertEquals(43, snapshot.scenarios.scenarioCount)
        assertEquals(28, snapshot.concepts.concepts.size)
        assertEquals(28, snapshot.scenarios.conceptCount)
    }

    @Test
    fun goldScenarioUsesActualCbtiRecommendation() {
        val scenario = snapshot.scenarios.scenarios.first { it.scenarioId == "S1-01" }
        assertEquals("B", scenario.cbtiRecommendedOptionId)
        assertTrue("C07" in scenario.conceptRefs)
        assertTrue("C08" in scenario.conceptRefs)
        assertTrue("C06" in scenario.conceptRefs)
    }

    @Test
    fun sleepDiaryHabitScenariosCoverRecordHabitConcept() {
        val habit = snapshot.concepts.concepts.first { it.conceptId == "C27" }
        assertTrue("S0-05" in habit.scenarioIds)
        assertTrue("S0-06" in habit.scenarioIds)
        assertTrue("S0-08" in habit.scenarioIds)
    }

    @Test
    fun familySupportScenarioCoversSocialSupportConcept() {
        val support = snapshot.concepts.concepts.first { it.conceptId == "C28" }
        assertEquals(listOf("S5-04"), support.scenarioIds)
    }

    @Test
    fun allEightCbtiDomainsAreCovered() {
        val covered = snapshot.scenarios.scenarios.flatMap { it.cbtiDomains }.toSet()
        assertEquals(
            setOf("D-ASSESS", "D-REG", "D-MAINT", "D-BEHAV", "D-COG", "D-RELAX", "D-SAFE", "D-MAINTAIN"),
            covered
        )
    }

    @Test
    fun noScenarioIsMarkedPublishedInDraftCatalog() {
        assertTrue(snapshot.scenarios.scenarios.all { "PUBLISHED" !in it.reviewStatus })
    }
}
