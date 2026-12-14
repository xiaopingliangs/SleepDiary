# SleepDiary Public Edition v1.0 — Product Specification

状态：P0 FROZEN
目标发布：SleepDiary Public Edition v1.0
当前实现基线：Git `58b0bd2a6ee0a1688dfb2c365e1c05cda6fb6eb2`、App/SPEC 0.2.2、Room 6、BACKUP_3.0
治疗协议：`CBT-I Protocol = NONE`

本文件定义 Public Edition 的产品边界。它不启用 CBT-I 治疗，不替代现有 Diary、Safety、Weekly、Backup 数据语义，也不授权实现任何治疗算法。

## 1. 产品定位

SleepDiary Public Edition 是一个完全离线、以主观估计为基础的睡眠日记、趋势查看和睡眠教育工具。

它帮助用户：

- 快速记录每日睡眠情况；
- 查看一段时间内的中性统计；
- 按需阅读睡眠知识和 CBT-I 概念教育；
- 保存个人笔记、学习进度和稍后复习项目；
- 主动导出或备份自己的数据。

它不是诊断工具、医疗器械、自动治疗程序、数字处方或 AI 医疗顾问。

## 2. 目标用户

目标用户是希望在自己的 Android 设备上离线记录睡眠、了解一般睡眠知识并保留个人学习记录的成年人。

Public Edition：

- 不判断用户是否患有失眠或其他疾病；
- 不判断用户是否适合 CBT-I；
- 不以填写问卷、记录天数或统计结果自动启动治疗；
- 不要求账号、联网、可穿戴设备或云服务；
- 不要求用户在夜间查看时间或设备。

未成年人仍可使用普通睡眠日记和教育内容，但 Public Edition 不提供任何成人 CBT-I 治疗算法。

## 3. 核心边界

### 3.1 允许

- 保存现有 SleepDiaryEntry 八个核心构念和可选 comment；
- 显示原始日记和中性历史统计；
- 显示已有 WEEKLY_1.0 周总结；
- 显示最近 7 天或 14 天的只读实时中性平均；
- 展示一般睡眠教育和 CBT-I 概念说明；
- 保存用户明确提交的学习进度、书签/稍后复习状态和个人文字记录；
- 通过系统 Storage Access Framework 主动导出、备份和恢复；
- 通过系统浏览器打开用户主动选择的官方来源链接；
- 根据有效日记的中性事实和用户明确的结构化学习状态，匹配至多一条预编写的教育主题；匹配结果不是个人建议、诊断、风险判断或治疗决定。

### 3.2 禁止

- 诊断失眠、OSA、情绪障碍或其他疾病；
- 生成综合睡眠分数、风险等级、好坏评价、改善率或排名；
- 根据日记、Safety、学习进度或笔记生成个人建议；
- 计算或展示治疗用 TST、SE、睡眠机会、睡眠窗口或治疗依从性；
- 创建、确认、激活或调整 TreatmentPlan；
- 改变建议上床时间、固定起床时间或在床时长；
- 执行睡眠限制、睡眠压缩、刺激控制处方或治疗例外；
- 因阅读教育内容或完成学习任务改变 TreatmentEpisode/TreatmentState；
- 使用 AI 分析个人数据或输出医疗建议；
- 自动上传、同步、遥测、广告或后台联网。

例外：`CONTEXTUAL_EDUCATION_RULES.md` 定义的“教育主题匹配”。它只能从预编写主题中选择至多一条教育内容，不得生成个人建议、诊断、风险判断或治疗决定；不得读取笔记正文、Safety 或 Treatment 数据；不得写入 Treatment 或改变学习状态。

### 3.3 主观睡眠质量字段

现有 `sleepQuality` 是用户自己选择的 1–5 主观回答，不是 App 生成的睡眠分数。

Public Edition 可以原样显示该回答及其中性算术平均，但不得：

- 转换成百分制或综合分；
- 设置正常/异常或好/坏阈值；
- 使用颜色、箭头或文案评价趋势；
- 据此生成建议或治疗决定。

### 3.4 教育主题匹配

Public Edition 可以运行一个确定性、版本化的教育主题匹配规则，从有效日记的中性事实和用户明确的结构化学习状态中，选择至多一条预编写的教育主题。该匹配：

