# 认知联动增量 v1 — 设计与实现合同

状态：已批准进入实现；Step 1（纯逻辑）和 Step 2（只读 adapter + 主题目录）已完成。
基线：App 0.2.2、单 `:app`、Room 7、`BACKUP_3.1`、CBT-I Protocol `NONE`。
目标：在现有 Public Edition 上增量加入“教育主题匹配”，不做治疗，不改数据库结构。

## 1. 已批准的边界

- 认知层只做 **L2：信念觉察与自我反思**；L3 个性化认知重构/行为实验留给 Treatment Edition。
- 允许根据有效日记的中性事实和用户明确的结构化学习状态，匹配至多一条**预编写**教育主题。
- 不读取笔记正文、Safety 或 Treatment 数据；不生成个人建议、诊断、风险判断或治疗决定。
- 不写 Diary、Safety、Treatment 或 Education 用户状态；只允许写本地“关闭/冷却”偏好。
- 所有新增用户文案使用中文；暂不引入英文 UI 或双语切换。
- 内容来源和许可仍按现有 Education 规则；本增量不新增医学说法。

## 2. 精度原则

| 层 | 精度 | 做法 |
|---|---|---|
| 睡眠日志 | 大概 | 主观估计、允许缺失、不显示伪精确；不把单晚当测量结果 |
| 联动规则 | 精确 | 固定 `ruleId`/版本/阈值/输入输出，确定性、可测试、无 AI |
| 认知内容 | 精确 | 固定 content ID、内容版本、来源定位、边界说明 |
| 用户界面 | 大概 | 只说“最近有几晚睡得较少”，不显示精确分钟或“灾难化思维”标签 |

## 3. 联动结构

```text
Diary Core ── DiaryNeutralSignal v1 ──┐
Education User State ── LearningSignal v1 ──┼──> CognitiveLinkService ──> 0..1 TopicSuggestion
TopicCatalog v1 ──────────────────────┘
```

- `CognitiveLinkService` 是纯函数：不读时间、不写数据库、不调用 repository。
- `DiaryNeutralSignal` 由组合层 adapter 用现有 `ContextualEducationMatcher.estimatedSleepDurationMinutes` 构造。
- `LearningSignal` 只包含明确进度、完成、收藏复习、明确笔记关联和预留的信念评分；不读正文。
- `TopicCatalog` 只保存主题 ID、Experience ID、content ID 和边界说明；不复制课程正文、标题或来源 locator。

## 4. 第一条规则

```text
Rule: RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_2
Version: 1.0
Supersedes: RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_1

条件：
  enabled = true
  最近 7 个本地日历日内有效日记天数 >= 3
  其中至少 1 天估计睡眠时长 <= 240 分钟
  bad_night 不在 inProgressExperienceIds
  bad_night 不在 completedExperienceIds
  bad_night 不在 savedForReviewExperienceIds
  bad_night 不在 linkedNoteExperienceIds
  TOPIC-BAD-NIGHT 不在当前 7 天关闭集合

输出：
  0 或 1 条 TOPIC-BAD-NIGHT 建议
  reasonCodes = [RECENT_SHORT_SLEEP, NO_SAVED_PROGRESS]
```

用户说明：

> 过去 7 天你有 X 天记录，其中 Y 天估计睡眠较少。你还没有保存过这个话题的学习进度。
>
> 匹配只在本机完成，不会上传。这不是诊断，也不是治疗建议。

240 分钟只是内容匹配阈值，不是医学正常/异常阈值；界面不显示精确分钟。

### 4.1 第二条规则：主观质量触发

用户的最近数据里，估计睡眠大多在 6.4–7.3 小时，240 分钟阈值几乎不会触发。因此增加一个不使用精确时长的规则：

```text
Rule: RECENT_LOW_SUBJECTIVE_QUALITY_TO_COGNITIVE_EXPERIENCE_1
Version: 1.0
Priority: 高于短睡眠规则

条件：
  enabled = true
  最近 7 个本地日历日内有效日记天数 >= 3
  其中至少 2 天 sleepQuality <= 2
  学习状态排除、关闭/冷却与短睡眠规则相同

输出：
  0 或 1 条 TOPIC-BAD-NIGHT 建议
  reasonCodes = [RECENT_LOW_QUALITY, NO_SAVED_PROGRESS]
```

