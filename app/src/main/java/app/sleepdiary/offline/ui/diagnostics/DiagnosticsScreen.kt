package app.sleepdiary.offline.ui.diagnostics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sleepdiary.offline.data.diagnostics.DiagnosticSnapshot
import app.sleepdiary.offline.data.diagnostics.DiagnosticsRepository
import app.sleepdiary.offline.ui.theme.LocalSleepDiaryPalette
import app.sleepdiary.offline.ui.theme.OrangeCard
import app.sleepdiary.offline.ui.theme.OrangeGradientTitle
import app.sleepdiary.offline.ui.theme.OrangePrimaryButton
import app.sleepdiary.offline.ui.theme.OrangeSmallButton
import app.sleepdiary.offline.ui.theme.OrangeTopBar

@Composable
fun DiagnosticsScreen(
    repository: DiagnosticsRepository?,
    onBack: () -> Unit,
    onExport: (String) -> Unit
) {
    val palette = LocalSleepDiaryPalette.current
    var snapshot by remember { mutableStateOf<DiagnosticSnapshot?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var description by rememberSaveable { mutableStateOf("") }
    var revision by remember { mutableIntStateOf(0) }

    LaunchedEffect(repository, revision) {
        snapshot = null
        error = null
        if (repository == null) {
            error = "诊断服务不可用"
        } else {
            runCatching { repository.snapshot() }
                .onSuccess { snapshot = it }
                .onFailure { error = "运行检查失败：${it.message ?: "未知错误"}" }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OrangeTopBar("运行检查", onBack = onBack, backLabel = "← 返回我的", contentPadding = PaddingValues(0.dp))
        OrangeGradientTitle("本机诊断", style = MaterialTheme.typography.headlineSmall)
        Text(
            "这里只显示版本和本机数据数量，不读取日记内容、备注、笔记、Safety 答案或治疗计划。",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant
        )

        when {
            error != null -> {
                Text(error ?: "", color = MaterialTheme.colorScheme.error)
                OrangeSmallButton("重试", { revision++ })
            }
            snapshot == null -> Text("正在检查…", color = palette.onSurfaceVariant)
            else -> {
                val value = checkNotNull(snapshot)
                OrangeCard(Modifier.fillMaxWidth().testTag("diagnostics_versions")) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("版本与内容", style = MaterialTheme.typography.titleMedium)
                        InfoRow("App", value.appVersion)
                        InfoRow("SPEC", value.specVersion)
                        InfoRow("Room", value.roomVersion.toString())
                        InfoRow("备份格式", value.backupFormatVersion)
                        InfoRow("Education data", value.educationDataSchemaVersion)
                        InfoRow("Education export", value.educationExportVersion)
                        InfoRow("CBT-I Protocol", value.cbtiProtocolVersion)
                        InfoRow("内容版本", value.contentVersionId)
                    }
                }
                OrangeCard(Modifier.fillMaxWidth().testTag("diagnostics_counts")) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("本机数据数量", style = MaterialTheme.typography.titleMedium)
                        InfoRow("睡眠日记", value.diaryCount.toString())
                        InfoRow("安全问询", value.safetyAssessmentCount.toString())
                        InfoRow("周总结（含修订）", value.weeklySummaryCount.toString())
                        InfoRow("个人记录", value.workspaceRecordCount.toString())
                        InfoRow("历史输入快照", value.inputSnapshotCount.toString())
                        InfoRow("休眠 Treatment episode", value.treatmentEpisodeCount.toString())
                        InfoRow("Treatment 审计记录", value.treatmentAuditEventCount.toString())
                        InfoRow("教育进度", value.educationProgressCount.toString())
                        InfoRow("教育选择", value.educationChoiceCount.toString())
                        InfoRow("教育复习", value.educationReviewCount.toString())
                        InfoRow("教育笔记关联", value.educationRecordCount.toString())
                        InfoRow("教育位置", value.educationPositionCount.toString())
                        InfoRow("信念自评/复评", value.beliefRatingCount.toString())
                    }
                }

                OrangeCard(Modifier.fillMaxWidth().testTag("diagnostics_events")) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("最近诊断事件", style = MaterialTheme.typography.titleMedium)
                        if (value.recentEvents.isEmpty()) {
                            Text("暂无本地诊断事件。", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        } else {
                            value.recentEvents.takeLast(5).reversed().forEach { event ->
                                Text(
                                    "${event.occurredAtUtc.take(19)} · ${event.module} · ${event.code} · ${event.severity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text("问题描述（可选）", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    minLines = 3,
                    label = { Text("只写你愿意提供的信息") },
                    modifier = Modifier.fillMaxWidth().testTag("diagnostics_description")
                )
                Text(
                    "报告不包含日记内容、备注、笔记、Safety 答案、治疗计划或教育正文。生成后由你选择保存位置。",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant
                )
                OrangePrimaryButton(
                    "生成并导出问题报告",
                    { onExport(description) },
                    modifier = Modifier.testTag("diagnostics_export")
                )
                Text(
                    "这份报告不是医疗记录，也不会自动上传。",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalSleepDiaryPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Text(
            label,
            Modifier.weight(0.42f),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant
        )
        Text(
            value,
            Modifier.weight(0.58f),
            style = if (value.length > 24) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = palette.onSurface,
            textAlign = if (value.length > 24) TextAlign.Start else TextAlign.End
        )
    }
}
