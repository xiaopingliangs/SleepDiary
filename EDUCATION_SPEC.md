# SleepDiary Public Edition v1.0 — Education Specification

状态：P0 FROZEN；P1.5 内容模型补充见第 14 节
边界：Education only；不是诊断或治疗
目标数据版本：`EDUCATION_DATA_1.0`

## 1. 目标

Education 系统提供低负担、可追溯、完全离线的睡眠知识和 CBT-I 概念教育。用户可以按需阅读、明确保存进度、标记稍后复习并写下自己的记录。

Education 不判断治疗适用性，不改变 TreatmentState，不创建计划。Public UX 2.0 仅允许独立的窄范围本机规则读取有效日记中性事实和用户明确的结构化学习状态，并匹配至预先写好的 Experience；规则不生成新内容或个人建议，不读取自由文本、Safety 或 Treatment 数据，详见 `CONTEXTUAL_EDUCATION_RULES.md`。

## 2. 内容层级

```text
EducationCatalog
└── EducationModule
    └── EducationContentItem
        ├── summary
        ├── content blocks
        ├── boundary notice
        └── source references
```

### EducationModule

用于组织主题，例如：

- 睡眠日记与主观估计；
- 睡眠基本知识；
- CBT-I 概念概览；
- 睡眠担忧与认知教育；
- 放松和睡前缓冲；
- 长期维持与何时寻求专业帮助。

模块顺序仅用于导航，不代表治疗顺序。用户可以任意进入，不要求解锁。

### EducationContentItem

每项必须包含：

```text
contentId
contentVersionId
moduleId
locale
title
summary
contentBlocks
boundaryNotice
sourceRefs
contentHashSha256
```

内容块只允许展示、列表、一般性示例和来源说明。不得嵌入可执行睡眠计划或个人建议。

## 3. Content IDs

- ID 全局稳定、区分大小写、发布后不得复用；P1.5 结构 manifest 的格式为 `[A-Z][A-Z0-9_-]{2,127}`。历史 1.0 ID 继续有效，不重写。
- 同一主题的非语义性文字修正可以保留 contentId 并升级 content version；
- 医学含义、目标或适用范围改变时创建新 contentId；
- 删除的 ID 永久保留在历史 registry，标记 retired，不分配给其他内容；
- progress、notes、bookmarks 和 export 均引用 contentId + contentVersionId。

现有候选 ID：

```text
COG-01
COG-SAFETY-01
ARO-01
REL-01
COG-03
MAINT-01
```

这些 ID 可以作为初始 registry 的稳定 ID，但现有六项内容不自动等同于完整 CBT-I 教育课程。

新 ID 使用大写 ASCII、数字和连字符，长度 3–64；不得包含用户信息或本地化标题。

## 4. Content versioning

### EducationContentVersion

```text
versionId
locale
releasedAtUtc
contentHashSha256
sourceRegistryVersion
includedContentIds
```

规则：

- 已发布内容版本不可原地改写；
- 任何内容文字、来源、边界声明或排序改变都生成新 hash；
- 影响含义或安全边界的变化升级内容版本；
- 历史版本 manifest 保留，确保旧 progress/record 可解释；
- Education version 与 App、Room、Backup、Treatment protocol 独立；
- 内容版本升级不自动清除或复制用户进度。

`EDUCATION_TEXT_1.0` 可作为现有内容迁移输入；Public Edition 正式发布前应统一命名为明确的 Education content version，并保留历史映射。

## 5. Sources

每个内容项至少包含一个 SourceRef：

```text
sourceId
role
titleOriginal
titleChinese
publisher
publicationYear
editionOrVersion
locator
officialUrl?
usage
```

`role` 至少区分：

- `EDUCATION_PRIMARY`
- `SAFETY_CONTEXT`
- `EVIDENCE_SUPPORT`
- `LOCALIZATION_CONTEXT`

规则：

- 来源存在不等于授权形成治疗算法；
- 页码、章节或表格定位必须可核对；
- 中文内容标识为项目独立表述，不冒充官方译本；
- 官方链接只能由用户主动交给系统浏览器；
- App 本身不申请 INTERNET 权限；
- 未确认许可的量表、问卷或长篇原文不得复制进 App；
- 来源或内容审查未完成时，对应内容不得进入 Public release manifest。

## 6. Education boundaries

Education 可以：

