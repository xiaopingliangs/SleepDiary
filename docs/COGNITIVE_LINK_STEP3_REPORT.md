# 认知联动 Step 3 报告

日期：2026-11-09
范围：本地偏好扩展 + 测试；未接 UI，未改数据库。

## 完成内容

修改：

```text
ui/publicnav/ContextualEducationPreference.kt
```

新增测试：

```text
ui/publicnav/ContextualEducationPreferenceTest.kt   6 tests
```

## 行为

- 保留现有全局开关 `isEnabled()/setEnabled()`；
- 新增按主题关闭 `dismiss(topicId, at)`；
- 新增 7 天冷却判断 `isDismissed(topicId, at, cooldown)`；
- 新增清除关闭状态 `clearDismissal(topicId)`；
- 关闭状态只写现有 `public_education_matching` SharedPreferences；
- 不进入 Room、不进入备份；
- 时钟倒退时按“仍在关闭期”处理，避免重复出现；
- 不同主题互不影响。

## 边界

- 未修改 UI 调用点；
- 未修改 Room 实体/DAO/migration；
- 未修改 `BACKUP_3.1`；
- 未修改 Safety、Treatment、周总结；
- 未修改现有 `ContextualEducationMatcher`。

## 验证

```text
./gradlew.bat testDebugUnitTest --offline --console=plain
BUILD SUCCESSFUL

./gradlew.bat assembleDebug --offline --console=plain
BUILD SUCCESSFUL
```

测试结果：

```text
tests=547 failures=0 errors=0 skipped=0 files=60
```

本步新增测试：

```text
ContextualEducationPreferenceTest: 6 tests, 0 failures
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,026,994
sha256: 4fa41382345b6ae8d22aa26a48db3b0d2ff5f4b3d4e2dc07d838670f658f90f9
```

## 下一步

Step 4：把 `CognitiveLinkService`、两个 adapter、主题目录和关闭偏好接入 `PublicSleepDiaryApp`、`PublicShell`、`PublicEducationExperience`。仍然不改数据库。
