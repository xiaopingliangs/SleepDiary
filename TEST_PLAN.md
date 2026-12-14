# TEST_PLAN.md — V0.1 测试计划

## 1. 测试等级

- **P0**：发布 debug APK 给用户前必须全部通过。
- **P1**：建议在 V0.1 初次真机使用前通过。
- **P2**：可以在后续小版本补充。

Codex 不得为了通过构建删除 P0 测试。

## 2. P0 — 数据保存

### T-DATA-001 正常保存
输入一条完整日记 → 保存 → DAO 按 UUID 回读。

要求：所有原始字段完全一致；createdAt/updatedAt 正确；schema version 正确。

### T-DATA-002 重复点击
快速双击“保存”。

要求：只能创建/更新一条记录；不出现同一 sleepDate 的意外重复。

### T-DATA-003 保存失败
人为让数据库写入失败。

要求：不显示“保存成功”；不退出；不允许分享；用户输入仍可恢复/重试。

### T-DATA-004 进程杀死后
保存成功 → 强行停止 App → 重开。要求数据仍在。

### T-DATA-005 手机重启
保存成功 → 重启设备 → 重开。要求数据仍在。

## 3. P0 — 时间和估计数据

### T-TIME-001 跨午夜
23:00 入床 → 23:30 尝试睡 → 次日 06:00 最后醒 → 07:00 离床。

要求：日期推断正确；TIB = 480 min；terminal wakefulness = 60 min。

### T-TIME-002 白天/倒班
08:00 入床 → 08:20 尝试睡 → 14:00 最后醒 → 14:30 离床。

要求：用户通过“日期不对？调整”可正确保存；不强迫识别为夜间。

### T-TIME-003 逻辑顺序错误
outOfBed 早于 finalAwakening。

要求：不能直接保存；引导用户调整日期/时间；不自动偷偷改值。

### T-TIME-004 估计内部不一致
SOL + WASO > trySleep→finalAwakening。

要求：出现中性提示；用户可返回检查；用户可选择“仍按估计保存”；保存后 `consistencyWarning=true`。

## 4. P0 — 周总结

### T-WEEK-001 完整 7 天
有 7 条记录。

要求：periodStart/End 正确；n=7；各平均值与手算一致；不出现 TST/SE；snapshot 保存 sourceEntryIds。

### T-WEEK-002 缺 1 天
7 天内只有 6 条。

要求：显示 6/7；缺失日不当作 0；平均只对 6 条求值；不出现负面评价。

### T-WEEK-003 修改历史
生成周报 → 修改其中一天。

要求：旧 summary 保留；新 summary revision+1；新 summary isCurrent=true；supersedes 指向旧 summary。

### T-WEEK-004 第7天漏记
周期结束日无记录，下次保存发生在第8天或以后。

要求：能生成此前已结束周期 summary；不把第8天数据塞进第1周。

## 5. P0 — 安全问询

### T-SAFE-001 原始答案保存
要求：每题 questionId/answerCode 正确；safety schema/rule version 保存。

### T-SAFE-002 双相
S05=YES。

要求：derived gate 至少 CLINICIAN_REVIEW；不显示诊断式结论；日记仍可用。

### T-SAFE-003 未控制癫痫
S07=YES，S07b=UNSTABLE。

要求：DELAY_AUTOMATED_TREATMENT；日记仍可用。

### T-SAFE-004 自伤/自杀急性信号
S03=YES / UNSURE（分别测试）。

要求：立即出现中国大陆安全提示；包含 120/110/12356；不要求先完成其余所有问题才看到帮助；日记可继续使用；不输出自杀风险概率/等级。

## 6. P0 — 导出/导入

### T-EXPORT-001 JSON backup
导出后使用 JSON Schema 验证。要求通过、版本信息齐全、UUID 保留。

### T-EXPORT-002 CSV
要求：UTF-8 BOM；中文备注不乱码；逗号/双引号/换行正确 escaping；不含 safety；不含 TST/SE。

### T-IMPORT-001 空库恢复
导出 → 清空 App 数据 → 导入。

要求：diary/safety/summary/tracking state 全部恢复；UUID 不变化；round-trip 关键字段完全一致。

