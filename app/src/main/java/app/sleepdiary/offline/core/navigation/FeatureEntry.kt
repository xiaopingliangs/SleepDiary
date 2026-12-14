package app.sleepdiary.offline.core.navigation

import app.sleepdiary.offline.core.capability.Capability
import app.sleepdiary.offline.core.capability.CapabilityRegistry

/** Shell-rendered feature entry. Features do not mutate global navigation. */
data class FeatureEntry(
    val id: String,
    val route: String,
    val label: String,
    val capability: Capability,
    val enabled: Boolean
)

object FeatureCatalog {
    fun publicEntries(capabilities: CapabilityRegistry): List<FeatureEntry> = listOf(
        FeatureEntry("today", "today", "今日", Capability.DIARY, capabilities.isEnabled(Capability.DIARY)),
        FeatureEntry("history", "sleep", "历史", Capability.DIARY, capabilities.isEnabled(Capability.DIARY)),
        FeatureEntry("learn", "education", "学习", Capability.EDUCATION, capabilities.isEnabled(Capability.EDUCATION)),
        FeatureEntry("me", "me", "我的", Capability.EXPORT, capabilities.isEnabled(Capability.EXPORT))
    )
}
