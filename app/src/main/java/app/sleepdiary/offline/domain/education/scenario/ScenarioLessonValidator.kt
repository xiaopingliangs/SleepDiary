package app.sleepdiary.offline.domain.education.scenario

/** Structural validator for full scenario lessons. Medical review remains separate. */
object ScenarioLessonValidator {
    private val allowedRoles = setOf("COMMON", "PARTIAL", "CBTI_RECOMMENDED", "SAFETY_RISK")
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

    fun validate(catalog: ScenarioLessonCatalog, concepts: ConceptCatalog): List<String> {
        val errors = mutableListOf<String>()
        if (catalog.schemaVersion.isBlank()) errors += "lesson schemaVersion is blank"
        if (catalog.contentVersionId.isBlank()) errors += "lesson contentVersionId is blank"
        if (catalog.locale.isBlank()) errors += "lesson locale is blank"
        if (catalog.lessons.isEmpty()) errors += "lesson catalog is empty"

        val conceptIds = concepts.concepts.map { it.conceptId }.toSet()
        val lessonIds = catalog.lessons.map { it.scenarioId }
        lessonIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            errors += "duplicate lesson scenarioId: $it"
        }

        catalog.lessons.forEach { lesson ->
            val prefix = lesson.scenarioId.ifBlank { "<blank lesson>" }
            if (lesson.scenarioId.isBlank()) errors += "blank lesson scenarioId"
            if (lesson.title.isBlank()) errors += "$prefix: blank title"
            if (lesson.objective.isBlank()) errors += "$prefix: blank objective"
            if (lesson.scene.isBlank()) errors += "$prefix: blank scene"
            if (lesson.decisionPrompt.isBlank()) errors += "$prefix: blank decisionPrompt"
            if (lesson.takeaway.isBlank()) errors += "$prefix: blank takeaway"
            if (lesson.diaryBridge.isBlank()) errors += "$prefix: blank diaryBridge"
            if (lesson.estimatedMinutes !in 2.0..3.0) {
                errors += "$prefix: estimatedMinutes ${lesson.estimatedMinutes} not in 2..3"
            }
            if (lesson.learningType !in allowedLearningTypes) {
                errors += "$prefix: unsupported learningType ${lesson.learningType}"
            }
            if (lesson.interactionPattern !in allowedInteractionPatterns) {
                errors += "$prefix: unsupported interactionPattern ${lesson.interactionPattern}"
            }
            if (lesson.boundaryNotice !in allowedBoundaryNotices) {
                errors += "$prefix: unsupported boundaryNotice ${lesson.boundaryNotice}"
            }
            if (lesson.reviewStatus.isBlank()) errors += "$prefix: blank reviewStatus"
            if (lesson.cbtiDomains.isEmpty()) errors += "$prefix: no cbtiDomains"
            lesson.cbtiDomains.forEach { domain ->
                if (domain !in allowedDomains) errors += "$prefix: unsupported domain $domain"
            }
            if (lesson.conceptRefs.size !in 2..6) {
                errors += "$prefix: conceptRefs must be 2..6 (actual ${lesson.conceptRefs.size})"
            }
            lesson.conceptRefs.forEach { conceptId ->
                if (conceptId !in conceptIds) errors += "$prefix: unknown conceptRef $conceptId"
            }
            if (lesson.options.size !in 2..3) {
                errors += "$prefix: options must be 2..3 (actual ${lesson.options.size})"
            }
            val optionIds = lesson.options.map { it.optionId }
            optionIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
                errors += "$prefix: duplicate optionId $it"
            }
            val recommended = lesson.options.firstOrNull { it.optionId == lesson.cbtiRecommendedOptionId }
            if (recommended == null) {
                errors += "$prefix: cbtiRecommendedOptionId ${lesson.cbtiRecommendedOptionId} not found"
            } else if (recommended.role != "CBTI_RECOMMENDED") {
                errors += "$prefix: recommended option ${recommended.optionId} role is ${recommended.role}"
            }
            lesson.options.forEach { option ->
                val optionPrefix = "$prefix/${option.optionId}"
                if (option.optionId.isBlank()) errors += "$prefix: blank optionId"
                if (option.text.isBlank()) errors += "$optionPrefix: blank text"
                if (option.role !in allowedRoles) errors += "$optionPrefix: unsupported role ${option.role}"
                if (option.shortTerm.isBlank()) errors += "$optionPrefix: blank shortTerm"
                if (option.longTerm.isBlank()) errors += "$optionPrefix: blank longTerm"
                if (option.role == "CBTI_RECOMMENDED" && option.termCards.size < 2) {
                    errors += "$optionPrefix: CBT-I option needs at least 2 term cards"
                }
                option.termCards.forEach { card ->
                    if (card.conceptId !in lesson.conceptRefs) {
                        errors += "$optionPrefix: term card concept ${card.conceptId} not in conceptRefs"
                    }
                    if (card.term.isBlank() || card.plain.isBlank() || card.why.isBlank()) {
                        errors += "$optionPrefix: blank term card field for ${card.conceptId}"
                    }
                }
                if (lesson.boundaryNotice == "SAFETY_CONTEXT" && option.role == "SAFETY_RISK" &&
                    option.safetyNote.isNullOrBlank()
                ) {
                    errors += "$optionPrefix: safety risk option needs safetyNote"
                }
            }
            val comparisonIds = lesson.comparison.map { it.optionId }.toSet()
            if (comparisonIds != optionIds.toSet()) {
                errors += "$prefix: comparison does not cover every option exactly"
            }
            if (lesson.sources.isEmpty()) errors += "$prefix: no sources"
            lesson.sources.forEach { source ->
                if (source.sourceId.isBlank() || source.locator.isBlank()) {
                    errors += "$prefix: blank source ref"
                }
            }
            if (lesson.claims.isEmpty()) errors += "$prefix: no claims"
            lesson.claims.forEach { claim ->
                if (claim.claimId.isBlank() || claim.claimText.isBlank() ||
                    claim.sourceId.isBlank() || claim.locator.isBlank()
                ) {
                    errors += "$prefix: blank claim field"
                }
            }
        }
        return errors
    }

    fun requireValid(catalog: ScenarioLessonCatalog, concepts: ConceptCatalog) {
        val errors = validate(catalog, concepts)
        require(errors.isEmpty()) {
            "Scenario lesson validation failed:\n" + errors.joinToString("\n")
        }
    }
}
