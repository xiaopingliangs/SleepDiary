package app.sleepdiary.offline.ui.publicnav

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sleepdiary.offline.ui.theme.AppFontScale
import app.sleepdiary.offline.ui.theme.AppFontScaleSetting
import app.sleepdiary.offline.ui.theme.LocalAppFontScale
import app.sleepdiary.offline.ui.theme.LocalAppFontScaleChanged
import app.sleepdiary.offline.ui.theme.LocalSleepDiaryPalette
import app.sleepdiary.offline.ui.theme.OrangeCard
import app.sleepdiary.offline.ui.theme.OrangeCardTone
import app.sleepdiary.offline.ui.theme.OrangeGradientTitle
import app.sleepdiary.offline.ui.theme.OrangeListGroup
import app.sleepdiary.offline.ui.theme.OrangeListGroupRow
import app.sleepdiary.offline.ui.theme.OrangeListRow
import app.sleepdiary.offline.ui.theme.OrangePrimaryButton
import app.sleepdiary.offline.ui.theme.OrangeSecondaryButton
import app.sleepdiary.offline.ui.theme.OrangeSmallButton
import app.sleepdiary.offline.ui.theme.OrangeTopBar
import app.sleepdiary.offline.ui.theme.SleepyMoon
import app.sleepdiary.offline.ui.theme.StatusPill
import app.sleepdiary.offline.ui.theme.StatusTone
import app.sleepdiary.offline.data.entity.SleepDiaryEntry
import app.sleepdiary.offline.data.entity.WeeklySummarySnapshot
import app.sleepdiary.offline.domain.model.AssessmentStatus
import app.sleepdiary.offline.domain.education.ContextualEducationSuggestion
import app.sleepdiary.offline.domain.education.ContextualEducationMatcher
import app.sleepdiary.offline.domain.weekly.RecentAverageCalculator
import app.sleepdiary.offline.ui.AverageDurationText
import app.sleepdiary.offline.ui.HISTORY_EMPTY_TEXT
import app.sleepdiary.offline.ui.diary.DiaryField
import app.sleepdiary.offline.ui.diary.DiaryForm
import app.sleepdiary.offline.ui.diary.DiaryUiState
import app.sleepdiary.offline.ui.diary.fieldValue
import java.time.LocalDate
import java.util.Locale

enum class PublicDestination(val route: String, val label: String) {
    TODAY("today", "今日"),
    SLEEP("sleep", "历史"),
    EDUCATION("education", "了解"),
    ME("me", "我的")
}

@Composable
fun PublicBottomNavigation(currentRoute: String, onSelect: (PublicDestination) -> Unit) {
    val palette = LocalSleepDiaryPalette.current
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = palette.outlineVariant)
        NavigationBar(containerColor = palette.surface, tonalElevation = 0.dp) {
            PublicDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = currentRoute == destination.route,
                    onClick = { onSelect(destination) },
                    icon = { Icon(when (destination) {
                        PublicDestination.TODAY -> Icons.Filled.Home
                        PublicDestination.SLEEP -> Icons.Filled.List
                        PublicDestination.EDUCATION -> Icons.Filled.Info
                        PublicDestination.ME -> Icons.Filled.AccountBox
                    }, contentDescription = null, modifier = Modifier.size(28.dp)) },
                    label = { Text(destination.label, style = MaterialTheme.typography.labelMedium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = palette.onPrimaryContainer,
                        selectedTextColor = palette.primary,
                        indicatorColor = palette.primaryContainer,
                        unselectedIconColor = palette.onSurfaceVariant,
                        unselectedTextColor = palette.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("public_tab_${destination.route}")
                )
            }
        }
    }
}