### T-IMPORT-002 非空库替换恢复
本机与备份均有数据（包含同 UUID 不同内容）。
要求：先显示摘要、替换警告及三项操作；取消或仅导出不改变数据。确认后完整替换，不合并、不跳过重复、不生成冲突副本；备份外本地数据不残留。

### T-IMPORT-003 恢复回滚
在单个 Room transaction 删除旧行后、写入记录途中、写入 AppState 途中分别注入错误/终止进程。
要求：未提交则原始业务表和 AppState 全部保持；无部分新旧混合；提交后再重启则完整新数据可回读。

### T-IMPORT-004 损坏备份
非法 JSON、缺字段、错误 enum/UUID/版本、日期顺序或引用不合法。
要求：格式/语义校验失败均不改变数据库；给出可理解错误。

### T-IMPORT-005 AppState round-trip
空库和非空库分别完整备份恢复，再导出比较业务字段（忽略新的 exportedAtUtc）。
要求：全部 Entry UUID、DRAFT/COMPLETED、原始答案和版本、所有周报 revisions、trackingState 每项均一致；确认前无写入，提交后按 UUID/状态回读。

### T-IMPORT-006 起点恢复
备份起点与本机不同；另测备份条目早于备份起点。
要求：合法备份恢复其原 trackingStartDate，不重推；非法备份在事务前拒绝，本机不变。

### T-IMPORT-007 Room-only
检查恢复事务覆盖全部业务表和 AppState，故障时一起回滚；backup-critical 状态不得写 DataStore。

## 7. P0 — 分享与退出

### T-SHARE-001 分享来源
保存 → 分享。

要求（2026-10-27 用户批准）：今日和保存成功页直接分享，PNG 来自回读后的持久化记录，包含特殊情况 comment，空白显示“无记录”；无额外确认；不含安全问询、独立个人记录或评分/建议。

最近 7/14 天分享回归：验证含当日的日期边界、窗口外/未来记录排除、缺失不计零、六项平均值、旧无效记录不污染统计；非空特殊情况按日期原文列出、空值略过。进入历史和分享时读取最新原始数据，编辑旧记录、跨日及重建不移动统计窗口到表单日期。到期周总结不抢占保存成功页。验证 PNG 多行备注不裁切、content URI 临时读授权及失败不退出；真机接收验收单列。

### T-SHARE-002 URI
要求：使用 content://；临时读权限；不使用 file://。

### T-SHARE-003 hand-off
Sharesheet 成功显示后。

要求：本 App task 从最近任务消失；目标 App 仍能读取图片；不调用 killProcess/System.exit。

### T-EXIT-001 普通退出
保存 → 退出。

要求：task 移除；重开直接进入下一次日记/已完成状态；数据仍在。

## 8. P0 — 完全离线

### T-PRIV-001 Manifest
检查 merged manifest。

要求：无 INTERNET；无 ACCESS_NETWORK_STATE；无 MANAGE_EXTERNAL_STORAGE。

### T-PRIV-002 依赖
要求：无广告/分析/远程 crash SDK；无 Firebase 等云服务。

### T-PRIV-003 飞行模式
飞行模式下日记、周总结、设置、JSON/CSV 导出均正常。

## 9. P1 — Android 生命周期/开发者选项

### T-LIFE-001 旋转/配置变化
填写一半发生配置变化。

要求：表单尽可能保留；不产生半条数据库记录。

### T-LIFE-002 “不保留活动”
开发者选项开启 Don't keep activities。

要求：已保存数据无影响；未保存表单即使被销毁，也不能产生损坏记录。

### T-LIFE-003 后台进程限制
将后台进程限制调低，切换多个 App。

要求：已保存记录稳定；重新打开流程正确。

### T-LIFE-004 强制停止
设置 → 应用 → 强制停止。

要求：重启 App 后数据库完整。

## 10. P1 — UI

- 字体放大后无关键按钮不可见；
- TalkBack 能读出字段；
- 所有按钮 >=48dp；
- 深色模式可读；
- 不依赖红/绿说明好坏；
- 保存成功第一次解释只出现一次；
- 无连续打卡火焰/奖章/分数。

## 11. 构建通过标准

至少执行：

```bat
gradlew.bat testDebugUnitTest
gradlew.bat assembleDebug
```

真机可用后执行 instrumentation：