- 不读取笔记正文、Safety 或 Treatment 数据；
- 不生成新内容、不生成个性化建议、不做诊断或风险判断；
- 不改变 Diary、Safety、Treatment 或 Education 用户状态；
- 必须可关闭、可忽略、无推送；
- 同一天在 Today 和“了解”合计最多展示一次；
- 规则、输入、输出和版本见 `CONTEXTUAL_EDUCATION_RULES.md`。

“结构化学习状态”仅指用户明确提交的进行中/已完成进度、收藏复习、笔记关联和信念自评；不包括阅读时长、点击轨迹、停留时间，也不包括对笔记正文的自动分析。

## 4. 首次启动

首次安装或 `hasCompletedOnboarding=false` 时不显示阻塞式引导。首次打开直接进入当天日记流程：当天已有记录时打开该记录供查看或修改，没有记录时开始创建当天记录。无需先完成说明页、安全问询、治疗引导、评估、注册或登录。

原有三页一般说明保留在“我的 / 使用说明”中，作为可选内容。用户可以随时打开或退出；只有明确完成全部说明页时才将 `hasCompletedOnboarding` 持久化为 true。该字段不控制启动路由，也不会因值为 false 而重播或阻挡日记流程。

1. **本机与隐私**：数据默认只在设备私有存储；只有主动导出、分享或打开系统浏览器时才离开 App。
2. **估计即可**：睡眠日记记录主观估计，不要求精确，不建议在夜间查看手机、手表、手环或其他设备。
3. **Public Edition 边界**：可使用 Today、Sleep、Education、Me；Education 是一般知识，不是治疗建议，当前不启用 CBT-I 治疗。

Public Edition 首次启动：

- 不要求注册、登录或联网；
- 不启动 TreatmentEpisode；
- 不自动打开治疗适用性或安全准入流程；
- 不把旧 SafetyAssessment 解释为治疗授权。

现有 Safety 数据继续保存和备份，不因 Public Edition 升级而删除。Safety 在 Public Edition 中不驱动治疗状态。

## 5. 再次启动

每个本地日历日的首次真实启动按 P4 日记优先规则进入当天日记；该日自动入口已使用后，同一天后续启动进入 Today。Activity 重建、旋转、进程状态恢复和从外部应用返回不视为新的启动。

启动后进入 Today：

- 今天无记录：显示简洁的记录入口；
- 今天已有记录：显示已保存状态以及查看/修改入口；
- 读取失败：显示明确重试状态，不假装数据库为空；
- 不自动弹出问卷、教育内容、评分、统计或治疗提示；
- 不因漏记、未学习或未完成书签制造失败感。

`hasCompletedOnboarding` 仅记录用户是否完成过可选的三页说明，不影响上述启动规则。

## 6. 四个主要区域

### 6.1 Today

负责当天日记状态和填写流程：

- 新建今天的记录；
- 查看或修改已保存记录；
- 保存事务和回读失败时保留输入；
- 提供前往 Sleep 的轻量入口。

Today 不显示治疗指标、治疗计划、睡眠评分或个性化建议。

### 6.2 Sleep

负责原始历史记录和中性统计：

- 按日期查看和编辑日记；
- 无记录日期使用中性说明；
- 显示 WEEKLY_1.0 周总结；
- 显示最近 7/14 天实时平均；
- 缺失日期不按 0 计算；
- TIB 必须明确为在睡觉位置的时长，不等于睡眠时长。

Sleep 不提供月度疗效报告、改善百分比、TST、SE 或治疗窗口。

### 6.3 Education

负责睡眠知识和 CBT-I 概念教育：

- 内容目录与主题详情；
- 双语来源名称、用途和精确来源定位；
- 用户明确保存的学习进度；
- 书签/稍后复习；
- 与内容关联的本地个人记录；
- 用户主动导出 Education 数据。

打开、滚动或停留不自动记录完成。Education 不读取日记后生成定制内容，不写入 Treatment 数据。

### 6.4 Me

负责用户主动管理的数据和说明：

- 通用个人记录；
- 完整 JSON 备份与替换恢复；
- 睡眠日记 CSV；
- Education 导出；
- 就诊摘要；
- 运行检查与问题报告：只读版本/计数/健康检查，用户主动生成并导出明文 JSON；
- 隐私说明、方法与依据、术语、版本信息；
- 历史兼容数据说明。

所有导出都必须由用户主动选择目标位置或第三方 App。

