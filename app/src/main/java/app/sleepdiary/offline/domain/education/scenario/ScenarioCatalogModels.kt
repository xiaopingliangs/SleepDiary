package app.sleepdiary.offline.domain.education.scenario

/** Static catalog for the Education v2 scenario map. No user state. */
data class ScenarioCatalog(
    val schemaVersion: String,
    val catalogVersion: String,
    val locale: String,
    val scenarioCount: Int,
    val conceptCount: Int,
    val scenarios: List<ScenarioSummary>
)

data class ScenarioSummary(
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
    val reviewStatus: String
)

/** Static concept catalog used by the scenario map and future concept pages. */
data class ConceptCatalog(
    val schemaVersion: String,
    val catalogVersion: String,
    val locale: String,
    val concepts: List<ConceptDefinition>
)

data class ConceptDefinition(
    val conceptId: String,
    val term: String,
    val plain: String,
    val scenarioIds: List<String>
)

data class ScenarioCatalogSnapshot(
    val scenarios: ScenarioCatalog,
    val concepts: ConceptCatalog
)