- 解释一般睡眠知识；
- 解释 CBT-I 包含哪些常见组成；
- 说明专业人员在安全和治疗计划中的作用；
- 使用不针对个人的示例；
- 鼓励用户在需要时向医生提问；
- 根据有效日记的中性事实和用户明确的结构化学习状态，匹配至多一条预编写教育主题；该匹配不是“最适合你的”排序、个性化推荐、诊断或治疗决定。

Education 不可以：

- 根据用户数据对内容做“最适合你的”排序、评分或个性化推荐；
- 读取笔记正文、Safety 或 Treatment 数据来匹配内容；
- 根据匹配结果写入 Treatment 或改变学习状态；
- 给出个人睡眠窗口、时间、阈值或调整量；
- 宣称用户适合或不适合 CBT-I；
- 把完成课程解释为完成治疗；
- 从用户笔记推断病情、风险或治疗依从性；
- 写入任何 Treatment 表。

## 7. User progress

### EducationProgress

目标持久字段：

```text
contentId
contentVersionId
state
updatedAtUtc
completedAtUtc?
educationDataSchemaVersion
```

状态：

```text
IN_PROGRESS
COMPLETED
```

无记录表示 `NOT_STARTED`，不在数据库保存默认行。

写入规则：

- 打开、浏览、滚动或返回不写 progress；
- 用户明确点击“保存进度”才写 IN_PROGRESS；
- 用户明确点击“标记完成”才写 COMPLETED；
- 用户可以撤销完成，操作必须明确且保留一致时间语义；
- 不自动按阅读时长或滚动比例判断完成；
- 不产生分数、百分比奖励、连续天数或排行榜；
- progress 不触发推荐或治疗状态变化。

## 8. Notes and records

用户文字继续保存在 WorkspaceRecord。EducationRecord 只保存结构化关联：

```text
id
workspaceRecordId
contentId
contentVersionId
promptId?
recordKind
createdAtUtc
educationDataSchemaVersion
```

允许的初始 recordKind：

```text
NOTE
REFLECTION
QUESTION_FOR_CLINICIAN
PERSONAL_REMINDER
```

规则：

- 文字由用户明确保存；
- 未保存草稿不进入 Room 或 backup；
- 用户文字不被自动解释；
- `QUESTION_FOR_CLINICIAN` 只是用户准备的问题，不代表医生意见；
- 修改正文沿用 WorkspaceRecord revision 和并发校验；
- 不复制正文到 EducationRecord；
- 旧 WorkspaceRecord 保持无关联，不根据 title/body 猜测。

## 9. Bookmarks and review

UI 使用“稍后复习”或“收藏”，持久模型为 EducationReviewState：

```text
contentId
contentVersionId
reviewState
updatedAtUtc
reviewedAtUtc?
educationDataSchemaVersion
```

状态：

```text
SAVED_FOR_REVIEW
REVIEWED
```

规则：

- 必须由用户明确设置；
- 无记录表示未收藏；
- 不根据时间、日记或统计自动加入复习；上下文教育匹配与复习队列完全独立；
- 不产生推送或后台提醒；
- “Review”仅指复习教育内容，不是临床审核。

## 10. Education export

Education export 是用户主动创建的独立 JSON 文件，格式版本：`EDUCATION_EXPORT_1.0`。

模型包含：

```text
exportFormatVersion
educationDataSchemaVersion
exportedAtUtc
contentVersionDescriptors
progress
reviewStates
educationRecords joined with WorkspaceRecord content
```

规则：

- 默认不包含 Diary、Safety、Treatment、InputSnapshot 或 LocalExecutionState；
- 显示导出预览和记录数量；
- 由用户通过 SAF 选择保存位置；
- MIME type 使用 `application/json`，UTF-8 编码；
- 文件为明文时必须提示隐私；
- 取消或写入失败不得显示成功；
- export 不具有恢复整个 App 的权限；
- 完整恢复使用 BACKUP_3.1；
- Diary CSV 和 PNG 不加入 Education notes。

## 11. Privacy and local-only behavior

- 所有 progress、bookmark 和 note 默认只在 Room；
- 无账号、云同步、遥测或远程内容服务；
- 不记录阅读时长、点击轨迹、滚动位置或搜索历史；
- 官方链接只在用户点击时交给系统浏览器；
- 分享或导出前由用户选择明确的数据范围；
- Education 自由文本视为敏感个人数据。

## 12. Accessibility and interaction

- 主要触摸目标至少 48dp；
- 支持字体放大和 TalkBack；
- 标题、正文、来源和按钮有清晰语义顺序；
- 不使用只靠颜色表达状态；
- progress 和 bookmark 操作有明确、可撤销状态；
- 不使用连续打卡、奖励动画、羞耻或失败文案；
- 夜间不主动提醒用户打开 Education。

