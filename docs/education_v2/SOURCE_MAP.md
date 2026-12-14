# Education v2 — 来源与 Claim 映射

状态：Phase 1 DRAFT
原则：来源存在 ≠ 已审核 ≠ 已获复用许可。三者分开记录。

## 1. 指南/手册来源

| sourceId | 名称 | 类型 | 在本项目中的角色 | 官方入口 | 备注 |
|---|---|---|---|---|---|
| `CSD-2012` | The Consensus Sleep Diary: standardizing prospective sleep self-monitoring | 共识/测量 | 睡眠日记构念、主观估计、填写原则 | https://pubmed.ncbi.nlm.nih.gov/22294820/ | Carney 等，Sleep 2012;35(2):287–302；DOI 10.5665/sleep.1642 |
| `AASM-2021` | Behavioral and psychological treatments for chronic insomnia disorder in adults | 临床指南 | CBT-I 组成、证据等级、认知/放松/刺激控制/睡眠限制的概念边界 | https://doi.org/10.5664/jcsm.8986 | Edinger 等，J Clin Sleep Med 2021;17(2):255–262；PMC7853203 |
| `VADOD-2025` | VA/DoD Clinical Practice Guideline for the Management of Chronic Insomnia Disorder and Obstructive Sleep Apnea | 临床指南 | 实施流程、患者教育、安全/适应/延迟、OSA 相关边界 | https://www.healthquality.va.gov/guidelines/CD/insomnia/ | Version 3.0, January 2025；182 页 |
| `CN-2023` | 中国成人失眠诊断与治疗指南（2023版） | 临床指南 | 中文语境、评估、CBT-I 组成、就医边界 | https://rs.yiigle.com/cmaid/1512022 | 中华神经科杂志 2024;57(6):560–584；DOI 10.3760/cma.j.cn113694-20240406-00209 |
| `VA-CBTI-2014` | Cognitive Behavioral Therapy for Insomnia in Veterans: Therapist Manual | 治疗师手册 | 睡眠日记、睡眠限制、刺激控制、认知、放松、维持的机制解释 | https://www.mirecc.va.gov/visn19/treatmentworksforvets/docs/CBT-I-Therapist-Manual.pdf | Manber 等，2014；治疗师资料，不等于自助软件适用性已验证 |

## 2. 构念/测量/依从性来源

这些不是治疗指南，但用于解释特定概念或学习设计，必须标明角色。

| sourceId | 名称 | 类型 | 用途 | 入口 | 限制 |
|---|---|---|---|---|---|
| `SLEEP-EFFORT-2024` | Sleep effort and its measurement: A scoping review | 范围综述 | “睡眠努力”的定义、与失眠严重度/觉醒的关系 | https://pmc.ncbi.nlm.nih.gov/articles/PMC11597019/ | Marques 等，J Sleep Res 2024;33(6):e14206；不是治疗指南 |
| `GSES-2005` | Towards a valid, reliable measure of sleep effort (Glasgow Sleep Effort Scale) | 量表论文 | 睡眠努力构念的操作化 | DOI 待补 | Broomfield & Espie, J Sleep Res 2005;14:401–407；**不复制量表题目** |
| `CBT-I-ADHERENCE-2022` | Approaches to the assessment of adherence to CBT-I, predictors of adherence, and the association of adherence to outcomes | 系统综述 | 依从性、自我效能、睡眠信念与坚持的关系 | https://pubmed.ncbi.nlm.nih.gov/35398650/ | Mellor 等，Sleep Med Rev 2022；相关性，不是因果证明 |
| `CBT-BEHAVIORAL-EXPERIMENT` | Behavioral Experiments（CBT 技术资料） | 方法资料 | 解释 guided discovery / behavioral experiment | https://www.med.upenn.edu/cbti/assets/user-content/documents/Harvey_BehavioralExperiments.pdf | 方法来源，不是失眠指南；不给个人实验步骤 |

可选背景来源（不作为主教育来源）：

- `CN-DIGITAL-2024`：失眠症数字疗法的中国专家共识（2024版），仅用于中文数字场景背景。
- 运动/咖啡因/酒精系统评价：只在具体 claim 需要时登记，不作为 CBT-I 主协议。

## 3. 来源角色

| 角色 | 用途 | 不能做什么 |
|---|---|---|
| `EDUCATION_PRIMARY` | 教育概念的主要依据 | 不能自动变成治疗算法 |
| `SAFETY_CONTEXT` | 安全/适应/延迟/就医边界 | 不能做风险分级或诊断 |
| `EVIDENCE_SUPPORT` | 研究背景、机制补充、依从性 | 不能替代指南推荐 |
| `LOCALIZATION_CONTEXT` | 中文语境、术语对照 | 不能冒充官方译本 |
| `PRODUCT_SYNTHESIS` | 项目自己的理解框架/类比 | 不能伪装成指南原文 |

## 4. Claim sheet

每个原子至少 1 条 claim；每条 claim 单独审核。

