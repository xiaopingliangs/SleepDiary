package app.sleepdiary.offline.ui.education

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val SimulationMeterSaver = listSaver<Map<String, Int>, String>(
    save = { values -> values.entries.flatMap { listOf(it.key, it.value.toString()) } },
    restore = { saved ->
        saved.chunked(2).mapNotNull { pair ->
            val value = pair.getOrNull(1)?.toIntOrNull()
            if (pair.size == 2 && value != null) pair[0] to value else null
        }.toMap()
    }
)

/**
 * Native simulation. Results stay in this screen only; the Education
 * persistence contract deliberately has no simulator-result table.
 */
@Composable
internal fun SimulationBlock(spec: SimulationSpec) {
    val initialValues = remember(spec) { spec.meters.associate { it.id to it.initial } }
    var values by rememberSaveable(spec.id, stateSaver = SimulationMeterSaver) {
        mutableStateOf(initialValues)
    }
    var stageIndex by rememberSaveable(spec.id) { mutableIntStateOf(0) }
    var previewKey by rememberSaveable(spec.id, stageIndex) { mutableStateOf<String?>(null) }
    var chosenOutcomeCsv by rememberSaveable(spec.id) { mutableStateOf("") }

    val chosenOutcomeIds = remember(chosenOutcomeCsv) {
        chosenOutcomeCsv.split(',').filter { it.isNotBlank() }
    }
    val stage = spec.stages.getOrNull(stageIndex)
    val selectedChoice = stage?.choices?.firstOrNull { it.key == previewKey }
    val previewValues = selectedChoice?.let { applySimulationDeltas(values, it.deltas) } ?: values

    fun restart() {
        values = initialValues
        stageIndex = 0
        previewKey = null
        chosenOutcomeCsv = ""
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SimulationHeading(
            label = "互动模拟",
            intro = spec.intro,
            step = when {
                stage != null && spec.stages.size > 1 -> "第 ${stageIndex + 1} / ${spec.stages.size} 步"
                else -> null
            },
            boundary = "这是一个假设情境，只用来理解一般概念，不是给你安排个人作息。"
        )

        when {
            spec.stages.isEmpty() -> {
                if (spec.meters.isNotEmpty()) {
                    SimulationMeterPanel("开始时的状态", spec.meters, initialValues)
                }
                SimulationNote("这一节只保留概念说明，没有可执行的模拟选择。")
            }

            stage != null -> {
                if (spec.meters.isNotEmpty()) {
                    SimulationMeterPanel(
                        title = if (stageIndex == 0) "开始时的状态" else "现在的状态",
                        meters = spec.meters,
                        values = values,
                        compareTo = if (stageIndex == 0) null else initialValues
                    )
                }
                SimulationStageCard(
                    spec = spec,
                    stage = stage,
                    values = values,
                    selectedChoice = selectedChoice,
                    previewValues = previewValues,
                    onPreview = { previewKey = it },
                    onNext = {
                        values = applySimulationDeltas(values, selectedChoice?.deltas.orEmpty())
                        val outcomeId = selectedChoice?.outcomeId
                        if (!outcomeId.isNullOrBlank() && outcomeId !in chosenOutcomeIds) {
                            chosenOutcomeCsv = (chosenOutcomeIds + outcomeId).joinToString(",")
                        }
                        stageIndex += 1
                        previewKey = null
                    }
                )
            }

            else -> SimulationSummary(
                spec = spec,
                initialValues = initialValues,
                values = values,
                chosenOutcomeIds = chosenOutcomeIds,
                onRestart = ::restart
            )
        }
    }
}

/**
 * Chapter-four's public node is intentionally concept-only: the approved
 * manifest contains no choices for it, so we show the authored concept and
 * possible trajectories instead of inventing a treatment interaction.
 */
