# 入床时间沿用增量

日期：2026-11-09
范围：新建日记表单的单一字段省力规则；未改数据库。

## 1. 行为

新建当天记录时，`bedEnteredAtLocal` 可以沿用最近一条已保存且通过 `DiaryValidator` 校验的日记的入床时钟时间：

- 原入床在 sleepDate 前一天晚上 → 新值在新 sleepDate 的前一天同一时刻；
- 原入床在午夜后 → 新值在新 sleepDate 当天同一时刻；
- 该值作为表单答案预填，不是 picker anchor；
- 入床字段显示“已沿用上次的入床时间；点击可修改”；
- 用户点击并确认新时间后，提示消失，保存使用新值；
- 用户完全不改时，保存使用预填值；
- 其他 7 个字段仍为 UNANSWERED；
- 没有历史记录、历史记录无效或偏移不在前一天/当天时不预填；
- 编辑已有记录不预填；
- 预填不写数据库，取消不保存。

## 2. 实现

```text
ui/diary/DiaryForm.kt
ui/diary/DiaryViewModel.kt
ui/diary/DiaryScreen.kt
```

- `DiaryForm` 新增 `bedPrefilled` 表单标记，不进入数据库；
- `DiaryViewModel.beginNewDiary()` 选择最近一条更早的已保存记录；
- `previousBedFor()` 校验历史记录并按日期偏移映射；
- `DiaryScreen` 仅在预填且未修改时显示提示。

## 3. 边界

- 不新增 Room 字段或 migration；
- 不改变 `DIARY_1.0`、`BACKUP_3.1`、`WEEKLY_1.0`、Safety 或 Treatment；
- 不改变历史记录；
- 不把 comment、睡眠质量或其他字段用于推断入床时间；
- 这不是医学规则或治疗建议。

## 4. 测试

新增/更新：

- `DiaryViewModelTest`：无历史不预填、最近记录预填、午夜后偏移、用户修改清除标记、无效历史不预填、未修改时保存预填值；
- `DiaryComposeTest`：预填提示显示与修改后消失；
- 既有 `DiaryFormTest`、日期边界、保存事务和恢复测试保持通过。

## 5. 验证

```text
testDebugUnitTest --offline: PASS
tests=559 failures=0 errors=0 skipped=0

assembleDebug --offline: PASS
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,186,503
sha256: 61928004c1c5effe440cbcf46a2db78c4a21accd8c2dc506951a0d2bd4ca49b7
```
