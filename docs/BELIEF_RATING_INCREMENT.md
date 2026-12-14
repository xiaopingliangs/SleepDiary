# 信念自评/复评增量

日期：2026-11-09
状态：Step A（Room 8 + repository）、Step B（BACKUP_3.2 + EDUCATION_EXPORT_1.1）和 UI 已完成。
未完成：真机验证。

## 1. 目标

为 Public Edition 的 L2 教育层增加一个可选的、用户主动提交的 5 级标签式信念自评与复评（不显示数字）：

- 阅读前：“你现在有多相信这句话？”
- 一周后：“现在呢？”
- 只显示用户自己的前后变化；
- 不打分、不排名、不评价、不自动推断；
- 不进入 Treatment，不改变 Safety、周总结或治疗状态。

第一版覆盖两个现有 Experience：

```text
beliefId = BELIEF-BAD-NIGHT-CATASTROPHIC-1
experienceId = bad_night
statement = 才睡四个小时，明天不行了。

beliefId = BELIEF-SLEEP-EFFORT-1
experienceId = sleep_effort
statement = 得赶紧想办法睡着，再拖下去明天更难受。

beliefId = BELIEF-MORNING-EARLY-1
experienceId = morning_time
statement = 没睡够还硬要早起，这不是自虐吗？
```

界面只显示 5 个标签，不显示数字：

```text
1 完全不相信
2 比较不相信
3 一半一半
4 比较相信
5 非常相信
```

## 2. 数据模型

新增 Room 8 表：

```text
education_belief_rating
  contentVersionId TEXT NOT NULL
  beliefId TEXT NOT NULL
  experienceId TEXT NOT NULL
  beforeValue INTEGER NULL      1..5（界面只显示标签）
  beforeAtUtc TEXT NULL
  afterValue INTEGER NULL       1..5（界面只显示标签）
  afterAtUtc TEXT NULL
  educationDataSchemaVersion TEXT NOT NULL   EDUCATION_DATA_1.1
  PRIMARY KEY (contentVersionId, beliefId)
  INDEX (experienceId)
```

规则：

- 每个 contentVersionId + beliefId 只有一行；
- before/after 分别更新，互不清除；
- 只有明确“保存”才写库；打开页面、看到评分、滚动都不写；
- 预填/预览不写库；
- `beforeValue` 与 `beforeAtUtc` 同有同无；`afterValue` 与 `afterAtUtc` 同有同无；
- 值必须是 1–5 的整数；界面只显示对应标签，不显示数字、分数或百分比；
- 清除必须由用户明确操作；
- 不保存点击、停留、阅读轨迹或自动推断。

## 3. 版本与迁移

Step A：

```text
Room 7 → 8
新表 education_belief_rating
现有表结构/数据不变
```

Step B：

```text
Room 8 → 9：只更新 AppState 技术 backup marker
EDUCATION_DATA_1.0 → 1.1
BACKUP_3.1 → 3.2
EDUCATION_EXPORT_1.0 → 1.1
```

Step B 已完成。UI 入口仍未开放；在 UI 完成前不会产生评分数据。

## 4. Repository 合同

新增：

```text
EducationRepository.saveBeliefBefore(version, beliefId, experienceId, value)
EducationRepository.saveBeliefAfter(version, beliefId, experienceId, value)
EducationRepository.clearBeliefRating(version, beliefId)
EducationUserDataSnapshot.beliefRatings
```

- 校验 content version 在当前 registry 中存在；
- 校验 beliefId/experienceId 非空；
- 校验 value 1..5；
- 使用注入的 Clock；
- 事务内 upsert + 回读；
- 不依赖 Treatment、Safety、Diary 或 UI Experience 定义；
- 不自动创建 progress、review、note 或 position。

## 5. 边界

- 不读取或分析用户文字；
- 不根据评分生成建议；
- 不改变认知联动规则（`LearningSignal.beliefRatings` 仍预留，当前规则不消费）；
- 不改变 `CBT-I Protocol = NONE`；
- 不改变 Safety、周总结、Diary 字段；
- 不新增网络、遥测或远程存储。

## 6. 测试

- 未保存时无行；
- before/after 分别保存和回读；
- 重复保存同一侧更新该侧，不清除另一侧；
- 0 和 10 边界可用，-1/11 拒绝；
- 未知 content version 拒绝；
- 空 beliefId/experienceId 拒绝；
- clear 只删除指定行；
- snapshot 包含 beliefRatings；
- Room 7→8 migration 保留现有数据并创建空表；
- Room 8→9 只更新技术 backup marker；
- `BACKUP_3.2` round-trip 包含 beliefRatings；
- 旧 1.0–3.1 备份恢复 beliefRatings 为空；
- `EDUCATION_EXPORT_1.1` JSON/TXT 包含 beliefRatings，且不包含课程正文或其他域；
- 旧表、Diary、Safety、Weekly 不变。

## 7. UI

`bad_night`、`sleep_effort` 和 `morning_time` Experience 增加两张可选卡片：

- 开始前：5 个模糊标签（完全不相信、比较不相信、一半一半、比较相信、非常相信）；
- 看完后：同一组标签，仅当 before 已存在时显示；
- 两者都存在时只显示“之前：……”和“现在：……”，不显示数字、分数、差值、箭头或“改善/退步”。

只有点击标签才写库；不点击即跳过；可再次点击修改；不写进度、复习、笔记或 Treatment。

“了解”首页在存在评分时显示“我的信念记录”：只列已有主题，显示原有信念句和之前/现在标签；没有 after 时显示“还没有复评”；不显示数字、差值、箭头或评价。

## 8. 当前验证

```text
testDebugUnitTest --offline: PASS
tests=574 failures=0 errors=0 skipped=0

assembleDebug --offline: PASS
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,342,797
sha256: 162bbd6a57208510f9717b899a52cab5548341799eb280905b39cf522000a059
```

## 9. 数据保留

- 迁移只新增空表，不删表、不重建、不重写现有行；
- 不修改 `SleepDiaryEntry`；
- 不修改现有 Education 五表；
- 不修改 `BACKUP_3.1` schema 或 sample；
- 在 Step B 前，备份仍按 3.1 工作；由于没有 UI 入口，正常用户不会产生评分数据。