```bat
gradlew.bat connectedDebugAndroidTest
```

每次准备交付 APK 前保存测试结果摘要。

## 12. 本轮新增 P0 — 安全状态与编码

### T-SAFE-005 DRAFT 与即时帮助
分别提交 S03=YES、UNSURE：验证先持久化 DRAFT、已答内容和至少 DELAY_AUTOMATED_TREATMENT，再立即显示帮助，不等待其余题目。
选择退出后重开、或继续记录睡眠：日记始终可用；DRAFT/S03 信号保留；设置有中性继续入口。继续完成全部题后才变 COMPLETED。

## 13. Public UX 2.0 — 旧数据与导出安全

- `BACKUP_3.1` 对字段格式、数值范围、UUID、引用和格式版本保持校验；严格保留可解析的旧日记时间/日期字符串，即使当前 DiaryValidator 已拒绝其 chronology。导出/恢复不得规范化这些原值。
- Public UX 2.0（含 2026-10-27 批准增量）：今日不重复提供通用导航，已保存记录可直接分享；保存日记从只读详情进入更正且需确认；文件导出仍在“我的”，历史新增最近 7/14 天 PNG 分享；相对分钟 23:55 + 10 分钟必须回写 trySleepAtLocal 为次日 00:05；较长延迟不是医学阈值；日记分享直接包含已保存 comment，空白显示“无记录”，无需额外确认。
- Public UX 2.0 Education：了解首页只列四个初始 Experience 和可选知识地图；Experience ID/source refs 必须解析到已校验 V4 registry；界面不显示分类 metadata；Preview 不改 progress/choice/record，确认才提交 choice；完成才写 progress；反思编辑不保存，明确保存后才生成 Workspace/Education 一对一关联；Diary/Safety/Treatment 内容不因阅读而改变。
- 用含旧 chronology 的数据库做 `BACKUP_3.1` export → preview → restore round-trip；恢复行仍被当前 7/14 日和周统计排除，直至用户明确更正。
- stale current `WeeklySummarySnapshot` 被当前有效记录重新计算时，旧 revision 保留为 `isCurrent=false`，新 revision+1 指向旧 ID，统计只纳入当前有效行。
- 完整备份必须在打开 SAF 目标前完成编码和校验；目标写入失败时尽可能删除部分文档；空 payload 不创建目标，也不显示成功。

### T-SAFE-006 明确分支
S01 仅 YES/NO；YES 无额外 gate，NO 为 CLINICIAN_REVIEW，拒绝 UNSURE。
S07=NO 无额外 gate且无 S07b；UNSURE 为 CLINICIAN_REVIEW且无 S07b；YES 才显示 S07b。
S07b=STABLE 为 CLINICIAN_REVIEW；UNSTABLE/UNSURE 为 DELAY_AUTOMATED_TREATMENT。

### T-SAFE-007 编码与版本
逐题检查 CLINICAL_BOUNDARIES 编码表；不存中文作逻辑条件。
每条 answer 有 safetySchemaVersion；assessment 有 safetySchemaVersion、safetyRuleVersion、status。
S13“不知道是否属于”属于 UNSURE；没有接受该治疗才归 NOT_APPLICABLE。
S09 使用 NONE / UNSURE / FLAGS_PRESENT 单值编码；具体选择存 detailJson.selectedCodes，按下列专门测试验证。
S10 仅保存用户选中的 diagnoses 和 otherText，不自动生成诊断代码。

## 13. 本轮新增 P0 — 周期与修订

### T-WEEK-005 起点冻结
首条有效日记成功保存时设置起点。首份 snapshot 前修改最早记录导致最早日期改变，可更新为数据库最早日期。
任意 snapshot 生成后不得自动移动起点；修改到起点以前被拒绝，显示规定提示，数据保持不变。

### T-WEEK-006 空周期
中间连续 7 天无记录：periodIndex 前进，不强制展示空周报。恢复记录后展示已结束、有记录、未展示的最早周期；不把新记录塞回旧周期。

### T-WEEK-007 跨周期修订
保持 Entry UUID/createdAtUtc，更新 updatedAtUtc。
同周期已有 summary 才 revision+1。
A→B：A 有 summary 则修订；B 已结束且有 summary 则修订；B 未结束不提前生成。
两边历史均保留，新版 isCurrent=true，supersedesSummaryId 正确。移出最后一条时 A 的新版本可为 0 条、平均值为 null。