## 13. Required tests

- content ID/version/hash 唯一且稳定；
- 每项来源存在并具有 locator；
- 未明确操作时阅读不写数据库；
- progress 明确保存、完成、撤销和重启保持；
- bookmark 明确保存、取消和重启保持；
- note 保存、编辑、并发冲突和关联读取；
- 旧 WorkspaceRecord 不被自动关联；
- Education 操作不改变 Diary、Safety 或 Treatment；
- BACKUP_3.1 round-trip 和旧格式恢复；
- Education export 精确范围、escaping、取消和失败；
- 大字体、TalkBack、返回和配置变化；
- Manifest 继续无禁止权限。

## 14. P1.5 V4 覆盖与静态交互模型补充

本节补充静态内容表达能力，不改变 P0 用户状态、Room、导航或备份约束。

### 14.1 内容层级

静态 registry 必须能表达：

```text
Course → KnowledgeMap → Chapter → Scene
                                  ├── CONTENT_BLOCK / layered explanation
                                  ├── CHOICE: transient Preview → explicit Commit
                                  ├── SIMULATOR / ANALYZER / CHECKLIST child units
                                  ├── COGNITIVE_EXERCISE (five steps)
                                  ├── REFLECTION / NOTE_PROMPT
                                  ├── REVIEW_ITEM / BOOKMARK concept
                                  └── sourceRefs / claimRefs
```

内容节点有稳定 ID、不可变内容版本、locale、顺序、父子关系、来源与 claim 引用、payload 和逐节点 SHA-256。manifest 另有 schemaVersion、contentVersionId、sourceRegistryVersion、node 列表及规范化内容 hash。每个 locale 独立校验；翻译不隐式改变原语言版本。

### 14.2 交互内容边界

- 选择内容的 Preview 只能是临时展示；离开、返回或重新打开不得视为用户已选择。
- 只有明确 Commit 操作才能形成未来的 EducationRecord；P1.5 不实现写入。
- Commit 仅记录用户在教育场景中的明确选择，不驱动个性化推荐、处方、睡眠时程或 Treatment 状态。
- 展开通俗/专业解释、知识地图定位、场景顺序、现实例子、复习和书签概念可作为静态结构表达；只有满足 Public 内容分类和来源审查的单元才可进入候选清单。
- 五步认知结构和用户自写提示可以作为通用学习/反思界面；不得自动判断答案正确性或推断疾病。
- P1.5 manifest 的 `commit.persistedAs = EducationRecord` 是 Education 逻辑记录类别，不是 Room 表名；CHOICE 实际持久化为 `EducationCommittedChoice`，用户文字才由 WorkspaceRecord + EducationRecord 关联保存。

### 14.3 P1.5 候选记录

`V4_PUBLIC_CONTENT_MATRIX.md` 是逐逻辑单元的审查记录。由 `CBTI-Learning-Game-V4.html` 静态迁移出的候选 manifest 使用 `EDUCATION_CONTENT_SCHEMA_1.1`；完整计数、分类、hash 和排除理由见该矩阵及 `EDUCATION_CONTENT_ARCHITECTURE.md` 第 11 节。

候选不等于公开发布许可。不得将未通过来源许可、临床边界和逐条内容审查的节点标为发布完成；被排除单元不得以隐藏入口或导出包形式提供。

## 15. P2A durable user data — frozen contract

Education 的静态版本描述、持久用户状态、用户自由文本和非必要遥测相互分离。P2A 冻结合同中的 Room 字段/键、Preview → Commit、版本演进、复位/删除、EducationExport_1.0 与 BACKUP_3.1 语义，见 `EDUCATION_USER_DATA_CONTRACT.md`。实现中不得将 P1.5 的逻辑 `persistedAs` 字段解释为单一物理表。

冻结的 P2B 目标为 Room 7 中五张教育用户状态表；EducationContentVersion 仍为 packaged registry 描述符，EducationExport 为临时投影。BACKUP_3.1 兼容导入 BACKUP_1.0–3.0；旧格式中的教育状态恢复为空，绝不从 WorkspaceRecord 推断。未知版本 ID 与已知 ID 的 manifest hash 不匹配须在写库前分别报兼容 App 错误和内容版本不兼容，不能误报损坏。CBT-I Protocol 继续 `NONE`，Education 不触发治疗或个性化建议。

## 16. Public UX 2.0 Experience presentation

