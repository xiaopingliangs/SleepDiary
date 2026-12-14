# Public UX 2.x — Education Topic Matching Rule Registry

状态：Public UX 2.x 设备预览合同。本注册表只定义确定性的、非临床的教育主题匹配；不定义诊断、治疗、风险或个人建议。

## 1. 输入

### DiaryNeutralSignal v1

- 窗口：从参考本地日期往前 6 天到参考日期，共 7 个本地日历日，含首尾。
- 候选记录：通过当前 `DiaryValidator` 硬校验的日记行。
- 估计睡眠时长：`trySleepAtLocal` 到 `finalAwakeningAtLocal` 的间隔，减去用户估计的 SOL 和 WASO。
- 日期顺序无效、校验失败、结果为负或无法表示：不产生值；跳过该行；不重写原始记录。
- 输出字段：`validDiaryDayCount`、`shortSleepDayCount`、`mostRecentShortSleepEntryId`、`mostRecentShortSleepDate`、`mostRecentShortSleepMinutes`、`lowQualityDayCount`、`mostRecentLowQualityEntryId`、`mostRecentLowQualityDate`、`mostRecentLowQualityScore`、`mostRecentLowQualityMinutes`。
- `shortSleep`：估计睡眠时长小于或等于 240 分钟。
- 240 分钟仅是匹配现有 V4 场景文案（“four hours”）的内容阈值；不显示给用户，不表示正常/异常、风险、诊断或治疗适用性。
- `lowQuality`：用户自己记录的 `sleepQuality` 为 1 或 2。它是用户主观评分，不是临床阈值；界面不说“睡眠差/异常”，只说“你给自己的睡眠质量评分较低”。

### LearningSignal v1

- `inProgressExperienceIds`
- `completedExperienceIds`
- `savedForReviewExperienceIds`
- `linkedNoteExperienceIds`：仅限用户明确把笔记关联到主题
- `beliefRatings`：预留；v1 为空；需要另行批准的数据合同

规则：

- 不读取笔记正文、Safety 或 Treatment 数据。
- Experience 级集合由 Education adapter 按现有 Experience 定义派生；linker 只接收结果集合。
- linker 不从阅读时长、点击、滚动位置或笔记文字推断信念或进度。

### TopicCatalog v1

- 随 APK 打包的只读元数据。
- 每个主题包含：`topicId`、`beliefId`、`experienceId`、`contentVersionId`、`contentIds`、`boundaryNotice`、`active`。
- 只引用现有内容 ID；不复制课程正文、标题或来源 locator；不引入新的医学说法。

## 2. 规则生命周期

- `ruleId` 稳定；`ruleVersion` 不可原地改写；退役规则保留记录。
- 规则必须确定性、版本化；不使用 AI、模糊匹配或运行时内容生成。
- 每条规则声明自己需要的信号；linker 只计算和传入所需信号。
- 注册表可以包含多条规则；只评估 active 规则。新增规则需要规格、内容和来源审查。
- 同一天在“今日”和“了解”合计最多展示一条建议；由 app shell 统一协调，linker 本身无状态。
- 按需评估；没有后台任务、推送、连续打卡。

## 3. 当前启用规则

### `RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_2`

状态：ACTIVE，版本 1.0。
取代：`RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_1`。

需要的信号：

- `DiaryNeutralSignal v1`
- `LearningSignal v1`

条件：

- 全局开关为开；
- `validDiaryDayCount >= 3`；
- `shortSleepDayCount >= 1`；
- `bad_night` 不在 `inProgressExperienceIds`；
- `bad_night` 不在 `completedExperienceIds`；
- `bad_night` 不在 `savedForReviewExperienceIds`；
- `bad_night` 不在 `linkedNoteExperienceIds`；
- `TOPIC-BAD-NIGHT` 不在最近 7 个本地日历日的关闭集合中。

输出：

- 0 或 1 条 `TOPIC-BAD-NIGHT` 的 `TopicSuggestion`；
- `reasonCodes`：`RECENT_SHORT_SLEEP`、`NO_SAVED_PROGRESS`；
- `action`：`OPEN_EXPERIENCE`；
- `dismissible`：true。

规则提供的说明：