## 14. 开发前规格校验（不是 Android 测试通过声明）

- 用 Draft 2020-12 校验器验证 backup-v1.schema.json 及随附 JSON 示例。
- 四个 local datetime 正则能匹配示例，拒绝带时区偏移的事件时间；未改变本地时间语义。
- 校验 safety 枚举、status、每题版本、AppState 必填字段及 S10 对象。
- CSV 保持原有列顺序、UTF-8 BOM；不添加恢复能力或 TST/SE 列。
- 重新生成 SELF_CHECK 与 SPEC_MANIFEST；逐项核对字节数、SHA-256。
- S09 的编码、null/对象分支、枚举、非空、唯一性及规范化顺序均须验证；规格校验不替代 Android 实现测试。

## 15. P0 — S09 存储与交互

1. S09=NONE：answerCode=NONE，detailJson=null，不增加 gate。
2. S09=UNSURE：answerCode=UNSURE，detailJson=null，CLINICIAN_REVIEW。
3. 单选具体项：FLAGS_PRESENT，selectedCodes 仅包含所选代码，CLINICIAN_REVIEW。
4. 多选具体项：FLAGS_PRESENT；保存/导出前去重，按 LOUD_SNORING、WITNESSED_APNEA、GASPING_AWAKENING、DIAGNOSED_OSA 固定顺序保存；多次导出该对象一致，CLINICIAN_REVIEW。
5. NONE + 具体项：UI 不允许共存。
6. UNSURE + 具体项：UI 不允许共存；NONE 与 UNSURE 也互斥。
7. FLAGS_PRESENT + 空 selectedCodes：Schema/语义校验失败。
8. selectedCodes 出现未知值：Schema/语义校验失败。
9. 备份 selectedCodes 含重复、NONE 或 UNSURE：校验失败；NONE/UNSURE 带非 null detailJson、缺 detailJson、FLAGS_PRESENT 带 null 均失败。
10. 单个具体代码不能直接作为 answerCode；不按提示项数量计算等级，不诊断 OSA，不显示阳性/阴性。
11. JSON 对象与 Room detailJson 字符串往返保持选择集合；保存/导出固定排序，不改变 gate。

## 16. P0 — SPEC-0.1.1 UX 默认定位与明确作答

以下为 UI 实现阶段必须执行的验收测试；本轮仅补充规格，不代表 UI 测试已运行。UNANSWERED 属于表单状态，Room 必填字段不因此变为 nullable；未完成表单不得生成不完整记录或以默认值填充数据库。

