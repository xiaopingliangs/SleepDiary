# SleepDiary Public Edition v1.0 — Architecture

状态：P0 FROZEN
当前基线：单 `:app`、单 Activity、Compose、Room 6、BACKUP_3.0
目标：Public Core，不启用 Treatment

## 1. 架构原则

Public Edition 使用五个严格边界：

```text
Diary Boundary
Education Boundary
Personal Data Boundary
Backup Boundary
Future Treatment Boundary (disabled)
```

各边界可以共享稳定基础设施，例如 Room、时间源和 SAF，但不能通过共享类绕过数据语义和权限边界。

## 2. 当前模块与目标包结构

保持单 Gradle `:app`，避免仅为目录美观进行高风险模块拆分。目标包结构：

```text
app.sleepdiary.offline
├── application
├── data
│   ├── backup
│   ├── dao
│   ├── db
│   ├── entity
│   └── repository
├── domain
│   ├── education
│   ├── model
│   ├── safety
│   ├── treatment       # dormant future foundation
│   ├── validation
│   └── weekly
├── share
└── ui
    ├── diary
    ├── education
    ├── me
    ├── theme
    └── publicnav
```

现有 `ui.learning` 在实现阶段迁移为 `ui.education`。现有 `WorkspaceRepository` 继续负责通用用户文字；Education 通过独立关联数据增加语义，不复制正文。

## 3. Diary boundary

Diary boundary 拥有：

- SleepDiaryEntry；
- DiaryValidator；
- 保存事务和逐字段回读；
- 历史查看和编辑；
- WeeklySummarySnapshot/WEEKLY_1.0；
- 最近 7/14 天中性实时统计。

Diary boundary 不得：

- 输出 TST、SE 或治疗窗口；
- 读取 EducationProgress 后改变日记或统计；
- 写入 TreatmentEpisode、TreatmentAuditEvent 或计划；
- 将 comment 解析为医疗事件或学习状态。

原始日记仍是 source of truth，派生统计不覆盖原始字段。

## 4. Education boundary

Education boundary 由四部分组成：

1. **Content Registry**：随 App 发布的不可变内容、版本、来源、hash 和稳定 ID。
2. **Progress Store**：只保存用户明确提交的学习进度。
3. **Record Link Store**：把 WorkspaceRecord 关联到具体内容，不复制正文。
4. **Review/Bookmark Store**：保存用户主动选择的稍后复习状态。
5. **Resume Position Store**：每课程/内容版本仅保存一个稳定场景指针；不保存滚动或浏览轨迹。

依赖方向：

```text
Education UI
  → EducationService
  → EducationRepository / EducationContentRegistry
  → Education Room entities or packaged assets
```

禁止依赖方向：

```text
Education → TreatmentStateController
Education → TreatmentPlan
Education → protocol calculation
Education → diary-derived personalization
```

Education 可以解释 CBT-I 概念，但必须使用一般性表述、来源标识和适用范围说明。它不能输出针对用户的时间、剂量、计划、适用性结论或医疗决定。

## 5. Personal data boundary

个人数据分为：

- Diary 原始记录；
- 通用 WorkspaceRecord；
- EducationProgress；
- EducationRecord 关联；
- EducationReviewState；
- 现有 Safety 与历史 Treatment foundation 数据。

规则：

- 用户文字不自动分析、分类或升级成医疗事实；
- EducationRecord 的正文继续由 WorkspaceRecord 保存；
- 旧 WorkspaceRecord 不根据标题或 kind 自动关联 Education 内容；
- 未保存草稿只存在 ViewModel/SavedState，不进入完整备份；
- 页面打开、点击、滚动、停留时间不持久化；
- 不创建学习评分、连续天数或参与度画像。

## 6. Backup boundary

当前 BACKUP_3.0 是严格、不可变的历史格式。Public Edition 新增持久 Education 集合时目标格式为 `BACKUP_3.1`。

BACKUP_3.1：

- 保留 3.0 全部字段；
- 增加 Education schema/version descriptors；
- 增加 progress、record links 和 review state；
- 保留已有 WorkspaceRecord、InputSnapshot 和休眠 Treatment 历史；
- 不包含 LocalExecutionState；
- 不把 restore 当作 Treatment 授权。

导入兼容：

- 继续接受 BACKUP_1.0、1.1、2.0、2.1、3.0；
- 旧格式恢复 Education 集合为空；
- 不从 WorkspaceRecord 推断 Education 关系；
- 所有业务数据与 AppState 在一个 Room transaction 中替换；
- 失败回滚，提交后全字段回读；
- 恢复成功后重新生成本机 restoreGeneration 并保持 `REQUIRES_REVIEW`。

独立 Education export 是只读导出投影，不是完整恢复文件，不能传给 Full Backup restore。

## 7. Public navigation

使用一个 Public App Shell 和四个顶级目的地：

```text
Today | Sleep | Education | Me
```

### Today graph

- 今日状态；
- 新建/修改记录；
- 保存结果；
- 前往 Sleep。

### Sleep graph

