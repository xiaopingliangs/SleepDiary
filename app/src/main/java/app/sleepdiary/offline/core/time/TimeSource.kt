package app.sleepdiary.offline.core.time

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Injectable time boundary; features must not call LocalDate.now() directly. */
interface TimeSource {
    fun nowUtc(): Instant
    fun today(): LocalDate
    fun zoneId(): ZoneId
}

class SystemTimeSource(
    private val clock: Clock = Clock.systemUTC(),
    private val zone: ZoneId = ZoneId.systemDefault()
) : TimeSource {
    override fun nowUtc(): Instant = Instant.now(clock)
    override fun today(): LocalDate = LocalDate.now(clock.withZone(zone))
    override fun zoneId(): ZoneId = zone
}