> 过去 7 天你有 {validDiaryDayCount} 天记录，其中 {shortSleepDayCount} 天估计睡眠较少。你还没有保存过这个话题的学习进度。

UI 在显示时追加固定边界：

> 匹配只在本机完成，不会上传。这不是诊断，也不是治疗建议。

理由：

- 至少 3 个有效日记日提供最低限度的上下文；这不是临床阈值。
- v1 不包含复评提醒；复评是 Experience 内部的可选动作。
- 单晚是主观估计；规则只用它选择预编写主题，不评价用户。

### `RECENT_LOW_SUBJECTIVE_QUALITY_TO_COGNITIVE_EXPERIENCE_1`

状态：ACTIVE，版本 1.0。
优先级高于短睡眠规则；两条规则同时命中时，只返回这一条。

需要的信号：

- `DiaryNeutralSignal v1`
- `LearningSignal v1`

条件：

- 全局开关为开；
- `validDiaryDayCount >= 3`；
- `lowQualityDayCount >= 2`；
- `bad_night` 不在 `inProgressExperienceIds`；
- `bad_night` 不在 `completedExperienceIds`；
- `bad_night` 不在 `savedForReviewExperienceIds`；
- `bad_night` 不在 `linkedNoteExperienceIds`；
- `TOPIC-BAD-NIGHT` 不在最近 7 个本地日历日的关闭集合中。

输出：

- 0 或 1 条 `TOPIC-BAD-NIGHT` 的 `TopicSuggestion`；
- `reasonCodes`：`RECENT_LOW_QUALITY`、`NO_SAVED_PROGRESS`；
- `action`：`OPEN_EXPERIENCE`；
- `dismissible`：true。

规则提供的说明：

> 过去 7 天你有 {validDiaryDayCount} 天记录，其中 {lowQualityDayCount} 天你给自己的睡眠质量评分较低。你还没有保存过这个话题的学习进度。

UI 在显示时追加固定边界：

> 匹配只在本机完成，不会上传。这不是诊断，也不是治疗建议。

理由：

- 该规则只回应“用户自己觉得这几晚不理想”，不是客观睡眠分期或医学判断。
- 至少 2 个较低评分日，避免因为单独一晚就主动弹出话题。
- 同一主题仍受 7 天关闭、完成、收藏和笔记关联过滤。

## 4. 历史规则

`RECENT_SHORT_ESTIMATED_SLEEP_TO_COGNITIVE_EXPERIENCE_1` 已退役。它只使用最近一条有效日记，没有学习状态过滤。其 ID 不得复用。

## 5. 关闭与全局开关

- 全局开关：位于“我的”；只存本机；不进入 Room 或备份。
- 按主题关闭：本机时间戳映射；同一主题 7 个本地日历日内不再自动出现。
- 关闭不写 Education progress/choice/review/note/position，也不写 Diary/Safety/Treatment。
- 没有推送、后台提醒、连续打卡或完成压力。

## 6. 精度策略

- 日记：主观近似数据；用户说明只使用天数和粗粒度语言，不使用精确分钟。
- 规则：精确阈值和版本；使用固定夹具测试。
- 内容：精确 `contentVersionId`、`contentId`、来源引用和内容 hash；不在运行时改写。
- 界面：不对用户使用“灾难化思维”等标签；使用主题问题和中性说明。

## 7. 隔离与失败行为

- 只读：`DiaryNeutralSignal`、`LearningSignal`、`TopicCatalog`、本地开关/关闭偏好。
- 不读：笔记正文、Safety、Treatment、内容正文。
- 不写：Diary、Safety、Treatment、Education 用户状态。
- 失败关闭：信号缺失或无效、主题缺失或未激活 → 不显示建议；只记录诊断事件码；不向用户报错。
- 预留诊断事件码：`LINK_DIARY_SIGNAL_UNAVAILABLE`、`LINK_LEARNING_SIGNAL_UNAVAILABLE`、`LINK_TOPIC_UNAVAILABLE`、`LINK_RULE_INVALID`。
- 评估不得依赖 Activity 或进程常驻。

## 8. 隐私

- 所有匹配在本机完成。
- 无遥测、分析、上传、账号或云服务。
- 说明中标明来源期间，并声明不是诊断或治疗建议。
- 本地关闭/开关状态不进入完整备份，与现有情境偏好一致。