- 历史；
- 日记详情/编辑；
- 中性周总结；
- 最近 7/14 天中性统计。

### Education graph

- 目录；
- 内容详情；
- progress；
- bookmarks/review；
- 关联个人记录；
- 来源详情。

### Me graph

- 通用个人记录；
- 导入/导出；
- 就诊摘要；
- 隐私、方法、术语和版本。

顶级页面保留各自 back stack。Onboarding、表单、恢复确认和系统文件选择器不是第五个顶级入口。表单或确认流程中可以隐藏底部导航，防止误切换造成草稿丢失。

## 8. Future Treatment capability boundary

当前 Treatment foundation 保留但完全休眠：

- Room 中保留 treatment_episode 和 treatment_audit_event；
- 备份继续无损保存这些历史数据；
- `CBT-I Protocol = NONE`；
- Public navigation 不注册 Treatment route；
- Public UI 不提供 startBaseline、plan 或 review 操作；
- Public Education 不引用 Treatment 类型；
- 恢复历史 episode 不产生本机执行许可。

Public Edition 的生产 `AppServices` 不应向 UI 暴露 TreatmentStateController。未来如启动 Treatment 产品，应建立单独能力装配和新的已批准合同，而不是从 Education 页面调用现有控制器。

Public UX 2.0 allows a narrow read-only Diary → Education context path: a pure matcher receives diary rows plus a local opt-out preference and returns at most one pre-authored Experience identifier. See `CONTEXTUAL_EDUCATION_RULES.md`. The preference is local-only and not backup-critical. This path has no write access to Diary, Safety, Education user state, or Treatment and does not use Treatment metrics or controllers.

## 9. Treatment foundation compatibility

现有 foundation 不要求删除：

- 删除表会制造无必要的数据丢失和降级风险；
- 当前没有导航或生产调用者；
- 医学转换已经失败关闭；
- 旧数据可以继续 round-trip。

P1.5 已移除 Public AppServices 对 Treatment controller 的暴露，并以反射回归测试保护该边界；当前 Public navigation 无 Treatment route。P2B 继续增加 Education 写入前后 Treatment episode/audit 不变的集成测试。完整备份仍显示休眠 Treatment 数据数量，避免隐式替换。

## 10. Data and migration target

P0 不修改数据库。下一实现阶段的冻结目标为：

```text
Room 6 → Room 7
BACKUP_3.0 → BACKUP_3.1
EDUCATION_DATA_1.0
CBT-I Protocol = NONE
```

P2A 已冻结的 Room 7 目标新增五张 Education 用户状态表：

- education_progress；
- education_committed_choice；
- education_review_state；
- education_record；
- education_position。

EducationContentVersion 保存在不可变内容 registry/assets 中，不需要复制整份内容到 Room。EducationExport 是运行时投影，不是表。

迁移 6→7 只新增上述空表并保留现有十表；只将 AppState 的技术 backup format 标记更新到 BACKUP_3.1。不得推断旧学习进度、书签、内容关联或治疗状态。精确字段、键、状态机、删除、导出与兼容语义见 `EDUCATION_USER_DATA_CONTRACT.md`。

## 11. Enforcement tests

Public Edition 必须具备以下架构断言：

- Navigation graph 只有四个 Public 顶级区域；
- Production UI 没有 Treatment route 或 action；
- Education 包不导入 treatment/protocol 包；
- Education 保存前后 Treatment 表内容相同；
- 阅读内容不写数据库；
- progress/bookmark 只由明确操作写入；
- CBT-I Protocol 始终为 NONE；
- 所有导出均无后台上传；
- Manifest 保持无三项禁止权限。

## 12. Existing specification reconciliation

当前代码使用 Room 6/BACKUP_3.0。P2A 将相关规格从旧 BACKUP_2.1 当前摘要同步到 3.0，并冻结 P2B 的 3.1 合同；历史 backup schema/sample 不改写。同步范围：

- VERSIONING_AND_TRACEABILITY；
- IMPORT_EXPORT_SPEC；
- DATA_SCHEMA 的当前版本摘要；
- TEST_PLAN；
- SELF_CHECK 和 SPEC_MANIFEST。

P2B 增加严格的 `backup-v3.1.schema.json` 并保留 `backup-v3.schema.json` 原字节不变。

历史 schema、样例和历史说明不得覆盖或改写。

## Public UX 2.0 Education presentation

The packaged V4 registry remains immutable and is the source for content, stable IDs, and sources. A small curated Experience layer composes selected existing IDs into the default native user flow. It controls presentation only; it neither duplicates the registry corpus nor changes content classification. The complete Knowledge Map remains an optional route. `EducationRepository` still owns explicit progress, review, authored reflection, choice commit, and resume-position persistence. Preview is transient and never reaches Room until explicit confirmation. The Experience layer does not call Treatment, Diary, or Safety repositories.

## Public UX 2.x — 认知联动层（只读增量）

