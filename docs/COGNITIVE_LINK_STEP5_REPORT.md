# 认知联动 Step 5 报告

日期：2026-11-09
范围：真实备份对比、触发规则修正、测试；未改数据库。

## 1. 两份备份的对比

文件：

```text
D:\迅雷下载\SleepDiary_backup_20261109_191722.json
D:\迅雷下载\SleepDiary_backup_20261109_210206.json
```

结论：

- 两份都是 `BACKUP_3.1`、App `0.2.2`、`CBT-I Protocol = NONE`；
- 日记 64 条，连续覆盖 `2026-09-07` 到 `2026-11-09`，无缺日、无重复日期；
- 周总结 16 条，其中 9 个当前周期 + 7 条历史修订；
- Safety 1 份，`COMPLETED`，`NO_MAJOR_FLAG`；
- Workspace、InputSnapshot、Treatment 均为空；
- 两份备份的日记 canonical SHA-256 相同：
  `08f7f9f7f8ba779757cf9480352d0e5c34ea86ea34e6b54d7b4787186fff6e3c`
- 两份备份的周总结 canonical SHA-256 相同：
  `df9c8e76109748f15340db3ad362f706625bdb8da663f4f4605d2e97b26f9fdb`
- 唯一实质差异：最新版多了一条教育进度
  `SCENE-CH01-WHY-MORNING`（`COMPLETED`），教育位置的时间戳也从
  `2026-11-06T12:53:29Z` 更新到 `2026-11-09T13:01:25Z`，场景仍相同。

## 2. 数据质量发现

64 条日记中有 2 条旧异常行：

- `2026-09-20`：`bedEnteredAtLocal` / `trySleepAtLocal` 为 `2026-09-19T00:00:00`，入床到离床约 31 小时；
- `2026-09-25`：`bedEnteredAtLocal` / `trySleepAtLocal` 为 `2026-09-24T00:00:00`，约 30.5 小时。

处理保持原设计：

- 原始行保留，不修复、不删除、不重写；
- 当前第 2 周 revision 2、第 3 周 revision 3 已排除这两条；
- 历史 revision 保留，可追溯；
- 新的联动 adapter 会跳过这两条。

## 3. 触发规则修正

检查最近 7 天（2026-11-03 至 2026-11-09）的估计睡眠：

```text
425, 420, 440, 430, 385, 405, 430 分钟
```

没有 ≤240 分钟的记录，所以旧的短睡眠规则不会在这份真实数据上触发。

新增第二条规则：

```text
RECENT_LOW_SUBJECTIVE_QUALITY_TO_COGNITIVE_EXPERIENCE_1
```

- 最近 7 天有效日记 ≥ 3 天；
- 其中至少 2 天 `sleepQuality <= 2`；
- 学习状态排除、关闭/冷却与短睡眠规则相同；
- 两条规则同时命中时，质量规则优先，仍然最多一条建议。

`DiaryNeutralSignal` 新增：

```text
lowQualityDayCount
mostRecentLowQualityEntryId
mostRecentLowQualityDate
mostRecentLowQualityScore
mostRecentLowQualityMinutes
```

`sleepQuality` 是用户自己的 1–5 主观评分，不是临床阈值；界面只说“你给自己的睡眠质量评分较低”。

以当前备份的最近 7 天数据，`sleepQuality <= 2` 有 3 天，因此质量规则本身会命中。

但最新备份中 `SCENE-CH05-CARD1`（`bad_night` 的 sceneId）已是 `COMPLETED`，所以按学习状态过滤，当前真实数据不会主动显示建议。这是设计预期：已经完成过的主题不自动重复推荐，仍可从“了解”首页手动进入。若要验证建议卡片，应使用未完成 `bad_night` 的测试数据，或在测试副本中清除该条学习进度；不要修改真实备份。

## 4. 验证

```text
./gradlew.bat testDebugUnitTest --offline --console=plain
BUILD SUCCESSFUL

./gradlew.bat assembleDebug --offline --console=plain
BUILD SUCCESSFUL
```

测试结果：

```text
tests=553 failures=0 errors=0 skipped=0 files=61
```

新增/更新测试：

- `CognitiveLinkServiceTest`：18 tests；
- `DiaryNeutralSignalAdapterTest`：6 tests；
- `CognitiveLinkBoundaryTest`：1 test，检查 `domain.link` 不依赖 Room/Treatment/Safety/Android；
- 质量规则触发、单晚不触发、双触发优先级、低质量计数。

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,186,601
sha256: 62edc76493744b617adc5448f397302c61b384bcd2d6e6ce4f9073e2397541a5
```

## 5. 数据保留

本步没有改：

- Room schema / migration；
- `BACKUP_3.1`；
- Diary/Safety/Weekly/Workspace/Education 用户表；
- 现有 `ContextualEducationMatcher`；
- 真实备份文件（只读检查，未复制进项目）。

下一步仍是真机覆盖安装验证；当前 ADB 无设备连接。