@Composable
fun PublicTodayScreen(
    state: DiaryUiState,
    onCreate: () -> Unit,
    suggestion: ContextualEducationSuggestion? = null,
    onContextWhy: () -> Unit = {},
    onLearnSuggestion: (ContextualEducationSuggestion) -> Unit = {},
    onDismissSuggestion: () -> Unit = {},
    onShare: (SleepDiaryEntry) -> Unit = {},
    shareEnabled: Boolean = true,
    onView: (SleepDiaryEntry) -> Unit
) {
    val palette = LocalSleepDiaryPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                OrangeGradientTitle("今日")
                Text("今天也慢慢来。", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
            }
            SleepyMoon(Modifier.size(54.dp))
        }
        OrangeCard(tone = OrangeCardTone.Accent) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("昨晚记录", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.today == null) "按记忆大概填写即可，不需要为了几分钟的精确度去查手表或反复校准。"
                        else "昨晚的睡眠记录已保存",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = if (state.today == null) "未填写" else "已保存",
                    tone = if (state.today == null) StatusTone.Neutral else StatusTone.Success,
                )
            }
        }
        if (state.today == null) {
            OrangePrimaryButton("记录昨晚睡眠", onCreate)
        } else {
            OrangePrimaryButton("查看记录", { state.today?.let(onView) })
            OrangeSecondaryButton("分享记录", { state.today?.let(onShare) }, enabled = shareEnabled)
        }
        suggestion?.let { value ->
            OrangeCard(Modifier.testTag("today_contextual_education")) {
                Text("也许可以想一想", style = MaterialTheme.typography.titleSmall, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(value.question, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onContextWhy) { Text("为什么会看到这个？") }
                    TextButton(onClick = { onLearnSuggestion(value) }) { Text("了解一下") }
                    if (value.topicId != null) {
                        TextButton(
                            onClick = onDismissSuggestion,
                            modifier = Modifier.testTag("today_contextual_education_dismiss"),
                        ) { Text("不用了") }
                    }
                }
            }
        }
    }
}

