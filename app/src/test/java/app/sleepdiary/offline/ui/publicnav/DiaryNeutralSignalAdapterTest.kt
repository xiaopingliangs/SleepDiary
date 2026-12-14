package app.sleepdiary.offline.ui.publicnav

import app.sleepdiary.offline.diary
import app.sleepdiary.offline.domain.link.CognitiveLinkVersions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

class DiaryNeutralSignalAdapterTest {
    private val reference = LocalDate.parse("2026-11-09")

    private fun longEntry(date: LocalDate, id: String = UUID.randomUUID().toString()) =
        diary(date.toString(), id)

    private fun shortEntry(date: LocalDate, id: String = UUID.randomUUID().toString()) =
        diary(date.toString(), id).copy(
            bedEnteredAtLocal = date.minusDays(1).toString() + "T23:30:00",
            trySleepAtLocal = date.toString() + "T00:00:00",
            finalAwakeningAtLocal = date.toString() + "T04:00:00",
            outOfBedAtLocal = date.toString() + "T07:00:00",
            sleepOnsetLatencyMin = 30,
            wakeAfterSleepOnsetMin = 30
        )

    @Test
    fun onlySevenLocalDaysAndValidRowsAreCounted() {
        val entries = listOf(
            longEntry(reference.minusDays(7)),
            longEntry(reference.minusDays(6)),
            longEntry(reference.minusDays(4)),
            longEntry(reference.minusDays(3)).copy(sleepDate = "not-a-date"),
            shortEntry(reference.minusDays(1)),
            longEntry(reference.plusDays(1))
        )

        val signal = DiaryNeutralSignalAdapter.build(reference, entries)

        assertEquals(reference, signal.referenceDate)
        assertEquals(reference.minusDays(6), signal.windowStart)
        assertEquals(reference, signal.windowEnd)
        assertEquals(3, signal.validDiaryDayCount)
        assertEquals(1, signal.shortSleepDayCount)
        assertEquals(0, signal.lowQualityDayCount)
        assertEquals(reference.minusDays(1), signal.mostRecentShortSleepDate)
        assertEquals(180, signal.mostRecentShortSleepMinutes)
        assertEquals(CognitiveLinkVersions.DIARY_SIGNAL, signal.contractVersion)
    }

    @Test
    fun lowQualityDaysAreCountedFromSubjectiveRating() {
        val low = longEntry(reference.minusDays(3)).copy(sleepQuality = 2)
        val lower = longEntry(reference.minusDays(2)).copy(sleepQuality = 1)
        val good = longEntry(reference.minusDays(1)).copy(sleepQuality = 5)

        val signal = DiaryNeutralSignalAdapter.build(reference, listOf(low, lower, good))

        assertEquals(3, signal.validDiaryDayCount)
        assertEquals(2, signal.lowQualityDayCount)
        assertEquals(reference.minusDays(2), signal.mostRecentLowQualityDate)
        assertEquals(1, signal.mostRecentLowQualityScore)
        assertEquals(340, signal.mostRecentLowQualityMinutes)
    }

    @Test
    fun invalidChronologyIsSkippedWithoutChangingRows() {
        val valid = longEntry(reference.minusDays(1))
        val invalid = shortEntry(reference).copy(
            outOfBedAtLocal = reference.minusDays(1).toString() + "T07:00:00"
        )
        val entries = listOf(valid, invalid)

        val signal = DiaryNeutralSignalAdapter.build(reference, entries)

        assertEquals(1, signal.validDiaryDayCount)
        assertEquals(0, signal.shortSleepDayCount)
        assertEquals(entries, listOf(valid, invalid))
    }

    @Test
    fun duplicateDateUsesLatestUpdatedEntryDeterministically() {
        val date = reference.minusDays(1)
        val oldId = UUID.nameUUIDFromBytes("old".toByteArray()).toString()
        val newId = UUID.nameUUIDFromBytes("new".toByteArray()).toString()
        val oldLong = longEntry(date, oldId).copy(updatedAtUtc = "2026-11-08T00:00:00Z")
        val newShort = shortEntry(date, newId).copy(
            updatedAtUtc = "2026-11-09T00:00:00Z",
            sleepQuality = 2
        )

        val signal = DiaryNeutralSignalAdapter.build(reference, listOf(oldLong, newShort))

        assertEquals(1, signal.validDiaryDayCount)
        assertEquals(1, signal.shortSleepDayCount)
        assertEquals(1, signal.lowQualityDayCount)
        assertEquals(newId, signal.mostRecentShortSleepEntryId)
        assertEquals(newId, signal.mostRecentLowQualityEntryId)
    }

    @Test
    fun sixtyDaysOfDataOnlyContributeTheSevenDayWindow() {
        val entries = (0 until 60).map { longEntry(reference.minusDays(it.toLong())) }

        val signal = DiaryNeutralSignalAdapter.build(reference, entries)

        assertEquals(7, signal.validDiaryDayCount)
        assertEquals(0, signal.shortSleepDayCount)
        assertEquals(0, signal.lowQualityDayCount)
        assertEquals(60, entries.size)
    }

    @Test
    fun emptyDiaryProducesEmptySignal() {
        val signal = DiaryNeutralSignalAdapter.build(reference, emptyList())

        assertEquals(0, signal.validDiaryDayCount)
        assertEquals(0, signal.shortSleepDayCount)
        assertEquals(0, signal.lowQualityDayCount)
        assertNull(signal.mostRecentShortSleepEntryId)
        assertNull(signal.mostRecentShortSleepDate)
        assertNull(signal.mostRecentShortSleepMinutes)
    }
}
