# Education v2 — 学习设计的研究依据

状态：Phase 1 DRAFT
用途：解释为什么学习模块采用“情境 → 选择 → 后果 → 术语 + 大白话 → 概念簇 → 带走”。
边界：这些是设计依据，不是疗效声明；教育模块不宣称治疗失眠。

## 1. 设计原则与证据

| 原则 | 研究提示 | 在 App 里的实现 |
|---|---|---|
| **情境/案例学习** | 健康职业教育中的 case-based learning 系统评价提示，情境化案例可能提升学习表现和满意度；证据质量不一 | 每节从一个真实睡眠情境开始 |
| **生成/生产性失败** | 先尝试解决问题、再接受讲解，在后续学习中可能带来更深的概念理解；需要后续整合/讲解 | 先让用户选，再给反馈和机制 |
| **概念转变/反驳文本** | 先激活常见误解，再解释为什么不足，再给更准确的解释，有助于概念转变 | 常见做法先被正常化，再讲短期/长期后果 |
| **自我解释** | 让学习者解释“为什么”能促进知识整合；自我解释 meta-analysis 支持 | 比较后问“哪里最意外”“你更常做哪一种” |
| **提取练习** | 低风险回忆 + 反馈比重复阅读更有利于长期保持 | 复习先回忆，再看解释；不评分 |
| **自主支持** | 提供选择、非控制性语言可减少逆反、支持动机 | 不锁定选项，可比较；不用“你应该/必须” |
| **分段** | 用户控制的短分段可降低认知负荷（Mayer 的 segmenting principle） | 2–3 分钟一节，一个情境/决定 |
| **CBT guided discovery / behavioral experiment** | CBT 用协作经验主义：预测、检验、比较结果，而不是治疗师讲道理 | 情境选择 → 看后果 → 比较 → 回到日记观察 |
| **螺旋学习/知识整合** | 同一概念在多个情境中反复出现，有助于迁移和整合，而不是背孤立定义 | 一个概念出现在多个情境课；概念页可选深入 |
| **大白话/健康素养** | 使用日常语言、短句、具体例子，可降低理解门槛；术语后置并解释 | 术语 + 大白话 + “因为……所以……” |
| **依从性** | CBT-I 依从性研究提示自我效能、睡眠信念、支持与坚持相关；不是因果证明 | 解释“为什么记”，降低记录负担；不靠打卡/提醒 |

## 2. 五步交互与原则的对应

```text
情境        → 情境/案例学习、分段
选择        → 生成/生产性失败、自主支持
后果        → 概念转变、即时反馈
术语+大白话 → 健康素养、概念整合
比较/反思   → 自我解释、提取练习
概念簇      → 螺旋学习、知识整合
带走        → 总结/迁移
日记桥      → 自我监测、依从性
观察任务    → 行为实验、把学习带回现实
```

## 3. 为什么不是一个场景只讲一个概念

- CBT-I 的推荐做法往往同时作用于多个机制；
- 如果只讲一个概念，用户会以为“起来”只是一条规则，不知道它为什么有用；
- 把概念簇放在情境里，用户看到的是“一个动作如何同时改变几件事”；
- 概念在多个情境里反复出现，用户逐渐形成系统理解，而不是背 28 条技巧；
- 概念页提供深度，但不挤占 2–3 分钟主课。

## 4. 为什么术语后置

- 用户先有自己的经验，术语才有落点；
- 先给术语会让用户觉得在背名词；
- 术语保留，是为了用户以后看指南/医生时能对上号；
- 大白话解释让初中生能懂，不依赖专业背景。

## 5. 证据限制

- 分支情境/严肃游戏的研究结果不一致，不能宣称“一定优于讲授”；
- 真正起作用的是反馈、比较、自我解释、提取练习、概念整合和后续观察；
- 学习设计不能保证行为改变或症状改善；
- 教育模块不替代治疗，不提供个人睡眠窗口/阈值/药物建议；
- 需要后续做可用性测试、内容审核和真实用户反馈。

## 6. 参考

- Sleep effort scoping review (2024): https://pmc.ncbi.nlm.nih.gov/articles/PMC11597019/
- Case-based learning systematic review: https://pmc.ncbi.nlm.nih.gov/articles/PMC11940068
- Productive failure: https://link.springer.com/article/10.1007/s10459-020-10013-y
- Self-explanation meta-analysis: https://www.jstor.org/stable/44956414
- Retrieval practice meta-analysis: https://journals.sagepub.com/doi/full/10.1177/1475725717695149
- Autonomy-supportive health messages: https://econtent.hogrefe.com/doi/10.1027/2512-8442/a000159
- CBT behavioral experiments: https://www.med.upenn.edu/cbti/assets/user-content/documents/Harvey_BehavioralExperiments.pdf
- CBT-I adherence review: https://pubmed.ncbi.nlm.nih.gov/35398650
- Mayer segmenting principle (overview): https://www.devlinpeck.com/content/mayers-principles-of-multimedia-learning
