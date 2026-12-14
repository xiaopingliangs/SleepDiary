package app.sleepdiary.offline.domain.education.scenario

/** Full lesson content for the scenario reader. Static; no user state. */
data class ScenarioLessonCatalog(
    val schemaVersion: String,
    val contentVersionId: String,
    val locale: String,
    val lessons: List<ScenarioLesson>
)

data class ScenarioLesson(
    val scenarioId: String,
    val moduleId: String,
    val title: String,
    val objective: String,
    val estimatedMinutes: Double,
    val learningType: String,
    val interactionPattern: String,
    val cbtiDomains: List<String>,
    val conceptRefs: List<String>,
    val cbtiRecommendedOptionId: String,
    val boundaryNotice: String,
    val reviewStatus: String,
    val scene: String,
    val decisionPrompt: String,
    val options: List<ScenarioOption>,
    val comparison: List<ScenarioComparisonRow>,
    val reflectionPrompt: String?,
    val takeaway: String,
    val diaryBridge: String,
    val sources: List<ScenarioSourceRef>,
    val claims: List<ScenarioClaim>
)

data class ScenarioOption(
    val optionId: String,
    val text: String,
    val role: String,
    val validation: String?,
    val shortTerm: String,
    val longTerm: String,
    val termCards: List<ScenarioTermCard>,
    val boundary: String?,
    val safetyNote: String?
)

data class ScenarioTermCard(
    val conceptId: String,
    val term: String,
    val plain: String,
    val why: String,
    val boundary: String?
)

data class ScenarioComparisonRow(
    val optionId: String,
    val shortTerm: String,
    val longTerm: String
)

data class ScenarioSourceRef(
    val sourceId: String,
    val locator: String
)

data class ScenarioClaim(
    val claimId: String,
    val claimText: String,
    val sourceId: String,
    val locator: String,
    val reviewStatus: String
)
