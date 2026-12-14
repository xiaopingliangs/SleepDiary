package app.sleepdiary.offline.core.audit

/**
 * Append-only local audit event. No upload, no analytics.
 * Persistence will be added with the treatment/audit phase.
 */
data class AuditEvent(
    val id: String,
    val atUtc: String,
    val actor: String,
    val module: String,
    val action: String,
    val subjectRef: String?,
    val inputHash: String?,
    val ruleVersion: String?,
    val outcome: String,
    val userConfirmed: Boolean
)
