package app.sleepdiary.offline.ui.publicnav

import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContextualEducationPreferenceTest {
    private val context = RuntimeEnvironment.getApplication()
    private val topic = "TOPIC-BAD-NIGHT"
    private val at = Instant.parse("2026-11-09T00:00:00Z")

    private fun preference() = ContextualEducationPreference(context)

    @Before
    fun clearLocalPreference() {
        context.getSharedPreferences("public_education_matching", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun globalSwitchDefaultsOnAndCanBeTurnedOffAndOn() {
        val preference = preference()

        assertTrue(preference.isEnabled())
        preference.setEnabled(false)
        assertFalse(preference.isEnabled())
        preference.setEnabled(true)
        assertTrue(preference.isEnabled())
    }

    @Test
    fun dismissalIsScopedToTheTopic() {
        val preference = preference()

        preference.dismiss(topic, at)

        assertTrue(preference.isDismissed(topic, at))
        assertFalse(preference.isDismissed("TOPIC-OTHER", at))
    }

    @Test
    fun dismissalExpiresAfterSevenDays() {
        val preference = preference()
        preference.dismiss(topic, at)

        assertTrue(preference.isDismissed(topic, at.plus(Duration.ofDays(6).plusHours(23))))
        assertFalse(preference.isDismissed(topic, at.plus(Duration.ofDays(7))))
        assertFalse(preference.isDismissed(topic, at.plus(Duration.ofDays(30))))
    }

    @Test
    fun clearingDismissalMakesTopicEligibleAgain() {
        val preference = preference()
        preference.dismiss(topic, at)

        preference.clearDismissal(topic)

        assertFalse(preference.isDismissed(topic, at))
    }

    @Test
    fun clockMovingBackwardDoesNotMakeTopicEligibleAgain() {
        val preference = preference()
        preference.dismiss(topic, at)

        assertTrue(preference.isDismissed(topic, at.minus(Duration.ofDays(1))))
    }

    @Test
    fun blankTopicIdIsRejected() {
        val preference = preference()

        assertThrows(IllegalArgumentException::class.java) { preference.dismiss(" ", at) }
        assertThrows(IllegalArgumentException::class.java) { preference.isDismissed(" ", at) }
        assertThrows(IllegalArgumentException::class.java) { preference.clearDismissal(" ") }
    }
}