```text
claimId:        CLM-<atomId>-<n>
atomId:         L3-02
claimText:      一句话，可被来源支持或否定
sourceId:       SLEEP-EFFORT-2024
locator:        页码/章节/表号
scope:          适用人群/情境
limitations:    不确定性/争议
relation:       SUPPORTS / LIMITED / CONFLICT / UNKNOWN
reviewStatus:   DRAFT / SOURCE_CHECKED / CLINICAL_REVIEWED
```

规则：

- 一条 claim 只表达一个意思；
- 没有 locator 的 claim 不进入正文；
- 来源支持范围小于 claim 范围时，缩小 claim 或标 `LIMITED`；
- 指南之间不一致时标 `CONFLICT`，不自行选一个；
- 产品整理标 `PRODUCT_SYNTHESIS`，并在正文用“项目整理/理解框架”提示。

## 5. Locator 规则

- 使用可核对的位置：页码、章节号、表号、附录号；
- 不用“某本书里说过”“指南认为”；
- PDF 页码与打印页码不一致时，两个都记录；
- 网页来源记录标题、发布日期/版本、访问日期；
- 同一来源不同版次不混用；
- 译文不当作原文 locator，另记 `translationRef`。

## 6. 审核状态

```text
DRAFT
  → SOURCE_CHECKED
  → CLINICAL_REVIEWED
  → RIGHTS_CLEARED
  → PUBLISHED
```

- `SOURCE_CHECKED`：claim 与 locator 对齐；
- `CLINICAL_REVIEWED`：医学含义、边界、适用人群审核；
- `RIGHTS_CLEARED`：文字、量表、图表、翻译的复用范围确认；
- `PUBLISHED`：进入发布 manifest，带版本和 hash。

任何状态都不能用“编译日期”冒充医学复核日期。

## 7. 版权与引用

- 不复制指南/手册的长段原文；
- 不复制量表题目、计分表、图表；
- 正文用项目自己的中文表述；
- 引用短句时标明来源与 locator；
- 中文不是官方译本时明确写“项目表述”；
- 公开上架前完成来源许可审查；
- 官方链接只由用户主动交给系统浏览器打开；App 不申请 INTERNET。

## 8. 主题 → 来源映射

| 主题 | 主要来源 | 辅助来源 | 备注 |
|---|---|---|---|
| 睡眠日记/主观估计 | `CSD-2012` | `VADOD-2025`、`CN-2023` | 不展示治疗用 TST/SE |
| 睡眠调节 | `VA-CBTI-2014` | `AASM-2021`、`CN-2023` | 概念级，不做个人睡眠需求计算 |
| 失眠维持/3P | `VA-CBTI-2014` | `AASM-2021`、`CN-2023` | 3P 是理解框架，不是诊断 |
| 睡眠努力 | `SLEEP-EFFORT-2024`、`GSES-2005` | `VA-CBTI-2014`、`AASM-2021` | 只解释构念，不复制量表题目 |
| CBT-I 组成 | `AASM-2021` | `VA-CBTI-2014`、`VADOD-2025`、`CN-2023` | 只解释组成，不给执行参数 |
| 睡眠限制概念 | `AASM-2021` | `VA-CBTI-2014`、`VADOD-2025` | 不给窗口/阈值/周计划 |
| 刺激控制概念 | `AASM-2021` | `VA-CBTI-2014` | 不给步骤 |
| 认知治疗概念 | `AASM-2021` | `VA-CBTI-2014` | 不贴“错误认知”标签 |
| 放松概念 | `AASM-2021` | `VA-CBTI-2014` | 不给脚本/剂量 |
| 睡眠卫生 | `AASM-2021` | `VADOD-2025`、`CN-2023`、`VA-CBTI-2014` | 辅助组成，不是单独治愈 |
| 安全/适应/延迟 | `VADOD-2025` | `CN-2023`、现有 Safety 规格 | 不做风险分级 |
| 其他睡眠问题 | `VADOD-2025` | `CN-2023`、现有 Safety 规格 | 不诊断 OSA/RLS |
| 依从性/练习 | `CBT-I-ADHERENCE-2022` | `VA-CBTI-2014` | 相关性，不是因果承诺 |
| 维持/复发 | `VA-CBTI-2014` | `AASM-2021` | 不自动恢复旧计划 |

## 9. 待决问题

- `AASM-2021` 与 `VA-CBTI-2014` 对“睡眠限制”的表述范围不同：教育文案只讲机制，不讲参数。
- `CN-2023` 的部分条目只给推荐强度，不给证据等级；不得写成“A 级证据”。
- `VA-CBTI-2014` 的 `Sleep Need Questionnaire` 涉及第三方许可；不复制题目、不做自动计分。
- `VADOD-2025` 的适应/延迟清单不能直接变成用户风险分级；只用于“何时问医生”的教育。
- `SLEEP-EFFORT-2024` 是综述，不是指南；睡眠努力的中文译法和边界需临床/语言审核。
- `GSES-2005` 的题目和计分有版权；只使用构念定义，不复制量表。
- 运动/咖啡因/酒精的具体研究只作为背景，不写成统一阈值或生活处方。