@Composable
fun PublicSleepScreen(
    entries: List<SleepDiaryEntry>,
    referenceDate: String,
    summaries: List<WeeklySummarySnapshot>,
    onHistory: () -> Unit,
    onShare: (Int) -> Unit = {},
    shareEnabled: Boolean = true
) {
    val palette = LocalSleepDiaryPalette.current
    var days by rememberSaveable { mutableIntStateOf(7) }
    val averages = remember(referenceDate, days, entries) { RecentAverageCalculator.calculate(LocalDate.parse(referenceDate), days, entries) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OrangeGradientTitle("历史", Modifier.weight(1f))
            SleepyMoon(Modifier.size(46.dp))
        }
        Text("查看原始日记和一段时间内的中性统计。数据来自你的主观估计。", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
        if (entries.isEmpty()) Text("还没有睡眠日记记录。完成一条记录后，历史会显示在这里。", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
        OrangeListRow("日记历史", onHistory)
        OrangeCard {
            OrangeGradientTitle("最近平均数据", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = days == 7,
                    onClick = { days = 7 },
                    label = { Text("最近 7 天") },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.surfaceVariant,
                        labelColor = palette.onSurfaceVariant,
                        selectedContainerColor = palette.primaryContainer,
                        selectedLabelColor = palette.onPrimaryContainer,
                    ),
                )
                FilterChip(
                    selected = days == 14,
                    onClick = { days = 14 },
                    label = { Text("最近 14 天") },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.surfaceVariant,
                        labelColor = palette.onSurfaceVariant,
                        selectedContainerColor = palette.primaryContainer,
                        selectedLabelColor = palette.onPrimaryContainer,
                    ),
                )
            }
            Text("有记录的天数：${averages.validEntryCount} / $days", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
            Text("${LocalDate.parse(referenceDate).minusDays(days.toLong() - 1)} — $referenceDate", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
            val averageLabels = listOf("平均估计入睡耗时（分钟）", "平均夜醒次数", "平均夜间清醒总时长（分钟）", "平均最后醒来到离床时长（分钟）", "平均在睡觉位置总时长 TIB", "平均主观睡眠质量（1 很差 — 5 很好）")
            val averageValues = listOf(averages.avgSolMin, averages.avgAwakeningCount, averages.avgWasoMin, averages.avgTerminalWakefulnessMin, averages.avgTibMin, averages.avgSleepQuality)
            averageLabels.zip(averageValues).forEachIndexed { index, (label, value) ->
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = palette.outlineVariant)
                val shown = value?.let { if (index == 4) AverageDurationText.fromMinutes(it) else String.format(Locale.ROOT, "%.1f", it) } ?: "无记录"
                MetricRow(label, shown)
            }
        }
        OrangeSecondaryButton("分享最近 $days 天", { onShare(days) }, enabled = shareEnabled)
        Text("周总结", style = MaterialTheme.typography.titleLarge)
        if (summaries.isEmpty()) Text("还没有可查看的周总结；有记录后会在这里显示。", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
        summaries.forEach { summary -> WeeklySummaryCard(summary) }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    val palette = LocalSleepDiaryPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            color = palette.onSurface,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun WeeklySummaryCard(value: WeeklySummarySnapshot) {
    val palette = LocalSleepDiaryPalette.current
    OrangeCard {
        Text("第 ${value.periodIndex} 周 · ${value.periodStartDate} — ${value.periodEndDate}", style = MaterialTheme.typography.titleMedium)
        Text("有效记录 ${value.validEntryCount} 天", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
        val values = listOf(
            "平均估计入睡耗时" to value.avgSolMin?.let { String.format(Locale.ROOT, "%.1f 分钟", it) },
            "平均夜醒次数" to value.avgAwakeningCount?.let { String.format(Locale.ROOT, "%.1f 次", it) },
            "平均夜间清醒总时长" to value.avgWasoMin?.let { String.format(Locale.ROOT, "%.1f 分钟", it) },
            "平均最后醒来到离床" to value.avgTerminalWakefulnessMin?.let { String.format(Locale.ROOT, "%.1f 分钟", it) },
            "平均在睡觉位置总时长 TIB" to value.avgTibMin?.let(AverageDurationText::fromMinutes),
            "平均主观睡眠质量" to value.avgSleepQuality?.let { String.format(Locale.ROOT, "%.1f / 5", it) }
        )
        values.forEachIndexed { index, (label, display) ->
            if (index == 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = palette.outlineVariant)
            MetricRow(label, display ?: "无记录")
        }
    }
}

@Composable
fun PublicEducationHome(onMap: () -> Unit, onContinue: () -> Unit, onReview: () -> Unit, onNotes: () -> Unit) {
    val palette = LocalSleepDiaryPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OrangeGradientTitle("学习")
        Text("按自己的节奏了解睡眠知识与 CBT-I 概念。学习内容不是诊断或治疗，不会根据你的日记给建议。", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OrangeListRow("知识地图", onMap)
            OrangeListRow("继续上次学习", onContinue)
            OrangeListRow("稍后复习", onReview)
            OrangeListRow("学习记录与笔记", onNotes)
        }
        Text("教育内容不解锁或启动 CBT-I 治疗。", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
    }
}

@Composable
fun PublicMeHome(
    onWorkspace: () -> Unit,
    onBackupExport: () -> Unit,
    onBackupImport: () -> Unit,
    onCsvExport: () -> Unit,
    onEducationJson: () -> Unit,
    onEducationText: () -> Unit,
    onClinicianSummary: () -> Unit,
    onPrivacy: () -> Unit,
    onMethods: () -> Unit,
    onTerms: () -> Unit,
    onVersions: () -> Unit,
    onUsageGuide: () -> Unit = {},
    onDiagnostics: () -> Unit = {},
    recordBasedMatchingEnabled: Boolean = true,
    onRecordBasedMatchingChanged: (Boolean) -> Unit = {},
    fontScale: AppFontScale = LocalAppFontScale.current,
    onFontScaleChanged: (AppFontScale) -> Unit = LocalAppFontScaleChanged.current,
) {
    val palette = LocalSleepDiaryPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrangeGradientTitle("我的")
        AppFontScaleSetting(fontScale, onFontScaleChanged)
        OrangeCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("根据本机日记显示相关话题", style = MaterialTheme.typography.titleMedium)
                    Text("只在本机匹配一条预编写教育内容；不读笔记正文，不作诊断或治疗建议。", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                }
                Switch(
                    checked = recordBasedMatchingEnabled,
                    onCheckedChange = onRecordBasedMatchingChanged,
                    modifier = Modifier.testTag("record_based_matching_toggle"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.onPrimary,
                        checkedTrackColor = palette.primary,
                        uncheckedThumbColor = palette.outline,
                        uncheckedTrackColor = palette.surfaceVariant,
                        uncheckedBorderColor = palette.outline,
                    ),
                )
            }
        }
        OrangeListGroup {
            OrangeListGroupRow(
                "个人记录",
                onWorkspace,
                modifier = Modifier.testTag("public_me_workspace"),
                showDivider = false,
                accent = palette.primary,
            )
        }
        OrangeListGroup {
            OrangeListGroupRow("完整备份", onBackupExport, subtitle = "用于换手机或恢复全部数据", accent = palette.primary)
            OrangeListGroupRow("导入完整备份", onBackupImport, accent = palette.primary)
            OrangeListGroupRow("睡眠记录表", onCsvExport, subtitle = "适合用 Excel / WPS 查看 · CSV", accent = palette.primary)
            OrangeListGroupRow("可阅读的学习记录", onEducationText, subtitle = "普通文本，方便直接查看或保存 · TXT", accent = palette.primary)
            OrangeListGroupRow("学习数据导出", onEducationJson, subtitle = "保存互动记录、选择和个人记录 · JSON", accent = palette.primary)
            OrangeListGroupRow("就诊摘要", onClinicianSummary, showDivider = false, accent = palette.primary)
        }
        OrangeListGroup {
            OrangeListGroupRow("运行检查与问题报告", onDiagnostics, subtitle = "版本、数据计数和本地健康检查", accent = palette.primary)
            OrangeListGroupRow("隐私说明", onPrivacy, accent = palette.primary)
            OrangeListGroupRow("使用说明", onUsageGuide, accent = palette.primary)
            OrangeListGroupRow("方法与依据", onMethods, accent = palette.primary)
            OrangeListGroupRow("术语表", onTerms, accent = palette.primary)
            OrangeListGroupRow("版本信息", onVersions, showDivider = false, accent = palette.primary)
        }
    }
}

