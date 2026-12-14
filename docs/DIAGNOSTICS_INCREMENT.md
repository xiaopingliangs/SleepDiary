# 运行检查与问题报告增量

日期：2026-11-10
范围：只读诊断 + 用户主动问题报告；不改数据库。

## 1. 目标

在“我的”提供一个本地入口，让用户和自己都能快速看清：

- 当前 App/规格/Room/备份/Education/CBT-I 版本；
- 本机各数据集合的数量；
- Education 内容版本和 manifest hash；
- 用户愿意填写的简短问题描述。

报告由用户主动选择保存位置，明文 JSON，不自动上传。

## 2. 数据范围

报告包含：

```text
reportFormatVersion = DIAGNOSTIC_REPORT_1.0
generatedAtUtc
appVersion / specVersion / roomVersion
backupFormatVersion
educationDataSchemaVersion / educationExportVersion
cbtiProtocolVersion
contentVersionId / contentHashSha256
dataCounts
recentDiagnosticEvents[]
userDescription（可选）
```

`dataCounts` 只包含数量：

- diaryEntries
- safetyAssessments
- weeklySummaries
- workspaceRecords
- inputSnapshots
- treatmentEpisodes
- treatmentAuditEvents
- educationProgress
- educationCommittedChoices
- educationReviewStates
- educationRecords
- educationPositions
- educationBeliefRatings

## 2.1 本地诊断事件

- 文件：应用私有目录 `diagnostics.jsonl`；
- 最多保留 200 条或 256 KB，超出后保留最新事件；
- 字段：`eventId`、`traceId`、`occurredAtUtc`、`module`、`code`、`severity`、`context`；
- `context` 只允许技术键名；`comment`、`body`、`title`、`note`、`text`、`description`、`answer`、`name`、`path`、`file`、`content`、`message` 等敏感键会被丢弃；
- 不写异常原始 message，只写 `errorClass` 等技术值；
- 不进入 Room、不进入完整备份、不上传；
- 当前已接入日记保存失败：`DIARY_INVALID_INPUT`、`DIARY_BEFORE_TRACKING_START`、`DIARY_READBACK_MISMATCH`、`DIARY_WRITE_FAILED`。

## 3. 明确排除

报告不包含：

- 日记具体时间、备注、comment；
- 个人记录/学习笔记正文；
- Safety 答案或分流详情；
- Treatment 计划、审计详情或临床记录；
- 课程正文；
- 设备标识、账号、文件路径；
- 点击轨迹、阅读时长或遥测。

## 4. UI

入口：“我的 → 运行检查与问题报告”。

- 页面只读展示版本和计数；
- “问题描述（可选）”由用户自己填写；
- 点击“生成并导出问题报告”后通过 SAF 选择保存位置；
- 取消或写入失败不显示成功；
- 页面明确写“这份报告不是医疗记录，也不会自动上传”。

## 5. 实现

新增：

```text
data/diagnostics/DiagnosticLog.kt
data/diagnostics/DiagnosticsRepository.kt
ui/diagnostics/DiagnosticsScreen.kt
```

修改：

```text
application/AppContainer.kt
application/AppServices.kt
data/repository/DiaryRepository.kt
data/repository/DiaryUiStore.kt
ui/PublicSleepDiaryApp.kt
ui/publicnav/PublicShell.kt
```

`DiagnosticsRepository` 只读 DAO，不写任何业务表；`DiagnosticSnapshot.toJson()` 由传入的 Clock 生成时间，便于测试固定时间。

## 6. 测试

- 版本/计数正确；
- 报告包含版本、计数、内容 hash 和用户描述；
- 报告不包含日记 comment、笔记正文、Safety 答案、Treatment 详情；
- 空描述不写字段；
- UI 显示计数、导出回调收到描述；
- 打开/运行诊断前后业务表不变；
- 诊断日志按容量滚动、忽略损坏行、丢弃敏感 context 键；
- 日记保存失败写入技术事件，不写日记 comment/正文；
- Manifest 仍无网络/遥测权限。

## 7. 验证

```text
testDebugUnitTest --offline: PASS
tests=574 failures=0 errors=0 skipped=0

assembleDebug --offline: PASS
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,342,797
sha256: 162bbd6a57208510f9717b899a52cab5548341799eb280905b39cf522000a059
```

## 8. 数据保留

本增量不新增 Room 表、migration、备份字段或导出格式。运行检查只读；问题报告是独立明文投影，不是完整备份，也不具备恢复能力。
