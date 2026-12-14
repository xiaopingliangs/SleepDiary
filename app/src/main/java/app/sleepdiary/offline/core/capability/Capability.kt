package app.sleepdiary.offline.core.capability

/** Local, static capability switches. No remote feature flags. */
enum class Capability {
    DIARY,
    EDUCATION,
    BOUNDARY,
    EXPORT,
    TREATMENT,
    CLINICIAN_SYNC,
    WEARABLE_IMPORT,
    REMINDERS
}

class CapabilityRegistry(private val enabled: Set<Capability>) {
    fun isEnabled(capability: Capability): Boolean = capability in enabled

    fun enabled(): Set<Capability> = enabled.toSet()

    companion object {
        /** Public education/diary edition: treatment and integrations stay disabled. */
        fun publicEdition(): CapabilityRegistry = CapabilityRegistry(
            setOf(Capability.DIARY, Capability.EDUCATION, Capability.BOUNDARY, Capability.EXPORT)
        )
    }
}