@Composable
fun ContextualEducationExplanation(suggestion: ContextualEducationSuggestion, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("为什么会看到这个？") },
        text = {
            val explanation = suggestion.explanation
            if (explanation == null) {
                Text("这是根据本机保存的 ${suggestion.sourceSleepDate} 睡眠日记中“估计睡眠时长”的结果，与预先准备的教育内容对应显示的。匹配只在本机完成，不会上传。这不是诊断，也不是治疗建议。")
            } else {
                Text("$explanation\n\n匹配只在本机完成，不会上传。这不是诊断，也不是治疗建议。")
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("知道了") } }
    )
}

@Composable
fun DiaryHistoryScreen(
    entries: List<SleepDiaryEntry>,
    initialDate: String,
    onBack: () -> Unit,
    onEdit: (SleepDiaryEntry) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(initialDate) }
    val day = LocalDate.parse(selected)
    val start = day.minusDays((day.dayOfWeek.value % 7).toLong())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OrangeTopBar("日记历史", onBack = onBack, backLabel = "← 返回睡眠", contentPadding = PaddingValues(0.dp))
        Text(start.toString() + " — " + start.plusDays(6))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OrangeSmallButton("上一周", { selected = day.minusWeeks(1).toString() })
            OrangeSmallButton("下一周", { selected = day.plusWeeks(1).toString() })
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            (0..6).forEach { index ->
                val date = start.plusDays(index.toLong())
                TextButton(onClick = { selected = date.toString() }, modifier = Modifier.widthIn(min = 48.dp).heightIn(min = 64.dp)) {
                    Text(listOf("日", "一", "二", "三", "四", "五", "六")[index] + "\n" + date.dayOfMonth + if (date == day) "•" else "")
                }
            }
        }
        val entry = entries.firstOrNull { it.sleepDate == selected }
        Text(selected, style = MaterialTheme.typography.titleMedium)
        if (entry == null) Text(HISTORY_EMPTY_TEXT) else {
            DiaryDataCard(DiaryForm.from(entry), comment = entry.comment)
            OrangeSecondaryButton("查看详情", { onEdit(entry) })
        }
    }
}

@Composable
private fun DiaryDataCard(
    form: DiaryForm,
    estimatedSleepMinutes: Int? = null,
    comment: String? = null,
) {
    val palette = LocalSleepDiaryPalette.current
    OrangeCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
        DiaryField.entries.forEachIndexed { index, field ->
            if (index > 0) HorizontalDivider(color = palette.outlineVariant)
            DiaryDataRow(field.label, fieldValue(form, field))
        }
        estimatedSleepMinutes?.let { minutes ->
            HorizontalDivider(color = palette.outlineVariant)
            DiaryDataRow("估计睡眠时长", AverageDurationText.fromMinutes(minutes.toDouble()))
        }
        comment?.takeIf(String::isNotBlank)?.let {
            HorizontalDivider(color = palette.outlineVariant)
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("特殊情况", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
                Text(it, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
            }
        }
    }
}

@Composable
private fun DiaryDataRow(label: String, value: String) {
    val palette = LocalSleepDiaryPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = palette.onSurface,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
fun DiaryDetailScreen(entry: SleepDiaryEntry, onBack: () -> Unit, onCorrect: () -> Unit) {
    var confirmCorrection by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OrangeTopBar("睡眠记录", onBack = onBack, contentPadding = PaddingValues(0.dp))
        Text(entry.sleepDate, style = MaterialTheme.typography.titleMedium)
        val form = DiaryForm.from(entry)
        DiaryDataCard(
            form = form,
            estimatedSleepMinutes = ContextualEducationMatcher.estimatedSleepDurationMinutes(entry),
            comment = entry.comment,
        )
        OrangeSmallButton("更正明显错误", { confirmCorrection = true })
    }
    if (confirmCorrection) AlertDialog(
        onDismissRequest = { confirmCorrection = false },
        text = { Text("睡眠日记记录的是大致情况，不需要因为几分钟的差异反复修改。只有明显填错或漏记重要情况时才需要更正。") },
        confirmButton = { Button(onClick = { confirmCorrection = false; onCorrect() }) { Text("继续更正") } },
        dismissButton = { OutlinedButton(onClick = { confirmCorrection = false }) { Text("取消") } }
    )
}