| 编号 | 场景 | 预期 |
|---|---|---|
| T-UX-001 | 未填写字段打开 picker 后直接关闭、返回或取消；另测滚动后取消 | 仍为 UNANSWERED / 未填写；不更新表单已回答值，不新建或修改 SleepDiaryEntry |
| T-UX-002 | 分别打开四个时间 picker，初始位于约 22:00、22:30、06:00、06:30–07:00 anchor | anchor 仅定位；字段未回答，数据库无该默认答案；仅浏览所有 anchor 后仍不能保存不完整记录 |
| T-UX-003 | 在 anchor 处直接明确确认，或滚动选择后确认 | 仅在确认后写入 ViewModel/form state 的已回答值；不等于已保存数据库，仍需执行正式保存事务 |
| T-UX-004 | 逐个点击 SOL/WASO quick choice；进入“其他”选择后确认或取消 | 选项和“其他”都只能是 15 分钟倍数；整数写入正确字段、单位为分钟；SOL/WASO 不串值，不预选；“其他”仅打开或取消不回答，技术范围沿用 DATA_SCHEMA |
| T-UX-005 | 夜醒次数点击 0–5；“更多”选择 6、99 及越界值；取消选择器 | 仅保存明确整数；6–99 有效，越界不能确认，不保存“5+”或“更多”；取消不生成答案 |
| T-UX-006 | 新表单睡眠质量与逐个点击五个选项 | 没有默认值，不默认“一般”；很差到很好分别写入 1–5 |
| T-UX-007 | “日期不对？调整”输入白天睡眠、倒班、跨午夜；精细输入非 15 分钟倍数 | 保留完整 local datetime，支持所选日期；不要求秒，不强行取整，仍应用既有时间顺序校验 |
| T-UX-008 | 检查每日输入字段及界面文案 | 仅现有 8 个核心构念和可选备注，不新增 TST、SE、总睡眠时长或“睡了几个小时”字段 |
| T-UX-009 | 系统字体放大并启用 TalkBack 操作全部输入、确认、取消和日期调整 | 字段名、单位、答案/未填写状态可识别；选项可访问且可操作，不遮挡关键操作 |
| T-UX-010 | 检查时间入口、quick choices、质量选项、“更多”及主要操作 | 每个主要触摸目标至少 48dp |
| T-UX-011 | 确认一个字段后导航；纵向滚动表单及全屏纵向 quick choices | 可轻微滚动到下个未填写字段，不自动弹出下一 picker；quick choices 纵向排列、可滚动到最后一项，不使用横向滚动；时间滚轮/日期选择器保持原布局 |
| T-UX-012 | 回到已回答/已有数据库记录的字段，打开并取消 picker | 保留原值；只有明确选择或确认才修改表单，不因 anchor 覆盖已保存值 |
| T-UX-013 | 检查填写完成和数据展示效果 | 无连续打卡、完成动画奖励、睡眠评分、红绿评价或“今天比昨天好/差” |
| T-UX-014 | 逐个打开 SOL、WASO、夜醒次数、入睡延迟、离床延迟、质量选项 | 全屏纵向展示，常用值首屏可见，最后一项可纵向滚动到达；不出现横向滚动；时长选项只出现 15 分钟段；时间/日期选择器不变 |
| T-UX-015 | 在 SOL/WASO/入睡延迟/离床延迟的“其他”中输入 5、10、20、25、30、0、1440 | 非 15 倍数不能确认；0、15、30、1440 等 15 的倍数可确认；取消不写入 |
| T-UX-016 | 打开含旧 5/10/20/25 分钟值的记录；查看字段、打开时长选项并关闭；再明确选择 30 | 原值原样显示并保留，不自动取整；关闭不修改；只有明确点选或确认新的 15 分钟值才更新 |

## 17. P0 — SPEC-0.1.2 完整功能

保留既有 154 个自动测试覆盖，交互预期按新批准规格同步。新增：完整安全流程、DRAFT 与 S03 立即帮助、S09 多选互斥；日期 anchor 和前值参考、取消不写入、直接 DatePicker；结构化时间冲突与定位/即时清除；历史日期选择与当天保护/继续查看；周总结展示状态；证据元数据与官方链接 Intent；JSON 两版本完整 schema/语义校验、替换确认、故障回滚、AppState round-trip；CSV BOM/转义；分享 PNG 隐私、content URI/FileProvider；所有禁止权限不存在。

### 首次说明与迁移

1. 新安装 hasCompletedOnboarding=false。
2. 完成三页立即持久化 true。
3. 重启 true 保持。
4. 无 DiaryEntry 也不重复说明。
5. SafetyAssessment 为 DRAFT 也不重复说明。
6. Room 1→2 保留全部五张表数据，新增非空列默认 false，不推断 true。
7. BACKUP_1.1 导出包含该字段。
8. BACKUP_1.1 true/false 均 round-trip 保留。
9. BACKUP_1.0 正常导入，该字段 false。
10. 两版本损坏均不修改现有数据库。
11. BACKUP_1.1 替换恢复仍为单 Room transaction，全量回读校验。

运行 testDebugUnitTest 和 assembleDebug。设备依赖测试如未执行须明确列出，不以单元测试替代真机验收。

## SPEC-0.2.0 独立个人记录增量

P0：个人记录原文写入/全字段回读、编辑保留 UUID/createdAt、revision 增加、失败回滚、提交确认丢失后重试不重复、并发旧稿与恢复后同 ID/revision 内容冲突拒绝、设备时钟倒退拒绝。Room 1→3 / 2→3 保留旧五表并重开读取。BACKUP_2.0 六表 round-trip；旧 1.0/1.1 恢复记录集合为空；每个替换检查点失败六表回滚；未知字段/版本/重复 ID/超限或空白内容均不改库。UI 中文/英文/数字、保存再编辑、返回放弃确认、SavedState 草稿重建；CSV/PNG 不包含独立记录。自动化状态模拟不等同真实 IME/旋转/进程终止，真机验收单列。

