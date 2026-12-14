# SleepDiary 0.3.0 — 开发规格总览

## 下载 / Releases

最新安装包在 [GitHub Releases](https://github.com/xiaopingliangs/SleepDiary/releases/latest)。当前为 `0.3.0` debug 签名候选包；不是生产包或医疗器械。

**新接手的 AI 请先读 [HANDOFF.md](HANDOFF.md)**：项目意义、当前架构、未提交的最新进度、已解决与待解决问题、验证证据及本机操作入口。下文包含历史 V0.1 说明，不能单独当作最新版功能清单。

规格版本：`SPEC-0.3.0`\
目标应用版本：`0.3.0`\
工作名称：**睡眠日记 / SleepDiary**  
默认 Android applicationId：`app.sleepdiary.offline`

> 2026-11-10 开发增量：App/SPEC `0.3.0`、Room 9、`BACKUP_3.2`、`EDUCATION_DATA_1.1`、`EDUCATION_EXPORT_1.1`；信念自评/复评使用 5 个模糊标签；新增“我的信念记录”“运行检查与问题报告”和有界本地诊断日志。仍待真机验收。
>
> 2026-11-11 增量：所有时长选项固定为 15 分钟一段（“其他”也只接受 15 的倍数），旧的非 15 分钟值原样保留；全局视觉改为暖麦色/陶土/可可体系，只保留背景晨光渐变，卡片与标题改实色，并加入克制的月亮/星星装饰。仍待真机验收。

## 1. 这是什么

V0.1 是一个**离线、极简、可追溯的主观睡眠日记**。

保留的 V0.1 日记核心包括：

1. 首次启动进行一次安全问询（S03 急性信号可保留 DRAFT 并直接记录日记），用于标记“未来若启用完整 CBT-I 治疗功能时，哪些情况需要先由医生确认或调整方案”；
2. 每天以尽量少的交互记录标准化的主观睡眠数据；
3. 每完成一个 7 天记录周期，生成一次中性的周总结；
4. 支持本地保存、完整 JSON 备份、CSV 导出、经用户确认的 JSON 完整替换恢复，以及把当天记录生成中性图片后调用 Android 系统分享。

**V0.1 不进行 CBT-I 治疗，不诊断失眠，不给睡眠窗口，不给睡眠限制建议，不调整药物。**

## 2. V0.1 的核心设计原则

- **主观估计是正确的数据来源，不追求分钟级精确。**
- **默认定位，不默认作答。** 选择器 anchor 仅为 UI 位置；未填写字段保持 UNANSWERED，明确点击或确认后才成为表单答案，不能自动补齐睡眠数据。
- 不鼓励夜间看钟、看手环或查看睡眠分期。
- 原始记录是唯一事实来源（source of truth）。
- 每条原始记录必须长期保留，任何未来算法只能从原始记录重新计算，不能覆盖原始值。
- 不给单个夜晚打分，不显示“变好/变差”评价，不做连续打卡奖励。
- 日常使用完成后尽快退出应用，降低软件和睡眠数据的存在感。
- 每 7 个日历日才集中展示一次中性趋势。
- 每一条医学/测量依据都必须能从“关于 → 方法与依据”反向查证。
- 运行时完全离线；Manifest 不申请 `INTERNET` 权限；无账号、无广告、无分析 SDK、无遥测。
- 医学规则与 UI/代码实现分离；未来治疗协议未确定前，不允许开发者或 AI 自行补出治疗逻辑。

## 3. 规格文件优先级

若文件之间出现冲突，**不得自行选择一个版本继续写代码**。停止并报告冲突。

优先级仅用于理解约束强弱：

1. `AGENTS.md`
2. `CLINICAL_BOUNDARIES.md`
3. `DATA_SCHEMA.md`
4. `PRODUCT_SPEC.md`
5. `UX_SPEC.md`
6. `IMPORT_EXPORT_SPEC.md`
7. `ARCHITECTURE.md`
8. `VERSIONING_AND_TRACEABILITY.md`
9. `TEST_PLAN.md`
10. `EVIDENCE.md`

## 4. 文件目录

```text
SleepDiary/
├── AGENTS.md
├── README.md
├── PRODUCT_SPEC.md
├── CLINICAL_BOUNDARIES.md
├── DATA_SCHEMA.md
├── EVIDENCE.md
├── UX_SPEC.md
├── IMPORT_EXPORT_SPEC.md
├── ARCHITECTURE.md
├── VERSIONING_AND_TRACEABILITY.md
├── TEST_PLAN.md
├── SPEC_MANIFEST.json
├── SELF_CHECK.json
├── schemas/
│   └── backup-v1.schema.json
└── samples/
    ├── backup-v1.example.json
    └── diary-v1.example.csv
```

## 5. 给 Codex 的开工顺序

Codex 开工前必须：

1. 阅读 `AGENTS.md`；
2. 顺序阅读其余规格；
3. 输出一份不超过 1 页的“实现计划 + 发现的规格冲突/未知项”；
4. 如果没有冲突，仍等待用户确认后再创建 Android 工程；
5. 先完成数据层与测试，再完成 UI；
6. 先让单元测试通过，再构建 APK；
7. 不得为了通过测试而删测试、放宽医学/数据规则或跳过失败分支。
8. 当前已获授权完成 SPEC-0.1.2 修订并直接实现完整 V0.1；先提交规格，再分阶段提交代码，执行测试和 APK 构建。

## 6. V0.1 明确不做

- CBT-I 睡眠限制或睡眠压缩；
- 自动计算治疗用睡眠效率并据此调整卧床窗口；
- 固定起床时间处方；
- 刺激控制治疗指令；
- 认知重构治疗；
- 睡眠卫生课程；
- AI 建议；
- 药物建议；
- 智能闹钟；
- Muse/手环/EEG/PSG/健康平台接入；
- REM/深睡分期；
- “睡眠评分”；
- 单夜与前一夜比较；
- 云同步；
- 账号；
- 后台联网；
- 推送提醒；
- 公开发布或医疗器械宣传。

## 7. 未来版本的硬性边界

第一次出现任何以下行为前，必须先正式选定并版本化一个完整的 CBT-I 操作协议（`protocol_version != NONE`）：

- 告诉用户几点上床或几点起床；
- 计算治疗用睡眠窗口；
- 因睡眠效率改变下一周卧床时间；
- 自动执行刺激控制；
- 生成个体化 CBT-I 治疗建议。

V0.1 必须把上述能力保持为不存在，而不是“隐藏但已实现”。

## 8. SPEC-0.1.1 UX 修订范围

采用时间选择器初始定位、15 分钟快捷步进、SOL/WASO quick choices、明确整数夜醒次数及无默认选项的睡眠质量输入，详见 UX_SPEC 第 1、5、12 节。未填写是 UI 状态，不扩展 SleepDiaryEntry。
本次只改变交互设计：App 仍为 0.1.0；DIARY_1.0、SAFETY_1.0、SAFETY_RULE_1.0、WEEKLY_1.0、BACKUP_1.0 全部不变；CBT-I Protocol = NONE。医学规则、数据语义及治疗边界不变。新增 UI 测试为后续实现验收要求，本轮不宣称已执行。

## 9. SPEC-0.1.2 当前授权

完整功能及交互以 UX_SPEC 第 13 节为准。App 仍 0.1.0；医学和日记/安全/周规则版本不变，CBT-I Protocol NONE。BACKUP_1.1 为当前导出格式，BACKUP_1.0 保留兼容导入；新 schema 和示例分别为 schemas/backup-v1.1.schema.json、samples/backup-v1.1.example.json。AppState 独立持久化首次说明完成，Room 1→2 无损迁移。本轮完成完整 APK 后停止，不自动进入治疗或公开发布阶段。

## 0.2.0 已实现增量

保留上述日记核心，增加独立个人记录（学习笔记、想法、现实情境、就诊沟通的用户原文）以及主动选择内容的就诊摘要预览/TXT 导出。个人记录不是每日医学字段，不触发治疗或评分。记录合同见 docs/WORKSPACE_DATA_INCREMENT.md。

0.2.0 增量采用 Room 3、WORKSPACE_1.0、BACKUP_2.0；可替换恢复 BACKUP_1.0 / 1.1 / 2.0。旧备份没有独立个人记录，恢复前明确告知该集合将恢复为空。CSV 和日记 PNG 范围不变，PNG 继续排除备注和 Safety。完整 CBT-I 仍在开发，运行时协议仍为 NONE，不能把此版本视为已完成治疗版。

## 0.2.1 快照保存增量

0.2.1 增量采用 Room 4、BACKUP_2.1；新增独立历史输入快照表及固定命令 ID 的事务保存/回读，兼容导入 1.0/1.1/2.0/2.1。旧格式没有的快照恢复为空。未启用实际治疗、恢复代次或治疗审计。合同见 docs/INPUT_SNAPSHOT_STORAGE_INCREMENT.md。

## 0.2.2 本机恢复校验增量

Room 5 新增本机恢复代次与待复核状态。成功恢复备份时和业务数据一起原子更新；失败一起回滚。技术代次不进入备份、不能从文件获得治疗权限，BACKUP_2.1 结构保持。协议仍为 NONE。详细合同见 docs/LOCAL_EXECUTION_INCREMENT.md。

## License / 许可

SleepDiary is **source-available** under the [PolyForm Noncommercial License 1.0.0](LICENSE).

- 个人和非商业用途可以使用、复制、修改、增加功能、再分发；
- 再分发时必须保留同样的协议和版权声明；
- **不允许商用。** 商用需要版权持有人单独书面授权；
- 因为限制商用，这属于 source-available，不是 OSI 定义的开源许可证；
- 本项目不是医疗器械，不提供失眠诊断、CBT-I 治疗、药物或个体化医疗建议。

Copyright (c) 2026 肖平亮 Sean. See [LICENSE](LICENSE) for the full terms.