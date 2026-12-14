# SleepDiary 0.3.0 开发候选记录

日期：2026-11-11
状态：**开发候选（RC candidate），不是正式发布、不是医疗器械。**

## 1. 版本

```text
App: 0.3.0
versionCode: 5
SPEC: SPEC-0.3.0
Room: 9
BACKUP_3.2
EDUCATION_DATA_1.1
EDUCATION_EXPORT_1.1
CBT-I Protocol: NONE
```

## 2. 本版包含

- 睡眠日记、历史、中性 7/14 天统计、周总结；
- 日记的次数/时长/质量选项改为全屏纵向排列，时间/日期选择器保持不变；
- 所有时长选项固定为 15 分钟一段（0、15、30……240）；“其他”只接受 0–1440 内 15 的倍数；
- 旧记录中的 5/10/20/25 分钟值原样显示、原样保留，不自动取整；只有明确选择新的 15 分钟值才更新；
- 全局视觉改为暖麦色/陶土/可可体系：背景一层晨光渐变，卡片和标题改实色，次按钮改浅陶土实底；
- 加入克制的月亮/星星装饰（今日、了解、睡眠日记、全屏选项页、分区标题），装饰不进入 TalkBack；
- 认知联动主题建议与主观质量触发；
- 入床时间沿用（仅新建日记的唯一预填字段）；
- 三个 Experience 的 5 标签信念自评/复评：
  - `bad_night`
  - `sleep_effort`
  - `morning_time`
- “我的信念记录”只看自己的前后标签，不显示数字或评价；
- 运行检查与问题报告；
- 有界本地诊断事件日志；
- 完整备份 `BACKUP_3.2`、旧备份兼容导入、Education export 1.1。

## 3. 自动化验证

```text
testDebugUnitTest --offline: PASS
tests=586 failures=0 errors=0 skipped=0

assembleDebug --offline: PASS
```

APK：

```text
app/build/outputs/apk/debug/app-debug.apk
bytes: 12,220,555
sha256: dc4b7ca5713ce9418e482c6a0d14e77aa214693c21ac743afa37ae4d94129479
```

视觉审查渲染：

```text
work/orange-ui-renders/current/
```

浅色/深色 Today、History、Learn、Me、Diary、空表单、全屏时长选项、详情页截图已重新生成；这些是 Robolectric 渲染，不是真机截图。

## 4. 已完成的真实数据验证

- 2026-11-09 两份真实备份对比：日记 64 条、周总结 16 条完全一致；最新版只多一条教育进度；
- 导入后重新导出：规范化完整 JSON 除导出时间外完全一致；
- CSV 64 行，按 id 与备份日记逐字段一致；
- 2 条旧异常时间行保留原值，当前周总结 revision 已排除。

## 5. 迁移和兼容

- Room 1→2→3→4→5→6→7→8→9 全部显式、非破坏性；
- Room 7→8 只新增 `education_belief_rating`；
- Room 8→9 只更新 AppState 技术 backup marker；
- `BACKUP_1.0`–`3.1` 仍可导入；旧格式 belief ratings 恢复为空；
- Diary/Safety/Weekly/Treatment 和原 Education 五表语义不变；
- 未使用 destructive migration。

## 6. 尚未完成 / 不得宣称

- **真机验收未完成**：当前 ADB 无设备连接；
- 未在真实设备上验证：15 分钟时长选项、旧 5/10/20 分钟值保留、“其他”拒绝非 15 倍数、暖色浅/深色主题、升级安装、`BACKUP_3.2` SAF round-trip、Sharesheet/FileProvider、中文 IME、旋转/进程死亡、无障碍、离线；
- 教育内容许可链仍未闭合，V4 内容和来源不得因本版通过自动化测试而视为已获公开发布许可；
- 当前是 debug 签名候选包，不是生产包或医疗器械；
- 未提交 Git；工作树包含本版全部增量。

## 7. 真机验收重点

1. 旧 0.2.2 数据覆盖安装，保留约两个月日记；
2. 检查 Room 9、日记 UUID/时间、周总结、Safety、Education 状态；
3. 打开含旧 5/10/20 分钟值的记录：显示原值，关闭选择页后不变；选择 30 分钟后更新；
4. SOL/WASO/入睡延迟/离床延迟的“其他”输入 25 不能确认，30 可以；
5. 暖色浅色/深色 Today、History、Learn、Me、Diary、全屏选项页；月亮/星星不遮挡文字、不被 TalkBack 朗读；
6. `BACKUP_3.2` 导出→预览→替换恢复→回读；
7. 信念自评/复评三个主题，5 标签无数字；
8. 我的信念记录只显示标签；
9. 运行检查/问题报告 SAF 导出，取消/失败不显示成功；
10. 诊断日志有界、无敏感内容；
11. 离线、深色模式、大字体、TalkBack、中文 IME。