## SPEC-0.2.1 快照持久化增量

P0：快照按命令 ID 保存/全字段回读、磁盘重开、旧日记编辑不改旧快照、重试不重复、相同命令不同范围拒绝、提交前失败回滚/提交后不确定可查询；Room 1/2/3→4 保留旧表；四代备份和七表每阶段回滚；正确哈希但损坏 payload 仍拒绝、重复 ID/未知版本拒绝。 详细合同见 docs/INPUT_SNAPSHOT_STORAGE_INCREMENT.md。

## SPEC-0.2.2 本机恢复边界

P0：初始化/数据库重开代次稳定；四代备份均重新生成代次；恢复相同内容旧 token 仍失效；预览/导出不生成或改变代次；七业务表及本机状态在全部恢复检查点失败时共同回滚；首次恢复失败不残留元数据；伪造备份执行权限拒绝；损坏本机状态失败关闭；日记/Safety 变更使预检失效；缺失快照不能放行；Room 1/2/3/4→5 保留原始数据。

## Public UX 2.0 — contextual education

- Valid estimate uses `trySleepAtLocal` → `finalAwakeningAtLocal` minus SOL and WASO; invalid chronology or a negative result yields no suggestion.
- Only the newest valid entry within the inclusive 7-local-date window is considered; output is zero or one pre-authored Experience.
- The authored-content match boundary at 240 minutes is never shown as a health cutoff or diagnosis.
- Today and Understand show at most one optional question; selecting it opens the mapped Experience.
- The explanation identifies local-only matching and disclaims diagnosis/treatment; no diary mutation occurs.
- The user can disable matching from Me; the local preference persists across app recreation and is excluded from Room and backup.
- Matching does not mutate Diary, Safety, Education user state, Treatment episodes/audit, plan, or state. No SE or treatment window is calculated.

## Public UX 2.x — 认知联动规则

以下为新增测试，不删除、不替代既有 P0。旧 `ContextualEducationMatcherTest` 继续作为回归基线。

### A. P0 — 数据保留与升级

| 编号 | 场景 | 预期 |
|---|---|---|
| T-LINK-DATA-001 | 在当前 0.2.2、含约两个月日记的数据库上覆盖安装新 APK | 启动成功；日记条数、UUID、原始时间字符串、`createdAtUtc`、`updatedAtUtc` 全不变；不触发 migration |
| T-LINK-DATA-002 | 运行认知联动规则前后，对 Diary、Safety、Weekly、Workspace、Education 五表做全字段快照对比 | 完全一致；不写 progress/choice/review/record/position |
| T-LINK-DATA-003 | 点击“不用了”并重启 | 只改变本地 SharedPreferences；不进 Room、不进备份；日记和学习数据不变 |
| T-LINK-DATA-004 | 对含两个月数据的现有库执行 `BACKUP_3.1` 导出、预览、恢复 | 与升级前一致；旧格式恢复仍为空 Education 集合；无新字段 |
| T-LINK-DATA-005 | 建议显示时旋转、切后台、进程被杀、重开 | 不产生重复建议状态或重复写入；已保存日记不变 |
| T-LINK-DATA-006 | 历史中存在无效日期/时间行 | 该行被跳过；不修复、不删除、不重写；其他有效行仍可参与匹配 |

### B. P0 — 规则行为

