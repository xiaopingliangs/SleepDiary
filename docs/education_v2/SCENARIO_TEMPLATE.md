# Education v2 — 情境课模板

状态：Phase 1 DRAFT
适用：`EDUCATION_CONTENT_2.0` 的每一节
目标：2–3 分钟；一个情境；一个决定；2–6 个概念；术语 + 大白话。

## 1. Front matter

```text
scenarioId:          S0-01 … S6-05
moduleId:            M0 … M6
title:               用户会问的问题
objective:           学完这一节，用户能说清/区分什么（一句话）
estimatedMinutes:    2–3
learningType:        ORIENTATION / MEASUREMENT / BEHAVIOR / COGNITION /
                     MIXED / SAFETY / REFLECTION
interactionPattern:  SCENARIO_CHOICE / BELIEF_TEST / DIARY_BRIDGE /
                     SAFETY_SCENARIO / REFLECTION
cbtiDomain:          D-ASSESS / D-REG / D-MAINT / D-BEHAV / D-COG /
                     D-RELAX / D-SAFE / D-MAINTAIN
conceptRefs:         2–6 个 conceptId
sourceRefs:          sourceId + locator（至少一个）
claimRefs:           claimId（至少一个）
boundaryNotice:      GENERAL_EDUCATION / SAFETY_CONTEXT / SELF_REFLECTION
reviewStatus:        DRAFT / SOURCE_CHECKED / CLINICAL_REVIEWED /
                     RIGHTS_CLEARED / PUBLISHED
```

## 2. 情境

```text
scene:              2–3 句，具体到时间/地点/动作/念头
decisionPrompt:     用户要做的决定
```

规则：

- 具体、日常、真实；
- 不制造恐惧；
- 不出现“你是不是得了失眠”；
- 最多一个核心冲突；
- 不使用真实患者故事。

## 3. 选项

```text
optionId:
text:
role:               COMMON / PARTIAL / CBTI_RECOMMENDED / SAFETY_RISK
validation:
shortTerm:
longTerm:
termCards:          [conceptId...]
boundary:
```

规则：

- 2–3 个选项；
- 必须有 1 个 `CBTI_RECOMMENDED`；
- 可以有 `COMMON`、`PARTIAL`；
- 选择前不显示 `role`；
- 选项顺序不要固定把 CBT-I 放最后；
- 选项文字具体，不写“正确做法/错误做法”。

## 4. 反馈

### COMMON

```text
这很常见。
短期：……
长期：……
CBT-I 把这个叫【术语】。大白话：……
为什么会这样：……
[看看 CBT-I 推荐的做法]
```

### PARTIAL

```text
这一步有帮助：……
但它可能还不够/可能变成新的控制：……
CBT-I 更常建议：……
```

### CBTI_RECOMMENDED

```text
这是 CBT-I 在这个情境里的推荐做法。
CBT-I 把这个叫【术语】。大白话：……
为什么：……
这里还连着：
- 【术语 2】大白话：……
- 【术语 3】大白话：……
一句话串起来：……
注意：具体怎么做，需要结合你的情况和专业评估。
[展开概念页] [看看其他选择]
```

### SAFETY_RISK

```text
这个选择不安全。
为什么：……
更安全的顺序：……
不要靠意志硬撑/不要只靠咖啡。
[看看更安全的选择]
```

## 5. 术语卡

每个 `termCard`：

```text
conceptId:
term:              刺激控制
plain:             让床重新变成“睡觉的地方”，不是“躺着发愁的地方”
why:               你起来做点安静的事，等困了再回床，床就更容易和睡着联系在一起
boundary:          具体怎么做、多久回床，需要结合评估
```

规则：

- 先场景，后术语；
- 术语后马上给大白话；
- 大白话让初中生能懂；
- 不连续堆术语；
- 术语卡可以展开概念页。

## 6. 比较

