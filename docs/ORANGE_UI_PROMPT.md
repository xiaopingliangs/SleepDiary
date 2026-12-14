# 给 SleepDiary 代理的执行指令

> **历史版本提示（2026-11-11）：** 本 prompt 对应 1.0 的“径向渐变 / 深棕次按钮”方案，已被 `docs/ORANGE_UI_SPEC.md` 1.1 的“背景晨光 + 暖色实底 + 浅陶土次按钮”取代。不要按本文件第 3 节的旧渐变要求执行；以 1.1 规格为准。

把下面整段发给 SleepDiary 项目里的 coding agent。发之前确认它已经能读到 `docs/ORANGE_UI_SPEC.md`。

---

你是 SleepDiary 的 Android / Jetpack Compose 实现代理。请执行一次 **只改视觉层** 的换肤，不要改行为。

## 用户批准声明

我（用户）批准将 SleepDiary 的视觉方向从当前低饱和蓝灰改为 **暖橙渐变**，参考 RawWave 的设计语言。该批准仅覆盖视觉层：颜色、渐变、字体、形状、间距、组件外观、页面视觉层级。

产品、临床、数据、安全、导航、导出、备份、权限和交互行为全部不变。`docs/ORANGE_UI_SPEC.md` 是本次视觉变更的附录；`UX_SPEC.md` 仍然是行为、流程和无障碍的最高约束。

## 硬约束

1. 先读 `AGENTS.md`、`docs/ORANGE_UI_SPEC.md`、`UX_SPEC.md` 第 2 / 12 / 25 节，再读 `ui/theme/Theme.kt` 和四个主页面的现有实现。
2. **不要修改受保护文件**：`AGENTS.md`、`PRODUCT_SPEC.md`、`CLINICAL_BOUNDARIES.md`、`DATA_SCHEMA.md`、`EVIDENCE.md`、`UX_SPEC.md`、`IMPORT_EXPORT_SPEC.md`、`VERSIONING_AND_TRACEABILITY.md`、`TEST_PLAN.md`。如果必须改 `UX_SPEC.md`，先给 diff 和建议，等用户确认。
3. **不要改行为**：Room entity/DAO/schema/migration、ViewModel、Repository、领域计算、安全分流、CBT-I 协议、导航 route、`testTag`、保存/退出/分享/导出/备份逻辑，全部保持原样。
4. **不要改文案含义**。可以调整排版、字号、颜色、换行；不要改写医学、临床、安全、隐私文案。
5. **不要新增依赖**，不要引入 WebView、图片替代原生 UI、第三方 UI 库、字体文件、动画库。
6. **不要申请 `INTERNET`**，不要加广告、统计、遥测、云服务。
7. 保留 `finishAndRemoveTask()` 的退出方式；不要使用 `System.exit()` / `Process.killProcess()`。
8. 只使用项目现有稳定版依赖；不要升级 Compose/Material 版本。

## 任务

### 1. 审计

先列出：

- 当前 `Theme.kt` 的 `ColorScheme`、Typography、Shapes。
- 所有硬编码旧蓝灰色值的文件。
- Today / History / Learn / Me / Diary 五个页面中，哪些按钮是 filled primary、哪些应该是 list row / secondary。
- 现有 `testTag` 和 UI 测试依赖的选择器。

把审计结果写进回复，不要直接改代码。

### 2. Theme 层

按 `docs/ORANGE_UI_SPEC.md` 实现：

- `SleepDiaryPalette` + `LightOrangePalette` + `DarkOrangePalette`。
- `LocalSleepDiaryPalette`。
- `toColorScheme()` 映射到 Material 3。
- `SleepDiaryTypography`、`SleepDiaryShapes`。
- 更新 `SleepDiaryTheme`，浅色/深色都生效。

要求：

- 不再硬编码旧蓝灰。
- 不强制深色；跟随系统。
- 不改变 `MaterialTheme` 的调用方式，现有组件仍能工作。

### 3. 基础组件

先做 5 个，不要先改页面：

- `OrangePrimaryButton`：低对比同色纵向渐变、52dp 最小高度、白字、自动换行。
- `OrangeSecondaryButton`：浅陶土 `primaryContainer` 实底、48dp 最小高度。
- `OrangeCard`：暖色实底（`surface` 或关键卡 `surfaceAccent`）、22dp 圆角、1dp `outlineVariant`、无阴影。
- `StatusPill`：Neutral / Success / Warning / Error，文字 + 颜色。
- `OrangeListRow`：54dp 最小高度、主文字 + 可选说明 + 右侧 `›`。

如时间允许，再做 `OrangeActionSheet` / `OrangeTopBar` / `OrangeBottomNav`。不要用未主题化的平台 `AlertDialog` 作为消费者菜单。

### 4. 逐屏替换

顺序：

1. **Today**：顶部状态卡（已保存/未填写）+ 一个 filled primary；其他操作改 secondary / list row。
2. **History**：7/14 FilterChip、平均数据卡、周总结卡、分享用次按钮。
3. **Learn**：四个入口改卡片或列表行，不再一排大按钮。
4. **Me**：按 section 分组，条目用列表行；Switch 用主色；退出单独放最后。
5. **Diary form**：保留字段顺序和校验；输入框 14dp 圆角；错误文字 + 图标；保存是唯一 filled primary。
6. **对话框/安全页**：只换外观，不改文案和分流逻辑；危险状态才用 `error` 色。

每改完一屏，跑一次相关测试；不要一次性重写所有 screen。

### 5. 验证

必须执行：

- 项目现有 Gradle Wrapper 的 `testDebugUnitTest`。
- `assembleDebug`。
- 如果项目已有 Compose UI 测试 / Robolectric 渲染，继续跑。
- 检查 merged manifest 没有新增 `INTERNET`。
- 检查没有修改 Room schema / 备份格式 / 版本常量。

视觉检查：

- Light / Dark 两套都看。
- 系统字体 1.5x 不裁字。
- 所有可点击目标 ≥ 48dp。
- 状态不只靠颜色。
- 主按钮白字对比度 ≥ 4.5:1。
- 渐变标题只用于 ≥ 20sp bold；小字用实色。

截图：

- Today / History / Learn / Me / Diary 各一张 Light，至少 Today / Me 各一张 Dark。
- 放到 `work/orange-ui-renders/`，不要提交大图，除非用户要求。
- 截图是 Robolectric/本机渲染就注明，不冒充真机。

### 6. 输出

回复里给出：

1. 改动文件清单。
2. 新增文件清单。
3. 未修改的受保护文件确认。
4. 测试命令和结果（通过/失败/跳过）。
5. Light/Dark 截图路径。
6. 对比度检查结果。
7. 仍然存在的视觉问题或未完成项。
8. 如果某处做不到（例如 Compose 版本不支持 `TextStyle(brush=...)`），说明原因和替代方案，不要静默降级。

## 停止条件

遇到以下情况先停下来问，不要自行决定：

- 需要改 `testTag`、导航 route、ViewModel、Room、备份格式才能完成视觉调整。
- 需要改医学/安全/隐私文案的含义。
- 需要新增依赖、权限、字体文件或网络能力。
- 视觉规格与 `UX_SPEC.md` 的无障碍/行为要求冲突。
- 某个页面的结构调整会改变保存、退出、分享、导出行为。

## 一句话目标

把 RawWave 的“暖底、白卡、1dp 描边、22dp 圆角、重标题、中心偏亮径向渐变按钮、一屏一个主操作”移植到 SleepDiary；主色从绿换成低饱和陶土橙；只改视觉层，不改数据、临床、导航和行为。
