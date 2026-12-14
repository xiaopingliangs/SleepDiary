package app.sleepdiary.offline.data.education.scenario

import android.content.res.AssetManager
import app.sleepdiary.offline.domain.education.scenario.ConceptCatalog
import app.sleepdiary.offline.domain.education.scenario.ConceptDefinition
import app.sleepdiary.offline.domain.education.scenario.ScenarioCatalog
import app.sleepdiary.offline.domain.education.scenario.ScenarioCatalogSnapshot
import app.sleepdiary.offline.domain.education.scenario.ScenarioSummary
import org.json.JSONObject

/** Loads the packaged Education v2 catalog. The catalog is static; no user state. */
object ScenarioCatalogLoader {
    const val SCENARIO_PATH = "education_v2/scenario_catalog_2_0.json"
    const val CONCEPT_PATH = "education_v2/concept_catalog_2_0.json"

    fun fromAssets(assets: AssetManager): ScenarioCatalogSnapshot {
        val scenarioText = assets.open(SCENARIO_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val conceptText = assets.open(CONCEPT_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(scenarioText, conceptText)
    }

    fun parse(scenarioJson: String, conceptJson: String): ScenarioCatalogSnapshot {
        val scenarioRoot = JSONObject(scenarioJson)
        val scenarioArray = scenarioRoot.getJSONArray("scenarios")
        val scenarios = ArrayList<ScenarioSummary>(scenarioArray.length())
        for (i in 0 until scenarioArray.length()) {
            val item = scenarioArray.getJSONObject(i)
            scenarios += ScenarioSummary(
                scenarioId = item.getString("scenarioId"),
                moduleId = item.getString("moduleId"),
                title = item.getString("title"),
                objective = item.getString("objective"),
                estimatedMinutes = item.getDouble("estimatedMinutes"),
                learningType = item.getString("learningType"),
                interactionPattern = item.getString("interactionPattern"),
                cbtiDomains = item.getJSONArray("cbtiDomains").toStringList(),
                conceptRefs = item.getJSONArray("conceptRefs").toStringList(),
                cbtiRecommendedOptionId = item.getString("cbtiRecommendedOptionId"),
                boundaryNotice = item.getString("boundaryNotice"),
                reviewStatus = item.getString("reviewStatus")
            )
        }

        val conceptRoot = JSONObject(conceptJson)
        val conceptArray = conceptRoot.getJSONArray("concepts")
        val concepts = ArrayList<ConceptDefinition>(conceptArray.length())
        for (i in 0 until conceptArray.length()) {
            val item = conceptArray.getJSONObject(i)
            concepts += ConceptDefinition(
                conceptId = item.getString("conceptId"),
                term = item.getString("term"),
                plain = item.getString("plain"),
                scenarioIds = item.getJSONArray("scenarioIds").toStringList()
            )
        }

        return ScenarioCatalogSnapshot(
            scenarios = ScenarioCatalog(
                schemaVersion = scenarioRoot.getString("schemaVersion"),
                catalogVersion = scenarioRoot.getString("catalogVersion"),
                locale = scenarioRoot.getString("locale"),
                scenarioCount = scenarioRoot.getInt("scenarioCount"),
                conceptCount = scenarioRoot.getInt("conceptCount"),
                scenarios = scenarios
            ),
            concepts = ConceptCatalog(
                schemaVersion = conceptRoot.getString("schemaVersion"),
                catalogVersion = conceptRoot.getString("catalogVersion"),
                locale = conceptRoot.getString("locale"),
                concepts = concepts
            )
        )
    }

    private fun org.json.JSONArray.toStringList(): List<String> {
        val out = ArrayList<String>(length())
        for (i in 0 until length()) out += getString(i)
        return out
    }
}
