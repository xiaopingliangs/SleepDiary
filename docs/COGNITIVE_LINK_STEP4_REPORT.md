# 认知联动 Step 4 报告

日期：2026-11-09
范围：UI 接线 + UI 测试；未改数据库。

## 完成内容

修改：

```text
ui/PublicSleepDiaryApp.kt
ui/publicnav/PublicShell.kt
ui/education/PublicEducationExperience.kt
domain/education/ContextualEducationMatcher.kt
```

新增/更新测试：

```text
ui/PublicShellTest.kt
```

## 接线行为

- `PublicSleepDiaryApp` 读取现有 `EducationRepository.snapshot()`，构造 `LearningSignal`；
- 使用 `DiaryNeutralSignalAdapter` + `CognitiveLinkService` 生成最多一条建议；
- `TopicSuggestion` 映射为现有 `ContextualEducationSuggestion`，继续复用“今日 / 了解”两条现有入口；
- 标题取现有 `EducationExperienceDefinitions` 的 Experience 标题，不在目录重复；
- 学习状态读取失败时 fail closed，不显示建议；
- “今日”和“了解”卡片增加“不用了”；
- 关闭写入现有本地 SharedPreferences，并立即重算隐藏；
- “为什么看到这个？”显示中性天数说明 + 本机匹配/非诊断边界；
- “我的”开关文案改为“根据本机日记显示相关话题”。

## 边界

- 没有新增导航目的地；
- 没有修改 Room 实体/DAO/migration；
- 没有修改 `BACKUP_3.1`；
- 没有修改 Safety、Treatment、周总结；
- 没有删除现有 `ContextualEducationMatcher` 或旧测试；
- 在现有 Orange UI 工作树上增量修改，没有覆盖原有布局/配色。

## 验证

```text
./gradlew.bat testDebugUnitTest --offline --console=plain
BUILD SUCCESSFUL

./gradlew.bat assembleDebug --offline --console=plain
BUILD SUCCESSFUL
```

测试结果：

```text
tests=548 failures=0 errors=0 skipped=0 files=60
```

`PublicShellTest`：6 tests，包含新增的“不用了”关闭测试。

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,186,601
sha256: 6e0d18759cd07414bc0ed1421ec8ef496e3a6598f3bf5ae95127f9fd59bd79d6
```

## 下一步

Step 5：真机覆盖安装验证。重点：

- 保留约两个月睡眠日志；
- 覆盖安装不卸载、不清数据；
- Room 仍为 7，不触发 migration；
- 日记 UUID/时间/周总结/Education 五表不变；
- `BACKUP_3.1` 导出/恢复仍正常；
- 建议显示、关闭、7 天冷却、离线使用。