| 编号 | 场景 | 预期 |
|---|---|---|
| T-LINK-RULE-001 | 最近 7 天有效日记少于 3 天 | 不显示建议 |
| T-LINK-RULE-002 | 有效日记 ≥ 3 天，但没有估计睡眠 ≤ 240 分钟的日子 | 不显示建议 |
| T-LINK-RULE-003 | 有效日记 ≥ 3 天，且至少 1 天估计睡眠 ≤ 240 分钟 | 显示 1 条 `bad_night` 主题建议 |
| T-LINK-RULE-004 | 无效 chronology、负值、不可表示值 | 跳过该行，不崩溃、不重写 |
| T-LINK-RULE-005 | `bad_night` 正在学习/已完成/已收藏复习/已有明确笔记关联 | 不显示建议 |
| T-LINK-RULE-006 | 7 天内关闭过该主题 | 不显示；7 天后可再次出现 |
| T-LINK-RULE-007 | 在“我的”关闭全部日记匹配 | 不显示建议 |
| T-LINK-RULE-008 | 学习状态或主题目录不可用 | fail closed，不显示建议，不写业务数据 |
| T-LINK-RULE-009 | 相同输入重复计算 | 结果确定、稳定，不依赖隐藏状态 |
| T-LINK-RULE-010 | 同时进入“今日”和“了解” | 两处合计最多一条；不重复展示 |
| T-LINK-RULE-011 | 查看“为什么会看到这个？” | 只显示记录天数和短睡眠天数；不显示精确分钟、不做诊断 |
| T-LINK-RULE-012 | 点击“了解一下” | 打开现有 `bad_night` Experience；不自动写 progress；只有明确完成/收藏/写笔记才写 Education 状态 |
| T-LINK-RULE-013 | 最近 7 天有 2 晚 `sleepQuality <= 2` | 显示 1 条 `bad_night` 建议，reasonCode 为 `RECENT_LOW_QUALITY` |
| T-LINK-RULE-014 | 最近 7 天只有 1 晚 `sleepQuality <= 2` | 不因质量规则显示建议 |
| T-LINK-RULE-015 | 短睡眠与低质量同时命中 | 两处合计仍只有 1 条，质量规则优先 |
| T-LINK-RULE-016 | 查看质量规则说明 | 只出现“你给自己的睡眠质量评分较低”；不出现“睡眠差/异常”判断 |

### C. P0 — 边界与隔离

| 编号 | 场景 | 预期 |
|---|---|---|
| T-LINK-BOUND-001 | 检查 `domain.link` 依赖 | 不导入 Room、`data.entity`、`data.dao`、Treatment、Safety |
| T-LINK-BOUND-002 | 检查评估路径 | 不调用 Diary/Education/Safety/Treatment 的写方法 |
| T-LINK-BOUND-003 | 检查笔记读取 | 不读取笔记正文；只使用明确关联的结构化 ID |
| T-LINK-BOUND-004 | 运行旧 `ContextualEducationMatcherTest` | 全部通过；`estimatedSleepDurationMinutes` 公式不变 |
| T-LINK-BOUND-005 | 检查 Manifest 与依赖 | 仍无三项禁止权限；无新增网络/分析 SDK |
| T-LINK-BOUND-006 | 检查用户可见文案 | 全部中文；不新增英文 UI |

### D. P1 — UI 与真机

| 编号 | 场景 | 预期 |
|---|---|---|
| T-LINK-UI-001 | “今日”和“了解”的建议卡片 | 位置正确，最多一条，按钮可点，无红点/推送 |
| T-LINK-UI-002 | 字体放大、TalkBack、深色模式 | 标题、原因、按钮可读可操作；触摸目标 ≥ 48dp |
| T-LINK-UI-003 | 在 S24 上覆盖安装现有 0.2.2，保留两个月数据 | 升级后数据完整；建议可显示；备份导出/恢复正常 |
| T-LINK-UI-004 | 关闭建议后重启、再次进入 | 偏好保持；7 天内不再出现同一主题 |
| T-LINK-UI-005 | 离线状态 | 匹配、阅读、关闭、打开 Experience 均正常 |

## Public UX 2.x — 入床时间沿用

| 编号 | 场景 | 预期 |
|---|---|---|
| T-BED-001 | 没有任何历史日记时新建 | `bedEnteredAtLocal` 保持 UNANSWERED，不预填 |
| T-BED-002 | 最近有效日记入床为前一天 23:00，新建次日记录 | 新表单 bed 为“新 sleepDate 前一天 23:00”，显示“已沿用上次的入床时间”；其他字段仍 UNANSWERED |
| T-BED-003 | 最近有效日记入床为 sleepDate 当天 00:30 | 新表单 bed 为新 sleepDate 当天 00:30 |
| T-BED-004 | 用户点击并确认新的入床时间 | `bedPrefilled=false`，提示消失，保存使用新值 |
| T-BED-005 | 最近日记无效或时间偏移不在前一天/当天 | 不预填 |
| T-BED-006 | 编辑已有日记 | 不触发预填，使用已保存值 |
| T-BED-007 | 预填后完全不修改并保存 | 保存的 `bedEnteredAtLocal` 等于预填值；其他字段仍必须由用户填写 |
| T-BED-008 | 预填后取消、旋转、进程被杀 | 不写数据库；恢复的表单状态保持一致性 |
| T-BED-009 | 历史验证 | 预填不改变旧记录、不新增字段、不改 `DIARY_1.0` |

