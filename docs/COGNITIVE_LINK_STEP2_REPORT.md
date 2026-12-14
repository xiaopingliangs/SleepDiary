# 认知联动 Step 2 报告

日期：2026-11-09
范围：只读 adapter + 主题目录加载器 + 测试；未接 UI，未改数据库。

## 完成内容

新增：

```text
ui/publicnav/DiaryNeutralSignalAdapter.kt
ui/publicnav/LearningSignalAdapter.kt
data/education/TopicCatalogLoader.kt
app/src/main/resources/education/education_topic_catalog_1_0.json
```

新增测试：

```text
ui/publicnav/DiaryNeutralSignalAdapterTest.kt   5 tests
ui/publicnav/LearningSignalAdapterTest.kt       6 tests
data/education/TopicCatalogLoaderTest.kt        4 tests
```

## 行为

- `DiaryNeutralSignalAdapter` 只读取最近 7 个本地日历日的有效日记；
- 复用现有 `ContextualEducationMatcher.estimatedSleepDurationMinutes`，不复制公式；
- 无效日期/时间行跳过，不修复、不重写；
- 同一日期重复时，按 `updatedAtUtc` 和 entry ID 确定性选择；
- `LearningSignalAdapter` 只使用当前内容版本的进度、收藏复习和明确笔记关联；
- 不读取 WorkspaceRecord 正文；
- `TopicCatalogLoader` 读取打包 JSON，校验目录版本、内容版本和主题结构；
- `TOPIC-BAD-NIGHT` 映射到现有 `bad_night` Experience 的三个内容 ID；
- 标题和来源不复制，继续由现有 Education registry/Experience 定义提供。

## 边界

- 未修改 `ContextualEducationMatcher`；
- 未修改 Room 实体/DAO/migration；
- 未修改 `BACKUP_3.1`；
- 未修改 Safety、Treatment、周总结；
- 未修改任何 UI 文件；
- 未新增网络权限或依赖。

## 验证

```text
./gradlew.bat testDebugUnitTest --offline --console=plain
BUILD SUCCESSFUL

./gradlew.bat assembleDebug --offline --console=plain
BUILD SUCCESSFUL
```

测试结果：

```text
tests=541 failures=0 errors=0 skipped=0 files=59
```

本步新增测试：

```text
DiaryNeutralSignalAdapterTest: 5 tests, 0 failures
LearningSignalAdapterTest: 6 tests, 0 failures
TopicCatalogLoaderTest: 4 tests, 0 failures
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,026,994
sha256: b02078bd2957a4c77c1d3f98af3929d3087c7207feb7da5f3847c2084ba8659d
```

## 下一步

Step 3：扩展 `ContextualEducationPreference`，增加按主题关闭和 7 天冷却，并加测试。仍然不接 UI、不改数据库。