@Composable
internal fun ConceptSimulationBlock(spec: SimulationSpec) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SimulationHeading(
            label = "概念演示",
            intro = spec.intro,
            step = null,
            boundary = "这一节只解释概念，不需要你作答，也不会根据你的情况做判断。"
        )

        val stage = spec.stages.firstOrNull()
        if (stage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "情境",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(stage.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (stage.hint.isNotBlank()) {
                        Text(
                            stage.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (spec.meters.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("涉及的概念", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    spec.meters.forEach { meter ->
                        Text("· ${meter.label}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (spec.outcomes.isNotEmpty()) {
            Text("可能出现的几种走向", style = MaterialTheme.typography.titleMedium)
            spec.outcomes.forEach { outcome ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(outcome.text, style = MaterialTheme.typography.bodyMedium)
                        if (outcome.conclusion.isNotBlank()) {
                            Text(
                                outcome.conclusion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        SimulationNote("这些走向只来自公开的一般教育内容，不是在预测你个人的睡眠，也不构成治疗建议。")
    }
}

@Composable
private fun SimulationHeading(
    label: String,
    intro: String,
    step: String?,
    boundary: String
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(99.dp)
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (step != null) {
            Spacer(Modifier.weight(1f))
            Text(
                step,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    if (intro.isNotBlank()) {
        Text(intro, style = MaterialTheme.typography.bodyLarge)
    }
    Text(
        boundary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SimulationStageCard(
    spec: SimulationSpec,
    stage: SimulationStage,
    values: Map<String, Int>,
    selectedChoice: SimulationChoice?,
    previewValues: Map<String, Int>,
    onPreview: (String) -> Unit,
    onNext: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "这一轮",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(stage.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (stage.hint.isNotBlank()) {
                Text(
                    stage.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "先点一个看看它的说法，随时可以换；点「下一步」才算选定。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            stage.choices.forEachIndexed { index, choice ->
                val selected = choice.key == selectedChoice?.key
                SimulationChoiceCard(
                    index = index,
                    choice = choice,
                    selected = selected,
                    onClick = { onPreview(choice.key) }
                )
                if (selected) {
                    SimulationFeedbackCard(
                        choice = choice,
                        before = values,
                        after = previewValues,
                        meters = spec.meters,
                        onNext = onNext
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulationChoiceCard(
    index: Int,
    choice: SimulationChoice,
    selected: Boolean,
    onClick: () -> Unit
) {
    val keyLabel = if (index < 26) ('A'.code + index).toChar().toString() else "${index + 1}"
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("sim_choice_${choice.key}"),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        keyLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Text(
                choice.label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            )
            if (selected) {
                Text(
                    "已选",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SimulationFeedbackCard(
    choice: SimulationChoice,
    before: Map<String, Int>,
    after: Map<String, Int>,
    meters: List<SimulationMeter>,
    onNext: () -> Unit
) {
    val changes = simulationMeterChanges(before, after, meters).filter { it.delta != 0 }
    val container = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    val content = MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().testTag("sim_feedback")
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    choice.toneLabel.ifBlank { "如果这样选" },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text("预览", style = MaterialTheme.typography.labelSmall)
            }
            if (choice.feedback.perspective.isNotBlank()) {
                Text(
                    choice.feedback.perspective,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (choice.feedback.plain.isNotBlank()) {
                Text(choice.feedback.plain, style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider(color = content.copy(alpha = 0.18f))
            Text("状态会怎样变", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (changes.isEmpty()) {
                Text("这几项基本没变。", style = MaterialTheme.typography.bodyMedium)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    changes.forEach { change ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                change.meter.label,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (change.delta > 0) "↑ ${change.delta} 档" else "↓ ${-change.delta} 档",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            if (choice.feedback.adjustment.isNotBlank()) {
                Text("什么情况下换个做法", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(choice.feedback.adjustment, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "这只是预览，点「下一步」才会记下你的选择。",
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("sim_next")
            ) {
                Text("下一步")
            }
        }
    }
}

@Composable
private fun SimulationSummary(
    spec: SimulationSpec,
    initialValues: Map<String, Int>,
    values: Map<String, Int>,
    chosenOutcomeIds: List<String>,
    onRestart: () -> Unit
) {
    val outcomes = spec.outcomes.filter { it.id in chosenOutcomeIds }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "这一轮走完了",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (outcomes.isEmpty()) {
                    Text("你完成了这一轮模拟。", style = MaterialTheme.typography.bodyLarge)
                } else {
                    outcomes.forEach { outcome ->
                        if (outcome.text.isNotBlank()) {
                            Text(outcome.text, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        outcomes.filter { it.conclusion.isNotBlank() }.forEach { outcome ->
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "可以带走的一句",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(outcome.conclusion, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (spec.meters.isNotEmpty()) {
            SimulationMeterPanel(
                title = "走完之后的状态",
                meters = spec.meters,
                values = values,
                compareTo = initialValues
            )
        }

        SimulationNote("这只是用来理解概念的教学模拟，不是你本人的睡眠数据，也不会生成治疗建议。")
        Text(
            "如果准备好了，可以用页面下方的按钮结束本节。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sim_restart")
        ) {
            Text("再走一次")
        }
    }
}

@Composable
private fun SimulationMeterPanel(
    title: String,
    meters: List<SimulationMeter>,
    values: Map<String, Int>,
    compareTo: Map<String, Int>? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (compareTo != null) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        "和开始相比",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            meters.forEach { meter ->
                SimulationMeterRow(meter, values, compareTo)
            }
        }
    }
}

@Composable
private fun SimulationMeterRow(
    meter: SimulationMeter,
    values: Map<String, Int>,
    compareTo: Map<String, Int>?
) {
    val value = (values[meter.id] ?: meter.initial).coerceIn(0, 4)
    val delta = compareTo?.let { value - (it[meter.id] ?: value) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                meter.label,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            if (meter.hasInitial) {
                Text(
                    "${value + 1} / 5",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (delta != null) {
                Spacer(Modifier.width(8.dp))
                SimulationDeltaBadge(delta)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = buildString {
                        if (meter.hasInitial) {
                            append("${meter.label}，第 ${value + 1} 档，共 5 档")
                        } else {
                            append(meter.label)
                        }
                        if (delta != null) {
                            when {
                                delta > 0 -> append("，比开始高 ${delta} 档")
                                delta < 0 -> append("，比开始低 ${-delta} 档")
                                else -> append("，和开始相同")
                            }
                        }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(5) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (meter.hasInitial && index <= value) meterColor(meter.tone)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )
                )
            }
        }
    }
}

@Composable
private fun SimulationDeltaBadge(delta: Int) {
    val text = when {
        delta > 0 -> "↑ $delta"
        delta < 0 -> "↓ ${-delta}"
        else -> "不变"
    }
    val container = when {
        delta > 0 -> MaterialTheme.colorScheme.secondaryContainer
        delta < 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }
    val content = when {
        delta > 0 -> MaterialTheme.colorScheme.onSecondaryContainer
        delta < 0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(99.dp)) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SimulationNote(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun meterColor(tone: String): Color = when (tone) {
    "pressure" -> MaterialTheme.colorScheme.primary
    "clock" -> MaterialTheme.colorScheme.secondary
    "arousal" -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.primary
}