```text
comparison:
  - optionId / 短期 / 长期
  - optionId / 短期 / 长期
  - optionId / 短期 / 长期
cbtiRecommendedOptionId:
```

明确标出：

> **CBT-I 在这个情境里的推荐做法是 B。**

不是“三种选择各有道理”。

## 7. 反思

```text
reflectionPrompt:
  - 你更常做哪一种？[A] [B] [C] [说不清]
  - 哪一个结果最让你意外？[可选输入]
```

规则：

- 不评分；
- 不把选 CBT-I 选项称为“正确”；
- 不把选常见选项称为“失败”；
- 可跳过；
- 只有主动保存才进入学习记录。

## 8. 带走与日记桥

```text
takeaway:      1 句，≤40 字，概念总结，不是行动指令
diaryBridge:   和 8 个日记字段的关系；不新增字段
```

## 9. 保存与完成

```text
save:
  - 保存最后选择 optionId（EducationCommittedChoice）
  - 保存可选反思（WorkspaceRecord + EducationRecord）
  - 标记完成（EducationProgress）

skip:
  - 不保存选择/反思
  - 只标记完成

labels:
  - 保存这次选择并完成
  - 不保存，完成
```

## 10. 安全课特殊规则

- `SAFETY_RISK` 立即明确“不安全”；
- 不相对化；
- 先给安全替代方案；
- 不计算风险分数；
- 不诊断；
- 不替代急诊/医生；
- 不提供药物、法律、职业资格建议；
- 保存“我记住的安全做法”，不保存危险选择；
- 急性自伤/自杀信号退出教育流程，指向现有 Safety 帮助页。

## 11. 语言规则

推荐：

- “这很常见”
- “CBT-I 把这个叫……”
- “大白话：……”
- “短期可能……长期可能……”
- “这更接近 CBT-I 的做法”
- “具体怎么做，需要结合评估”

避免：

- “你错了”“错误认知”“灾难化思维”
- “正确/错误”“应该/必须”
- “治愈”“保证”“一定有效”
- “只要……就能……”
- “你这是……”
- “适合/不适合 CBT-I”

## 12. QA checklist

- [ ] 一节只讲一个情境/决定；
- [ ] 情境具体、真实；
- [ ] 2–3 个选项；
- [ ] 至少 1 个 `CBTI_RECOMMENDED`；
- [ ] 选择前不标注答案；
- [ ] 每个选项有 shortTerm / longTerm / termCards / boundary；
- [ ] CBT-I 推荐至少解释 2 个概念；
- [ ] 术语后置，大白话可读；
- [ ] 有比较、takeaway、diaryBridge；
- [ ] 2–3 分钟；
- [ ] 至少 1 个来源 + locator；
- [ ] 无个人处方/诊断/治疗参数；
- [ ] 无原始 manifest 字段；
- [ ] 点选项不写数据库；
- [ ] 只有明确保存/完成才写；
- [ ] 1.5x 字体可读；
- [ ] TalkBack 可读。

## 13. 正文骨架

```text
【情境】
……

【你会怎么做？】
A. ……
B. ……
C. ……

[点 A]
这很常见。……
短期：……
长期：……
CBT-I 把这个叫【术语】。大白话：……
[看看 CBT-I 推荐的做法]

[点 B]
这是 CBT-I 在这个情境里的推荐做法。
CBT-I 把这个叫【术语】。大白话：……
为什么：……
还连着：
- 【术语 2】大白话：……
- 【术语 3】大白话：……
一句话串起来：……
注意：具体怎么做，需要结合评估。
[展开概念页] [看看其他选择]

[点 C]
……

【比较】
A：短期…… / 长期……
B：短期…… / 长期……
C：短期…… / 长期……
CBT-I 推荐：B

你更常做哪一种？[A] [B] [C] [说不清]
哪一个结果最让你意外？[可选]

【带走一句话】
……

【这和你记录的关系】
……

[保存这次选择并完成] [不保存，完成]
```
