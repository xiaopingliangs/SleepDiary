package app.sleepdiary.offline.domain.education.scenario

/**
 * Structural validator for the packaged scenario/concept catalog.
 * It does not review medical claims; it only protects content wiring and coverage.
 */
object ScenarioCatalogValidator {
    private val allowedLearningTypes = setOf(
        "ORIENTATION", "MEASUREMENT", "BEHAVIOR", "COGNITION", "MIXED", "SAFETY", "REFLECTION"
    )
    private val allowedInteractionPatterns = setOf(
        "SCENARIO_CHOICE", "BELIEF_TEST", "DIARY_BRIDGE", "SAFETY_SCENARIO", "REFLECTION"
    )
    private val allowedDomains = setOf(
        "D-ASSESS", "D-REG", "D-MAINT", "D-BEHAV", "D-COG", "D-RELAX", "D-SAFE", "D-MAINTAIN"
    )
    private val allowedBoundaryNotices = setOf(
        "GENERAL_EDUCATION", "SAFETY_CONTEXT", "SELF_REFLECTION"
    )
    private val allowedModules = setOf("M0", "M1", "M2", "M3", "M4", "M5", "M6")

    fun validate(snapshot: ScenarioCatalogSnapshot): List<String> {
        val errors = mutableListOf<String>()
        val scenarios = snapshot.scenarios
        val concepts = snapshot.concepts

        if (scenarios.schemaVersion.isBlank()) errors += "scenario schemaVersion is blank"
        if (scenarios.catalogVersion.isBlank()) errors += "scenario catalogVersion is blank"
        if (scenarios.locale.isBlank()) errors += "scenario locale is blank"
        if (concepts.schemaVersion.isBlank()) errors += "concept schemaVersion is blank"
        if (concepts.catalogVersion.isBlank()) errors += "concept catalogVersion is blank"
        if (concepts.locale.isBlank()) errors += "concept locale is blank"

        if (scenarios.scenarioCount != scenarios.scenarios.size) {
            errors += "scenarioCount ${scenarios.scenarioCount} != actual ${scenarios.scenarios.size}"
        }
        if (scenarios.conceptCount != concepts.concepts.size) {
            errors += "conceptCount ${scenarios.conceptCount} != actual ${concepts.concepts.size}"
        }

        val scenarioIds = scenarios.scenarios.map { it.scenarioId }
        scenarioIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            errors += "duplicate scenarioId: $it"
        }
        val conceptIds = concepts.concepts.map { it.conceptId }
        conceptIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            errors += "duplicate conceptId: $it"
        }
        val conceptIdSet = conceptIds.toSet()

        val coveredDomains = mutableSetOf<String>()
        val coveredModules = mutableSetOf<String>()

        scenarios.scenarios.forEach { scenario ->
            val prefix = scenario.scenarioId.ifBlank { "<blank scenario>" }
            if (scenario.scenarioId.isBlank()) errors += "blank scenarioId"
            if (scenario.title.isBlank()) errors += "$prefix: blank title"
            if (scenario.objective.isBlank()) errors += "$prefix: blank objective"
            if (scenario.estimatedMinutes !in 2.0..3.0) {
                errors += "$prefix: estimatedMinutes ${scenario.estimatedMinutes} not in 2..3"
            }
            if (scenario.learningType !in allowedLearningTypes) {
                errors += "$prefix: unsupported learningType ${scenario.learningType}"
            }
            if (scenario.interactionPattern !in allowedInteractionPatterns) {
                errors += "$prefix: unsupported interactionPattern ${scenario.interactionPattern}"
            }
            if (scenario.boundaryNotice !in allowedBoundaryNotices) {
                errors += "$prefix: unsupported boundaryNotice ${scenario.boundaryNotice}"
            }
            if (scenario.reviewStatus.isBlank()) errors += "$prefix: blank reviewStatus"
            if (scenario.cbtiRecommendedOptionId.isBlank()) {
                errors += "$prefix: blank cbtiRecommendedOptionId"
            }
            if (scenario.cbtiDomains.isEmpty()) errors += "$prefix: no cbtiDomains"
            scenario.cbtiDomains.forEach { domain ->
                if (domain !in allowedDomains) errors += "$prefix: unsupported domain $domain"
                coveredDomains += domain
            }
            if (scenario.moduleId !in allowedModules) {
                errors += "$prefix: unsupported moduleId ${scenario.moduleId}"
            } else {
                coveredModules += scenario.moduleId
            }

            if (scenario.conceptRefs.size !in 2..6) {
                errors += "$prefix: conceptRefs must be 2..6 (actual ${scenario.conceptRefs.size})"
            }
            scenario.conceptRefs.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
                errors += "$prefix: duplicate conceptRef $it"
            }
            scenario.conceptRefs.forEach { conceptId ->
                if (conceptId !in conceptIdSet) errors += "$prefix: unknown conceptRef $conceptId"
            }
        }

        concepts.concepts.forEach { concept ->
            if (concept.conceptId.isBlank()) errors += "blank conceptId"
            if (concept.term.isBlank()) errors += "${concept.conceptId}: blank term"
            if (concept.plain.isBlank()) errors += "${concept.conceptId}: blank plain"
            if (concept.scenarioIds.isEmpty()) errors += "${concept.conceptId}: no scenario coverage"
            concept.scenarioIds.forEach { scenarioId ->
                if (scenarioId !in scenarioIds) {
                    errors += "${concept.conceptId}: unknown scenario $scenarioId"
                }
            }
        }

        val requiredDomains = setOf(
            "D-ASSESS", "D-REG", "D-MAINT", "D-BEHAV", "D-COG", "D-RELAX", "D-SAFE", "D-MAINTAIN"
        )
        (requiredDomains - coveredDomains).forEach { errors += "domain not covered: $it" }
        (allowedModules - coveredModules).forEach { errors += "module not covered: $it" }

        return errors
    }

    fun requireValid(snapshot: ScenarioCatalogSnapshot) {
        val errors = validate(snapshot)
        require(errors.isEmpty()) {
            "Scenario catalog validation failed:\n" + errors.joinToString("\n")
        }
    }
}