## Public UX 2.x — Belief ratings

| 编号 | 场景 | 预期 |
|---|---|---|
| T-BR-001 | 新建后未操作 | `education_belief_rating` 无行 |
| T-BR-002 | 明确保存 before=4（比较相信） | 一行，before=4，after 为空；版本为 `EDUCATION_DATA_1.1` |
| T-BR-003 | 明确保存 after=2（比较不相信） | 同一行 before=4、after=2；时间戳合法 |
| T-BR-004 | 重新保存 before=5（非常相信） | before=5，after=2 不被清除 |
| T-BR-005 | 值 0 / 6 | 拒绝，不写库 |
| T-BR-006 | 未知 content version / 空 beliefId / 空 experienceId | 拒绝，不写库 |
| T-BR-007 | Room 7→8→9 | 表创建、技术 marker 变为 `BACKUP_3.2`，旧表/旧行不变 |
| T-BR-008 | `BACKUP_3.2` 导出→预览→恢复 | beliefRatings 数量/字段/时间戳完全一致 |
| T-BR-009 | 旧 `BACKUP_1.0`–`3.1` 恢复 | beliefRatings 为空，不推断 |
| T-BR-010 | `EDUCATION_EXPORT_1.1` JSON/TXT | 包含 beliefRatings，不包含课程正文、Diary、Safety、Treatment |
| T-BR-011 | UI 测试 | 打开 Experience、预览、滚动不写评分；只有明确保存才写；可跳过 |
| T-BR-012 | 数据隔离 | 评分写入前后 Diary/Safety/Weekly/Treatment 完全不变 |
| T-BR-013 | 打开 `sleep_effort` 并保存 before=3 | 保存到 `BELIEF-SLEEP-EFFORT-1`；显示其原有信念句；不出现 `bad_night` 的信念句 |
| T-BR-014 | 打开 `morning_time` 并保存 before=5 | 保存到 `BELIEF-MORNING-EARLY-1`；显示其原有信念句；不触发治疗或固定起床指令 |
| T-BR-015 | 保存 before/after 后返回“了解”首页 | 显示“我的信念记录”；显示主题原有信念句、之前/现在标签；不显示数字、差值或评价；无评分时不显示区块 |

## Public UX 2.x — 运行检查与问题报告

| 编号 | 场景 | 预期 |
|---|---|---|
| T-DIAG-001 | 读取运行检查 | 只显示版本、内容 hash 和数据计数；不显示日记时间/comment、笔记正文、Safety 答案或 Treatment 详情 |
| T-DIAG-002 | 生成报告并填写问题描述 | JSON 含 `DIAGNOSTIC_REPORT_1.0`、版本、计数、用户描述；不含日记内容、自由文本正文、Safety 答案或 Treatment 计划 |
| T-DIAG-003 | 问题描述为空 | 不写 `userDescription` 字段 |
| T-DIAG-004 | 取消 SAF 或写入失败 | 不显示成功；不修改任何业务数据 |
| T-DIAG-005 | 运行检查前后 | Diary/Safety/Weekly/Workspace/Education 五表完全不变；只读 |
| T-DIAG-006 | Manifest 与依赖 | 无 INTERNET/遥测；报告只能由用户主动导出 |
| T-DIAG-007 | 我的入口与返回 | “运行检查与问题报告”可进入并返回；底部导航不新增第五项 |
| T-DIAG-008 | 连续写入超过 200 条诊断事件 | 只保留最新事件，文件有界 |
| T-DIAG-009 | 诊断文件含损坏行 | 忽略损坏行，不影响后续事件读取 |
| T-DIAG-010 | context 含 comment/body/title 等敏感键 | 该键被丢弃；只保留技术字段 |
| T-DIAG-011 | 日记保存失败 | 写入技术事件码；不写 comment、正文或异常原始 message |
