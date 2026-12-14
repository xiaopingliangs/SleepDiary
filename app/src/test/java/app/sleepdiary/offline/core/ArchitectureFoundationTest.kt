package app.sleepdiary.offline.core

import app.sleepdiary.offline.core.capability.Capability
import app.sleepdiary.offline.core.capability.CapabilityRegistry
import app.sleepdiary.offline.core.contracts.DisabledTreatmentPort
import app.sleepdiary.offline.core.navigation.FeatureCatalog
import app.sleepdiary.offline.core.time.SystemTimeSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class ArchitectureFoundationTest {
    @Test
    fun publicEditionKeepsTreatmentAndIntegrationsDisabled() {
        val registry = CapabilityRegistry.publicEdition()
        assertTrue(registry.isEnabled(Capability.DIARY))
        assertTrue(registry.isEnabled(Capability.EDUCATION))
        assertTrue(registry.isEnabled(Capability.BOUNDARY))
        assertTrue(registry.isEnabled(Capability.EXPORT))
        assertFalse(registry.isEnabled(Capability.TREATMENT))
        assertFalse(registry.isEnabled(Capability.CLINICIAN_SYNC))
        assertFalse(registry.isEnabled(Capability.WEARABLE_IMPORT))
        assertFalse(registry.isEnabled(Capability.REMINDERS))
    }

    @Test
    fun shellEntriesAreFourAndLearnUsesEducationRoute() {
        val entries = FeatureCatalog.publicEntries(CapabilityRegistry.publicEdition())
        assertEquals(listOf("today", "history", "learn", "me"), entries.map { it.id })
        assertEquals("education", entries.single { it.id == "learn" }.route)
        assertTrue(entries.all { it.enabled })
    }

    @Test
    fun treatmentPortIsExplicitlyDisabled() {
        val availability = DisabledTreatmentPort().availability()
        assertFalse(availability.enabled)
        assertTrue(availability.reason.contains("NONE"))
    }

    @Test
    fun timeSourceIsInjectable() {
        val clock = Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"), ZoneOffset.UTC)
        val source = SystemTimeSource(clock, ZoneId.of("Asia/Shanghai"))
        assertEquals(Instant.parse("2026-11-19T10:00:00Z"), source.nowUtc())
        assertEquals(LocalDate.of(2026, 11, 19), source.today())
        assertEquals(ZoneId.of("Asia/Shanghai"), source.zoneId())
    }
}