The default Education landing page is a low-pressure “了解睡眠” home. It offers four authored native Experiences, an optional Knowledge Map, saved review, and resume only when a packaged resume position exists. The home does not show chapter/scene/node counts, completion percentages, streaks, or mastery scores.

`EducationExperienceDefinitions` is a presentation-only composition layer over the unchanged packaged registry. Initial mappings are:

| Experience | Existing registry IDs |
|---|---|
| CBT-I 到底是什么？ | `SCENE-PROLOGUE-WHAT`, `KNOWLEDGE-VAULT-WHAT-IS-CBTI` |
| 一晚睡差，第二天真的一定完了吗？ | `SCENE-CH05-CARD1`, `COGNITIVE-EXERCISE-CH05-CARD1`, `CONTENT-BLOCK-CH05-CARD1-DETAIL` |
| 为什么越努力睡，反而越清醒？ | `SCENE-CH05-CARD8`, `COGNITIVE-EXERCISE-CH05-CARD8`, `CONTENT-BLOCK-CH05-CARD8-DETAIL` |
| 为什么固定起床时间这么重要？ | `SCENE-CH01-WHY-MORNING`, `COGNITIVE-EXERCISE-CH01-WHY-MORNING`, `CONTENT-BLOCK-CH01-WHY-MORNING-DETAIL`, `SCENE-CH01-PLAN` |

The authored renderer selects which existing fields to show and when. It does not display `classification`, node kind, schema labels, or raw JSON as user content. Professional detail and sources are revealed only when requested. The first three experiences use concise scenario explanations and optional reflection; the fourth uses the existing hypothetical V4 choice set and visibly states that it is not an individual schedule or instruction. Preview remains in-memory, gives neutral feedback, can be discarded/replaced, and is saved to `EducationCommittedChoice` only after “就是这个”. Explicit “完成” is the only progress-completion action; opening, scrolling, and resume-position updates do not complete content.

This UX layer does not revise V4 text, registry IDs, hashes, sources, classification, schema, Room, or backup contracts. The legacy renderer remains reachable only through the optional Knowledge Map. V4 public release/licensing clearance remains separately blocked pending review.

## 17. Contextual education boundary

Today and Understand may show at most one optional pre-authored Experience suggestion derived from valid diary neutral facts and explicit structured learning state. The matcher is read-only, deterministic, versioned, has a local opt-out, and does not read free-text notes, Safety, or Treatment. It does not add review items or write Education progress. Exact matching behavior is in `CONTEXTUAL_EDUCATION_RULES.md`.

## 18. Education topic matching boundary

Education may run the deterministic rule registry defined in `CONTEXTUAL_EDUCATION_RULES.md`.

Inputs: `DiaryNeutralSignal v1`, `LearningSignal v1`, `TopicCatalog v1`.

Output: 0 or 1 `TopicSuggestion`.

Boundaries:

- pre-authored content only; no runtime generation or paraphrase;
- structured signals only; no free-text analysis;
- no Safety/Treatment reads;
- no writes to Diary/Safety/Treatment/Education user state;
- at most one suggestion per local day across Today and Understand;
- dismissible; local opt-out; no push;
- deterministic, versioned, testable.

`TopicCatalog` references existing content IDs and `sourceRefs`; it does not introduce new medical claims or copy content bodies.

## 19. Belief self-rating boundary

Education may offer an optional before/after belief self-rating for an authored Experience. The first supported beliefs are `BELIEF-BAD-NIGHT-CATASTROPHIC-1` for `bad_night`, `BELIEF-SLEEP-EFFORT-1` for `sleep_effort`, and `BELIEF-MORNING-EARLY-1` for `morning_time`.

- The user sees five vague labels: 完全不相信、比较不相信、一半一半、比较相信、非常相信.
- Only the label is shown; the stored 1–5 value is never displayed as a score, percentage, delta or grade.
- Before and after ratings are optional; the user can skip without affecting reading, progress, review or completion.
- Only an explicit label selection writes a rating; opening, previewing, scrolling or inferred behavior never writes.
- A rating never changes Treatment, Safety, Diary, Weekly, progress, review, note or position data.
- The UI may show the user's own before/after labels in the Experience and in a “我的信念记录” summary on the Understand home, but must not judge improvement or recommend a treatment action.
- The summary appears only when at least one rating exists; it lists only rated topics and never shows a numeric score, delta, rank or trend.
- Rating rows use `EDUCATION_DATA_1.1`; the full backup is `BACKUP_3.2` and the Education export is `EDUCATION_EXPORT_1.1`. Legacy backups restore ratings empty.
- The UI must not expose an integer, score, trend, streak or comparison rank.