状态：增量架构，基于现有 Public Edition APK。
基线：App 0.2.2、单 `:app`、Room 7、`BACKUP_3.1`、现有 `ContextualEducationMatcher`、`ContextualEducationPreference`、`EducationRepository`。
本增量不重写应用、不新增 Room 表、不改变备份格式、不改变 `CBT-I Protocol = NONE`。

### 1. 目标

在现有 Diary、Education 和 UI 之间增加一个只读的“认知联动层”：

- 输入：有效日记的中性事实、用户明确的结构化学习状态、预编写主题目录；
- 输出：0 或 1 条教育主题建议；
- 只负责找到相关话题，不生成内容、不做诊断、不进入治疗。

### 2. 复用、新增与不改

| 类别 | 内容 |
|---|---|
| 复用 | `ContextualEducationMatcher.estimatedSleepDurationMinutes`、`ContextualEducationPreference`、`EducationRepository.snapshot()`、`EducationExperienceDefinitions`、`PublicTodayScreen`、`PublicEducationExperience`、`PublicSleepDiaryApp` 中现有的“一次计算、两处展示”结构 |
| 新增 | `domain.link` 纯逻辑、`DiaryNeutralSignal`、`LearningSignal`、`TopicCatalog`、`TopicSuggestion`、对应 adapter |
| 不改 | Room 实体、DAO、migration、`BACKUP_3.1`、Safety、Treatment、现有 4 个 Experience 正文、现有日记字段和统计规则 |

### 3. 依赖方向

```text
Public UI（今日 / 了解）
  → CognitiveLinkService
      → DiaryNeutralSignalPort
          → 现有 ContextualEducationMatcher.estimatedSleepDurationMinutes
      → LearningSignalPort
          → EducationRepository.snapshot()
      → TopicCatalog（随 APK 打包的只读元数据）
  → TopicSuggestion
```

规则：

- `domain.link` 是独立接缝，不属于 Education，也不属于 Diary；
- 只传递 DTO，不传 Room entity；
- 不依赖 `data.db`、`data.entity`、`data.dao`、`androidx.room`；
- 不依赖 `domain.treatment`、`domain.safety`；
- 不读取笔记正文，不读取 Safety，不读取 Treatment；
- 评估过程不写 Diary、Safety、Treatment 或 Education 用户状态。

### 4. 旧代码保留策略

- `ContextualEducationMatcher.estimatedSleepDurationMinutes` 保持原实现，作为唯一的估计睡眠时长公式，不在新层重复实现。
- 现有 `ContextualEducationMatcher.match` 保留为 legacy v1，现有测试继续运行；UI 切换到新的 `CognitiveLinkService`，不删除旧函数和旧测试。
- `ContextualEducationSuggestion` 保留现有字段；新增字段放在末尾并带默认值，避免破坏现有调用。
- `ContextualEducationPreference` 保留 `isEnabled()/setEnabled()`；新增按主题的“关闭/冷却”方法，仍使用 SharedPreferences。
- `PublicSleepDiaryApp` 继续只计算一次建议，并同时传给“今日”和“了解”，保证两处合计最多一条。

### 5. 文件影响面

预计修改的现有文件：

```text
domain/education/ContextualEducationMatcher.kt
ui/publicnav/ContextualEducationPreference.kt
ui/PublicSleepDiaryApp.kt
ui/publicnav/PublicShell.kt
ui/education/PublicEducationExperience.kt
```

预计新增：

```text
domain/link/DiaryNeutralSignal.kt
domain/link/LearningSignal.kt
domain/link/TopicCatalog.kt
domain/link/TopicSuggestion.kt
domain/link/CognitiveLinkService.kt
domain/link/CognitiveLinkRule.kt
```

主题目录优先作为只读 JSON 资源随 APK 打包，放在现有 `resources/education/` 体系下；不在 Kotlin 里手抄课程正文。

### 6. 数据保留与继承

本增量必须满足：

- 不提升 Room schema 版本，不新增 migration；
- 不修改 `SleepDiaryEntry` 字段、UUID、`createdAtUtc`、`updatedAtUtc`；
- 不重算、覆盖或删除既有 `WeeklySummarySnapshot`；
- 不修改 Safety、Workspace、Education 五张用户状态表；
- 不改变 `BACKUP_3.1` 结构和 round-trip 语义；
- 旧异常日记行只跳过，不修复、不删除、不重写；原始数据仍是 source of truth；
- 新增的“关闭/冷却”只写本地 SharedPreferences，不进 Room、不进备份；
- 允许在当前 0.2.2 安装上覆盖升级，升级后两个月日记和既有学习记录保持不变。

### 7. 强制架构断言

- `domain.link` 不导入 Room、Treatment、Safety；
- `CognitiveLinkService` 不调用任何 repository 写方法；
- 计算建议前后，Diary、Safety、Weekly、Workspace、Education 五表内容必须完全相同；
- 新增建议逻辑不改变旧 `ContextualEducationMatcherTest` 的既有断言；
- 所有新增用户文案为中文，不新增英文 UI；
- Manifest 仍无 `INTERNET`、`ACCESS_NETWORK_STATE`、`MANAGE_EXTERNAL_STORAGE`。