## 7. Included features

- 当前日记录入、校验、事务保存、回读和历史编辑；
- 中性周总结和最近 7/14 天统计；
- 版本化 Education 内容目录；
- 明确提交的 Education progress；
- 书签/稍后复习；
- 关联内容的个人记录和现有通用 WorkspaceRecord；
- 完整备份、旧版本恢复、CSV、现有隐私受限分享；
- 本机运行检查与用户主动问题报告；
- 完全离线运行和系统浏览器官方链接。

## 8. Excluded features

- Treatment UI 或 Treatment 导航；
- 基线准入、治疗指标、计划、周度治疗调整；
- 睡眠限制、睡眠压缩、刺激控制处方；
- 治疗 Safety 路由、治疗例外和恢复决定；
- 个体化 CBT-I 建议；
- 药物建议；
- AI 分析、聊天或医疗建议；
- 云同步、账号、广告、分析、遥测和可穿戴设备；
- 无边界或 AI 自动教育推荐、内容评分、学习连续打卡和奖励；Public UX 2.0 仅保留 `CONTEXTUAL_EDUCATION_RULES.md` 定义的确定性教育主题匹配。该匹配最多一条、可关闭，不生成个人建议、诊断或治疗决定。

## 9. 发布条件

Public Edition v1.0 发布前必须：

- 完成对应 Public Requirements Matrix；
- Room 和完整备份迁移通过旧版本实测；
- 所有持久化用户数据可导出并恢复；
- Education 内容、来源、许可和中文语义完成复核；
- Manifest 无 INTERNET、ACCESS_NETWORK_STATE、MANAGE_EXTERNAL_STORAGE；
- 自动化测试和目标 Android 真机验收通过；
- `CBT-I Protocol` 仍显示 `NONE`；
- UI 中不存在任何可启动 Treatment 的入口。

## Public UX 2.0 contextual education

An optional, deterministic education topic matching rule may use valid diary neutral facts and explicit structured learning state to select at most one pre-authored Education Experience. The estimate may be labeled only `估计睡眠时长`; it is never called actual/measured sleep duration. The rule does not read free-text notes, Safety, or Treatment data. The bounded rule, user opt-out, invalid-row behavior, and non-clinical content-match boundary are defined in `CONTEXTUAL_EDUCATION_RULES.md`. The match cannot feed treatment metrics, schedules, diagnosis, Safety, or Treatment state.

## Public UX 2.0 — 当前设备预览合同

本节补充并覆盖与当前可用体验冲突的 P0 页面描述；Room 7、`BACKUP_3.1`、Education 持久状态及 `CBT-I Protocol = NONE` 不变。

- 固定底部区域为“今日 / 历史 / 了解 / 我的”，每项为图标和一个文字标签。
- 今日只显示当日状态和日记入口，不重复提供历史、统计或教育导航。
- 已保存日记默认只读；“更正明显错误”需要用户主动进入并确认后才打开编辑表单。
- 历史包含日记、详情、中性 7/14 日统计和周总结；不放导出操作。导出与备份集中在“我的”，主要操作用可理解的中文名称，格式名作为次级说明。
- 日记以入床和最后醒来两个时钟为主，并以相对分钟输入上床到尝试入睡、最后醒来到离床的间隔；程序仅将其换算回原有绝对时间字段。
- 2026-10-27 用户批准：今日新增已保存日记分享；日记 PNG 直接包含已保存特殊情况 comment，空值显示“无记录”，不额外确认。历史最近 7/14 天提供统计图片分享，按日期列出窗口内非空特殊情况；7/14 天不自动弹窗。统计按当前本地日期内真实有效日记计算，分享时重新读库。Safety、治疗数据和独立个人记录始终不进入分享图。
- “了解”默认展示四个 curated native Experiences，完整知识地图为可选入口；正常体验不展示候选分类、内部 schema 或课程负担数字。教育选择只有明确“就是这个”才写为 committed choice，只有明确“完成”才保存 completed progress。
- Today 和“了解”最多展示一条可选的教育主题匹配卡片；匹配可使用有效日记的中性事实和用户明确的结构化学习状态，用户可在“我的”关闭。它不是个人治疗建议，不读取笔记正文、Safety 或 Treatment。规则和隐私说明见 `CONTEXTUAL_EDUCATION_RULES.md`。
