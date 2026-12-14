package app.sleepdiary.offline.data.education.scenario

import android.content.res.AssetManager
import app.sleepdiary.offline.domain.education.scenario.ScenarioClaim
import app.sleepdiary.offline.domain.education.scenario.ScenarioComparisonRow
import app.sleepdiary.offline.domain.education.scenario.ScenarioLesson
import app.sleepdiary.offline.domain.education.scenario.ScenarioLessonCatalog
import app.sleepdiary.offline.domain.education.scenario.ScenarioOption
import app.sleepdiary.offline.domain.education.scenario.ScenarioSourceRef
import app.sleepdiary.offline.domain.education.scenario.ScenarioTermCard
import org.json.JSONArray
import org.json.JSONObject

/** Loads packaged full lessons. Draft lessons may be a subset of the scenario catalog. */
object ScenarioLessonLoader {
    const val LESSON_PATH = "education_v2/scenario_lessons_2_0.json"

    fun fromAssets(assets: AssetManager): ScenarioLessonCatalog {
        val text = assets.open(LESSON_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(text)
    }

    fun parse(json: String): ScenarioLessonCatalog {
        val root = JSONObject(json)
        val lessonsJson = root.getJSONArray("lessons")
        val lessons = ArrayList<ScenarioLesson>(lessonsJson.length())
        for (i in 0 until lessonsJson.length()) {
            val item = lessonsJson.getJSONObject(i)
            lessons += ScenarioLesson(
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
                reviewStatus = item.getString("reviewStatus"),
                scene = item.getString("scene"),
                decisionPrompt = item.getString("decisionPrompt"),
                options = item.getJSONArray("options").let { options ->
                    ArrayList<ScenarioOption>(options.length()).apply {
                        for (j in 0 until options.length()) {
                            val option = options.getJSONObject(j)
                            add(ScenarioOption(
                                optionId = option.getString("optionId"),
                                text = option.getString("text"),
                                role = option.getString("role"),
                                validation = option.nullableString("validation"),
                                shortTerm = option.getString("shortTerm"),
                                longTerm = option.getString("longTerm"),
                                termCards = option.getJSONArray("termCards").let { cards ->
                                    ArrayList<ScenarioTermCard>(cards.length()).apply {
                                        for (k in 0 until cards.length()) {
                                            val card = cards.getJSONObject(k)
                                            add(ScenarioTermCard(
                                                conceptId = card.getString("conceptId"),
                                                term = card.getString("term"),
                                                plain = card.getString("plain"),
                                                why = card.getString("why"),
                                                boundary = card.nullableString("boundary")
                                            ))
                                        }
                                    }
                                },
                                boundary = option.nullableString("boundary"),
                                safetyNote = option.nullableString("safetyNote")
                            ))
                        }
                    }
                },
                comparison = item.getJSONArray("comparison").let { rows ->
                    ArrayList<ScenarioComparisonRow>(rows.length()).apply {
                        for (j in 0 until rows.length()) {
                            val row = rows.getJSONObject(j)
                            add(ScenarioComparisonRow(
                                optionId = row.getString("optionId"),
                                shortTerm = row.getString("shortTerm"),
                                longTerm = row.getString("longTerm")
                            ))
                        }
                    }
                },
                reflectionPrompt = item.nullableString("reflectionPrompt"),
                takeaway = item.getString("takeaway"),
                diaryBridge = item.getString("diaryBridge"),
                sources = item.getJSONArray("sources").let { refs ->
                    ArrayList<ScenarioSourceRef>(refs.length()).apply {
                        for (j in 0 until refs.length()) {
                            val ref = refs.getJSONObject(j)
                            add(ScenarioSourceRef(
                                sourceId = ref.getString("sourceId"),
                                locator = ref.getString("locator")
                            ))
                        }
                    }
                },
                claims = item.getJSONArray("claims").let { claims ->
                    ArrayList<ScenarioClaim>(claims.length()).apply {
                        for (j in 0 until claims.length()) {
                            val claim = claims.getJSONObject(j)
                            add(ScenarioClaim(
                                claimId = claim.getString("claimId"),
                                claimText = claim.getString("claimText"),
                                sourceId = claim.getString("sourceId"),
                                locator = claim.getString("locator"),
                                reviewStatus = claim.getString("reviewStatus")
                            ))
                        }
                    }
                }
            )
        }
        return ScenarioLessonCatalog(
            schemaVersion = root.getString("schemaVersion"),
            contentVersionId = root.getString("contentVersionId"),
            locale = root.getString("locale"),
            lessons = lessons
        )
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    private fun JSONArray.toStringList(): List<String> {
        val out = ArrayList<String>(length())
        for (i in 0 until length()) out += getString(i)
        return out
    }
}
