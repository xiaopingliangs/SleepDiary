package app.sleepdiary.offline.ui.publicnav

import android.content.Context
import java.time.Duration
import java.time.Instant

/**
 * User-controlled local preference; intentionally excluded from Room and backups.
 *
 * The existing boolean switch remains the global opt-out. Topic dismissals are a
 * separate local timestamp map with a seven-day cooldown.
 */
class ContextualEducationPreference(context: Context) {
    private val preferences = context.getSharedPreferences("public_education_matching", Context.MODE_PRIVATE)

    fun isEnabled(): Boolean = preferences.getBoolean(KEY_ENABLED, true)

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun dismiss(topicId: String, at: Instant = Instant.now()) {
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        preferences.edit().putLong(dismissedKey(topicId), at.toEpochMilli()).apply()
    }

    fun isDismissed(
        topicId: String,
        at: Instant = Instant.now(),
        cooldown: Duration = DEFAULT_DISMISSAL_COOLDOWN
    ): Boolean {
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        require(!cooldown.isNegative && !cooldown.isZero) { "cooldown must be positive" }
        val dismissedAt = preferences.getLong(dismissedKey(topicId), NO_DISMISSAL)
        if (dismissedAt == NO_DISMISSAL) return false
        val elapsedMillis = at.toEpochMilli() - dismissedAt
        return elapsedMillis < cooldown.toMillis()
    }

    fun clearDismissal(topicId: String) {
        require(topicId.isNotBlank()) { "topicId must not be blank" }
        preferences.edit().remove(dismissedKey(topicId)).apply()
    }

    private fun dismissedKey(topicId: String) = KEY_DISMISSED_PREFIX + topicId

    companion object {
        val DEFAULT_DISMISSAL_COOLDOWN: Duration = Duration.ofDays(7)

        private const val KEY_ENABLED = "enabled"
        private const val KEY_DISMISSED_PREFIX = "dismissed_at_"
        private const val NO_DISMISSAL = Long.MIN_VALUE
    }
}