说明：

> 过去 7 天你有 X 天记录，其中 Y 天你给自己的睡眠质量评分较低。你还没有保存过这个话题的学习进度。

`sleepQuality` 是用户自己的 1–5 主观评分，不是临床阈值；界面不说“睡眠差/异常”，只说“你给自己的评分较低”。两条规则同时命中时，只返回一条，质量规则优先。

## 5. 第一条主题

```text
topicId = TOPIC-BAD-NIGHT
beliefId = BELIEF-BAD-NIGHT-CATASTROPHIC-1
experienceId = bad_night
contentVersionId = PUBLIC_EDUCATION_CONTENT_1.0-CANDIDATE
contentIds = SCENE-CH05-CARD1, COGNITIVE-EXERCISE-CH05-CARD1,
             CONTENT-BLOCK-CH05-CARD1-DETAIL
```

标题继续取现有 `EducationExperienceDefinitions` 的 Experience 标题；不在 TopicCatalog 重复。

## 6. 数据保留与继承

本增量必须满足：

- 不提升 Room schema 版本，不新增 migration；
- 不修改 `SleepDiaryEntry` 字段、UUID、`createdAtUtc`、`updatedAtUtc`；
- 不重算、覆盖或删除既有 `WeeklySummarySnapshot`；
- 不修改 Safety、Workspace、Education 五张用户状态表；
- 不改变 `BACKUP_3.1` 结构和 round-trip 语义；
- 旧异常日记行只跳过，不修复、不删除、不重写；
- 新增的“关闭/冷却”只写本地 SharedPreferences，不进 Room、不进备份；
- 允许在当前 0.2.2 安装上覆盖升级，升级后约两个月日记和既有学习记录保持不变。

## 7. 代码级实现顺序

1. `domain.link` 纯逻辑 + `CognitiveLinkServiceTest`（本轮）。
2. `DiaryNeutralSignalAdapter`、`LearningSignalAdapter`、`TopicCatalogLoader` + 测试。
3. `ContextualEducationPreference` 增加按主题关闭/7 天冷却 + 测试。
4. `PublicSleepDiaryApp`、`PublicShell`、`PublicEducationExperience` 接线。
5. 更新 `PublicShellTest`：3 天有效记录夹具、关闭测试；不删除断言。
6. 真机覆盖安装验证两个月数据、`BACKUP_3.1`、离线与无障碍。

## 8. 本轮第 1 步范围

新增：

```text
domain/link/CognitiveLinkVersions.kt
domain/link/DiaryNeutralSignal.kt
domain/link/LearningSignal.kt
domain/link/TopicCatalog.kt
domain/link/TopicSuggestion.kt
domain/link/CognitiveLinkRule.kt
domain/link/CognitiveLinkService.kt

test/domain/link/CognitiveLinkServiceTest.kt
test/domain/link/TopicCatalogTest.kt
```

不做：

- 不接 UI；
- 不改现有 `ContextualEducationMatcher`；
- 不改 Room、DAO、migration、Backup；
- 不新增资产文件；
- 不做 adapter、preference、catalog loader、诊断日志、英文支持。

## 9. 验收

- 纯逻辑测试覆盖：禁用、有效天数不足、无短睡眠、正常命中、四种学习状态排除、关闭排除、主题不存在/未激活、来源缺失、阈值越界、窗口不匹配、确定性、输入不变。
- 不新增数据库 schema 文件。
- `testDebugUnitTest` 通过；不删除失败测试、不放宽断言。
- 完成后停下，等待确认再进入第 2 步。

## 10. 当前进度

- Step 1：`domain.link` 纯逻辑 + 18 个单元测试，完成。
- Step 2：`DiaryNeutralSignalAdapter`、`LearningSignalAdapter`、`TopicCatalogLoader`、主题目录 JSON + 15 个测试，完成。
- Step 3：`ContextualEducationPreference` 按主题关闭与 7 天冷却 + 6 个测试，完成。
- Step 4：UI 接线 + “不用了” + 关闭后重算 + UI 测试，完成。
- Step 5：增加主观质量触发规则（`sleepQuality <= 2`，7 天内至少 2 天）+ 测试，完成。
- 当前测试总数：553，0 failures/errors/skips；`assembleDebug` 通过。
- 下一步：真机覆盖安装与两个月数据/备份验证。
