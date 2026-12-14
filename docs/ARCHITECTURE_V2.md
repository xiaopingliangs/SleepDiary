# SleepDiary v2 — Architecture

状态：Phase 1 DRAFT
目标：在单 `:app` 的模块化单体里，先把**边界、契约、版本化内容、安全门、审计**立好；治疗模块继续禁用。

## 1. 约束

- Kotlin + Compose + Material 3 + Room；
- 单 `:app`，不提前拆多 Gradle module；
- 运行时离线，无 `INTERNET`；
- 日记/教育/安全数据本地；
- `CBT-I Protocol = NONE`；
- 旧 Room/备份/导出继续兼容；
- UI 可以重做，数据不能丢。

## 2. 分层

```text
app/                  AppRoot、导航、DI、CapabilityRegistry
core/
  contracts/          Ports + DTOs（跨 feature 唯一通信方式）
  data/               Room、DAO、migration、backup
  content/            ContentPack、Registry、Validator
  designsystem/       tokens、组件、无障碍
  diagnostics/        本地诊断、脱敏
  time/               TimeSource、ID
domain/
  diary/              DiaryValidator、周总结、最近平均
  safety/             SafetyGate
  education/          场景/概念/lesson 模型
  treatment/          休眠；只定义 Port，不接 UI
feature/
  today/ diary/ history/ learn/ me/ boundary/ feedback/
integration/          未来：health、clinician sync（现在为空）
```

## 3. 依赖规则

```text
feature → core/contracts + domain
domain  → core/contracts（纯逻辑）
data    → domain 模型 + Room
app     → feature 公开入口
feature A ✗→ feature B
education ✗→ treatment
UI ✗→ DAO / Room entity
treatment ✗→ education UI / diary UI
```

跨模块事务由 app 层 coordinator 完成，不由 UI 拼。

## 4. 核心契约

| Port | 责任 | 禁止 |
|---|---|---|
| `DiaryPort` | 读写日记快照 | 暴露 Room entity；被 Education 写入 |
| `EducationPort` | 目录、lesson、进度/选择/笔记 | 读 Diary/Safety/Treatment |
| `BoundaryPort` | S01–S15 提交/摘要 | 诊断、风险分级、阻止日记 |
| `TreatmentPort` | 可用性/状态；现在 DISABLED | 被 UI 直接 import 实现；恢复备份授予权限 |
| `ExportPort` | 开放数据、CSV、完整备份 | 各 feature 自己写文件格式 |
| `TimeSource` | 当前时间/日期/时区 | 页面直接 `LocalDate.now()` |
| `CapabilityRegistry` | 本机静态能力开关 | 远程 feature flag |
| `FeatureEntry` | 壳可渲染的入口 | feature 自己改全局导航 |

## 5. 内容与协议

- 内容是数据，不是 Kotlin 字符串；
- `ContentPack` 带 `packId/kind/schemaVersion/contentVersion/locale/hash/reviewStatus`；
- 教育包：`education_v2/`；
- 未来协议包：`protocol_v1/`，默认 `enabled=false`；
- UI 不解析自然语言成规则；
- 规则由 `ProtocolEngine` 解释，教育只解释概念。

## 6. 治疗边界（未来）

```text
SafetyGate → ProtocolEngine → TreatmentSession 状态机 → AuditEvent
```

- 没有安全门通过，不能进入 ACTIVE；
- 没有批准，`TreatmentPort` 永远 DISABLED；
- 恢复备份/完成教育不授予治疗权限；
- 每个决策带 `protocolVersion` + `ruleVersion` + `inputHash`；
- 规则用 golden tests 固定；
- 治疗模块是独立产品/ regulatory 工作，不是本轮顺手加的功能。

## 7. 数据与导出

- Room 是 source of truth；
- 派生指标带 `ruleVersion`，不覆盖原始字段；
- 完整备份 `BACKUP_3.2` 是恢复合同；
- 开放数据 `SleepDiary Open Data 1.0` 是只读投影；
- 默认 `CORE`，`PERSONAL`/`FULL` 明确选择；
- 新增模块必须注册 `ExportContributor`，否则备份测试失败。

## 8. 审计

- `AuditEvent` 只追加；
- 现在用于安全提交、日记更正、恢复；
- 未来用于治疗决策/暂停/停止；
- 进完整备份，不进反馈报告正文。

## 9. 测试

- contract tests：Port DTO/行为；
- architecture tests：禁止 import、无 INTERNET、Education 不依赖 Treatment；
- content validation：catalog/lesson/coverage；
- migration/backup round-trip；
- protocol golden tests（未来）；
- screenshot/设备测试。

## 10. 现在 vs 以后

现在：capability、ports、time、feature entry、content catalog、open data、audit 模型。

以后（需批准）：ProtocolEngine、clinician sync、wearables、reminders、多语言、药物/量表、任何网络。

## 11. ADR 候选

- ADR-0001：modular monolith，单 `:app`；
- ADR-0002：Room 内部 + Open Data 外部投影；
- ADR-0003：TreatmentPort 默认 DISABLED；
- ADR-0004：内容/规则作为版本化数据；
- ADR-0005：离线优先，无远程 feature flag；
- ADR-0006：审计只追加。
