package app.sleepdiary.offline.ui.diary

/**
 * Duration fields describe approximate, remembered time, not measured time.
 * The UI deliberately offers 15-minute segments so it never implies minute-level precision.
 */
const val DURATION_STEP_MINUTES = 15
const val DURATION_QUICK_MAX_MINUTES = 240

val DURATION_FIELDS: List<DiaryField> = listOf(
    DiaryField.TRY,
    DiaryField.SOL,
    DiaryField.WASO,
    DiaryField.OUT,
)

val DURATION_QUICK_CHOICES: List<Int> =
    (0..DURATION_QUICK_MAX_MINUTES step DURATION_STEP_MINUTES).toList()

fun isDurationField(field: DiaryField): Boolean = field in DURATION_FIELDS

fun isQuarterHour(value: Int): Boolean = value % DURATION_STEP_MINUTES == 0
