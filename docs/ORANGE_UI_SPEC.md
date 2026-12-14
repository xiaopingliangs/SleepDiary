# SleepDiary 暖橙视觉系统规格

版本：1.1  
日期：2026-11-11  
状态：暖色舒适版已实现，待真机验证  
来源：RawWave 0.12.13 的 `:designsystem`（`RwTheme.kt` / `RwComponents.kt` / `RwDialogs.kt`）的早期结构，以及 SleepDiary 0.3.0 的暖色修订  
适用：SleepDiary Public Edition（Kotlin + Jetpack Compose + Material 3）

> 这不是产品、临床或数据规格。它只描述视觉层：颜色、渐变、字体、圆角、间距、组件外观和屏幕层级。
>
> 用户在 2026-11-08 要求把 SleepDiary 从低饱和蓝灰改为暖色；2026-11-11 进一步要求整体更温馨、舒适，并指出重复渐变单调、难受。1.1 版因此把渐变收回到背景的一层很轻的晨光，卡片和标题改为暖色实底，次级按钮改为浅陶土实底，并加入克制的月亮/星星装饰。该变更只作用于视觉层，不改变睡眠日记、CBT-I 边界、安全问询、数据、导出、备份、导航和既有交互行为。

---

## 0. 先读：边界与冲突处理

### 0.1 只改视觉层

允许改：

- `ui/theme/Theme.kt` 中的颜色、Typography、Shapes。
- 新增 `ui/theme` 下的 palette / component 文件。
- 各 screen 的 Compose 布局、颜色、字体、间距、圆角、背景、按钮层级。
- 对话框、底部菜单、输入框的外观。
- 不改变含义的视觉性文案排版（例如把状态从一行普通文字改成状态卡 + 状态 pill）。

不允许改：

- Room entity、DAO、schema、migration、备份格式。
- ViewModel、Repository、领域计算、安全分流、CBT-I 协议。
- 导航 route、`testTag`、测试选择器、保存/退出/分享/导出的行为。
- 医学、临床、安全、隐私文案的含义。
- `INTERNET` 权限、离线约束、依赖集合。
- `System.exit()` / `Process.killProcess()` 等强制退出方式。

### 0.2 受保护文件

以下文件未经用户明确批准不得修改。本规格不替代它们：

- `AGENTS.md`
- `PRODUCT_SPEC.md`
- `CLINICAL_BOUNDARIES.md`
- `DATA_SCHEMA.md`
- `EVIDENCE.md`
- `UX_SPEC.md`
- `IMPORT_EXPORT_SPEC.md`
- `VERSIONING_AND_TRACEABILITY.md`
- `TEST_PLAN.md`

本文件作为 **视觉附录** 使用，放在 `docs/ORANGE_UI_SPEC.md`。如与 `UX_SPEC.md` 冲突：

1. 行为、流程、无障碍底线以 `UX_SPEC.md` 为准。
2. 颜色、渐变、字体、形状以本文件为准。
3. 不确定时停下来，给出 diff 和建议，等待用户确认；不要自行改受保护规格。

### 0.3 这不是“做成商业健康仪表盘”

SleepDiary 的 UX_SPEC 明确要求：安静、轻、快；不做睡眠分数、连续记录火焰、彩色趋势、奖励动画、商业健康 App 风格仪表盘。暖橙只用于建立温度感和操作层级，不是把界面变成高饱和橙色海报。

---

## 1. RawWave 的设计是怎么来的

RawWave 的界面不是先画一张漂亮图，再倒推代码，而是按约束搭出来的：

1. **先定约束**：手表要小、手机要快、安装包要小；手表端不用 Compose/Material，改用普通 Android View；因此需要一套极小的自建设计系统。
2. **先定语义色，不先定“绿色”**：`background`、`surface`、`onSurface`、`primary`、`primaryContainer`、`outline`、`error`、`success`、`warning` 等语义先定，再填具体色值。这样换主题只换 palette，不改组件。
3. **先定 token**：间距 4/8/12/16/24/32，屏幕边距 20dp，卡片圆角 22dp，按钮圆角 24dp，主按钮高度 52dp，最小触控 48dp。
4. **再做固定组件**：`RwCard`、`RwPrimaryButton`、`RwSecondaryButton`、`RwListItemButton`、`RwStatusPill`、`RwSectionHeader`、`RwBodyText`、`RwTopBar`、`RwDialogs`。页面只组合这些组件，不每页重新发明按钮。
5. **最后定层级**：一屏一个主操作；状态第一；活动列表第二；诊断/设置收进“更多”；对话框用一叠真按钮，不用平台默认的“看起来像文字”的列表行。
6. **验证**：双端 release、lint 0 error；手机/手表尺寸预算；截图复核；真机未跑就明确写 `NOT_RUN`，不假装验证过。

### 1.1 可以移植的

| RawWave 的做法 | SleepDiary 的对应 |
| --- | --- |
| 语义色 + palette | `SleepDiaryPalette` + `LocalSleepDiaryPalette` |
| 暖色浅底、白卡、1dp 描边 | 暖橙背景、白卡、`outlineVariant` 描边 |
| 大号重字重标题 | `headlineMedium` / `headlineSmall` 用 ExtraBold/Bold + 深陶土实色 |
| 低对比主按钮渐变 | `OrangePrimaryButton` 用同色系纵向渐变 |
| 卡片 22dp、按钮 24dp、屏幕 20dp | 同一套圆角和间距 |
| 一屏一个主操作 | Today 只保留一个 filled primary，其余改 list row / secondary |
| 状态 pill + 文字 | `StatusPill`，颜色永远配文字 |
| 对话框是一叠真按钮 | `OrangeActionSheet` / `OrangeDialog` |
| 先状态、后内容、再设置 | Today 顶部状态卡；Me 分 section；诊断/导出收进二级 |

### 1.2 不要移植的

- RawWave 的绿色色值本身。
- 手表端圆屏布局、`WATCH_SAFE_FRACTION`、圆形状态球。
- RawWave 的普通 View 实现方式（SleepDiary 已经是 Compose）。
- RawWave 的传感器状态、同步字节数、诊断术语。
- RawWave 为了压体积而做的取舍（例如不用 Material 组件）。SleepDiary 已经用 Material 3，不需要为了“像”而删依赖。
- 任何“复制某个第三方 App”的做法。这里借鉴的是用户自己的 RawWave 项目，不是第三方产品。

---

## 2. 色彩：低饱和陶土橙 / 日落橙

### 2.1 为什么不用亮橙

- 亮橙 `#FF6B00` 配白字对比度不足，正常字号不可读。
- 大面积高饱和橙在睡眠产品里会显得刺激、像警告，和“安静、轻、快”冲突。
- 所以主色用 **低饱和陶土橙 / 焦糖棕**，标题用深陶土实色，按钮和正文必须保证对比度。
- 错误状态仍然用红，成功用低饱和鼠尾草绿，警告用琥珀；不要把所有状态都染成橙色。
- 睡眠数据本身不使用绿/红评价色；“已保存/未填写”只是记录状态。

### 2.2 Light palette

| Token | Hex | 用途 |
| --- | --- | --- |
| `background` | `#FFF9F1` | 全屏背景顶部，暖麦色 |
| `backgroundBottom` | `#F4E3D1` | 全屏背景底部，暖沙色 |
| `surface` | `#FFFCF7` | 卡片、对话框，暖象牙 |
| `surfaceVariant` | `#F2E2D1` | 输入框底、分组底、sunken surface |
| `surfaceAccent` | `#F8E4D3` | 今日状态卡、情境教育卡 |
| `onBackground` | `#2B1C14` | 主文字，深可可 |
| `onSurface` | `#2B1C14` | 卡片内主文字 |
| `onSurfaceVariant` | `#6D5748` | 正文、说明、次要标签 |
| `primary` | `#A34F30` | 图标、链接、选中态、正文强调 |
| `onPrimary` | `#FFFFFF` | 主色上的文字 |
| `primaryContainer` | `#F5DDC9` | 状态 pill、次级按钮底、选中背景 |
| `onPrimaryContainer` | `#4A2414` | 状态 pill / 次按钮文字 |
| `primaryGradientStart` | `#B65E39` | 主按钮纵向渐变顶部 |
| `primaryGradientEnd` | `#8E3E24` | 主按钮纵向渐变底部 |
| `secondaryGradientStart` | `#8A5D46` | 旧次级渐变兜底（新组件不再使用） |
| `secondaryGradientEnd` | `#6E4632` | 旧次级渐变兜底 |
| `onSecondaryGradient` | `#FFFFFF` | 旧次级渐变文字兜底 |
| `titleGradientStart` | `#7A3422` | 标题/强调实色（深陶土） |
| `titleGradientEnd` | `#A34F30` | 旧标题渐变兜底 |
| `outline` | `#A98B77` | 强描边、未选中 |
| `outlineVariant` | `#E6D2C0` | 卡片/分割线弱描边 |
| `error` | `#B3261E` | 真实错误/安全提示 |
| `onError` | `#FFFFFF` | 错误色上的文字 |
| `errorContainer` | `#FFDAD6` | 错误 pill 背景 |
| `onErrorContainer` | `#410002` | 错误 pill 文字 |
| `success` | `#5A6B45` | 保存状态图标/文字，暖鼠尾草绿 |
| `successContainer` | `#E9EBD8` | 保存状态 pill 背景 |
| `onSuccessContainer` | `#30391F` | 保存状态 pill 文字 |
| `warning` | `#8A5A00` | 警告图标/文字 |
| `warningContainer` | `#FBE7C3` | 警告 pill 背景 |
| `onWarningContainer` | `#4A2A00` | 警告 pill 文字 |
| `ripple` | `#33A34F30` | 按压态（约 20% 透明） |

### 2.3 Dark palette

| Token | Hex | 用途 |
| --- | --- | --- |
| `background` | `#1C1310` | 全屏背景顶部，暖 espresso |
| `backgroundBottom` | `#120C0A` | 全屏背景底部，深可可 |
| `surface` | `#261A15` | 卡片、对话框 |
| `surfaceVariant` | `#34241C` | 输入框底、分组底 |
| `surfaceAccent` | `#38251C` | 今日状态卡、情境教育卡 |
| `onBackground` | `#F6EAE1` | 主文字 |
| `onSurface` | `#F6EAE1` | 卡片内主文字 |
| `onSurfaceVariant` | `#D8C0AD` | 正文、说明 |
| `primary` | `#F0B28A` | 深色背景上的主色文字/图标 |
| `onPrimary` | `#4A2414` | 浅橙底上的文字 |
| `primaryContainer` | `#5A3020` | 次按钮底、状态 pill、选中背景 |
| `onPrimaryContainer` | `#FFE1CC` | 次按钮 / 状态 pill 文字 |
| `primaryGradientStart` | `#B65E39` | 主按钮纵向渐变顶部 |
| `primaryGradientEnd` | `#8E3E24` | 主按钮纵向渐变底部 |
| `secondaryGradientStart` | `#5A3A2A` | 旧次级渐变兜底 |
| `secondaryGradientEnd` | `#3A251B` | 旧次级渐变兜底 |
| `onSecondaryGradient` | `#FFF1E5` | 旧次级渐变文字兜底 |
| `titleGradientStart` | `#F4C6A4` | 标题/强调实色（浅陶土） |
| `titleGradientEnd` | `#E6A37B` | 旧标题渐变兜底 |
| `outline` | `#B08A72` | 强描边、未选中 |
| `outlineVariant` | `#4B3428` | 卡片/分割线弱描边 |
| `error` | `#FFB4AB` | 真实错误/安全提示 |
| `onError` | `#690005` | 错误色上的文字 |
| `errorContainer` | `#5C1A16` | 错误 pill 背景 |
| `onErrorContainer` | `#FFDAD6` | 错误 pill 文字 |
| `success` | `#C3D5A4` | 保存状态图标/文字 |
| `successContainer` | `#2F3B23` | 保存状态 pill 背景 |
| `onSuccessContainer` | `#E6EFD6` | 保存状态 pill 文字 |
| `warning` | `#F2C47E` | 警告图标/文字 |
| `warningContainer` | `#4A2E00` | 警告 pill 背景 |
| `onWarningContainer` | `#FFDDA6` | 警告 pill 文字 |
| `ripple` | `#40FFFFFF` | 按压态（约 25% 透明） |

### 2.4 对比度底线

正常字号必须 ≥ 4.5:1；大字号（≥ 20sp bold）必须 ≥ 3:1。当前由 `PaletteContrastTest` 对浅色/深色逐项计算，至少覆盖：

- `onBackground / background`
- `onSurface / surface`
- `onSurface / surfaceAccent`
- `onSurfaceVariant / background`、`/ surface`、`/ surfaceVariant`
- `primary / background`
- 白字 / `primaryGradientStart`、`primaryGradientEnd`
- `onPrimaryContainer / primaryContainer`
- `onSuccessContainer / successContainer`
- `onWarningContainer / warningContainer`
- `onErrorContainer / errorContainer`
- `titleGradientStart / background`

标题现在使用实色 `titleGradientStart`，不再对正文或小标题使用渐变文字，因此不会出现渐变末端对比度不足的问题。

### 2.5 Material 3 映射

SleepDiary 已经有 `MaterialTheme`，不要绕过它。把 palette 映射到 `ColorScheme`，这样现有 Material 组件也能跟着变：

```kotlin
private fun SleepDiaryPalette.toColorScheme(dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondaryGradientStart,
        onSecondary = onSecondaryGradient,
        secondaryContainer = secondaryGradientEnd,
        onSecondaryContainer = onSecondaryGradient,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondaryGradientStart,
        onSecondary = onSecondaryGradient,
        secondaryContainer = secondaryGradientEnd,
        onSecondaryContainer = onSecondaryGradient,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
    )
}
```

---

## 3. 渐变：只留一层晨光，不再让每个组件都发光

1.0 的问题是每张卡、每个标题、每个次按钮都用渐变，视觉上重复、发闷，也削弱主次。1.1 改为“背景一层很轻的暖色晨光 + 组件暖色实底”。

### 3.1 全屏背景

- 纵向渐变：`background → backgroundBottom`。
- Light：`#FFF9F1 → #F4E3D1`。
- Dark：`#1C1310 → #120C0A`。
- 只保留一层极低透明度的暖色光晕和几颗小星点；不流动、不闪动。
- 所有页面、全屏选项页共用同一背景；不再为每个卡片单独做渐变。

### 3.2 卡片

- 普通卡片：`surface` 实底，1dp `outlineVariant` 描边，22dp 圆角，无阴影。
- 关键卡片（今日状态、情境教育）：`surfaceAccent` 实底，1dp 低透明陶土描边。
- 不再使用 `surface → surfaceVariant` 的斜向渐变。
- 内边距 16dp；图钉式密集字段可用 12dp 横向内边距。

### 3.3 主按钮

- 形状：`RoundedCornerShape(24.dp)`。
- 低对比纵向渐变：Light `#B65E39 → #8E3E24`；Dark 同色。
- 文字：白色，`labelLarge`（15sp Bold），居中，允许换行。
- 高度：最小 52dp；水平 padding 24dp，垂直 12dp。
- 1dp 白色 10% 透明描边作为顶部高光；没有阴影。
- 按压态：`ripple`，不是缩放动画。
- 禁用：整颗按钮 alpha 0.42。

### 3.4 次级按钮

- 不再使用深棕渐变。
- 背景 `primaryContainer`，1dp 低透明陶土描边，文字 `onPrimaryContainer`。
- 高度：最小 48dp；圆角 24dp。
- 用途：取消、返回、次要操作、全屏选项页的“其他”。

### 3.5 标题

- 不再使用横向渐变文字。
- 使用 `titleGradientStart` 实色：Light `#7A3422`，Dark `#F4C6A4`。
- 只用于页面标题、区块标题和卡片标题；正文、按钮、状态 pill 不使用标题色。
- 这是为了减少“每个标题都是一条橙色渐变”的重复感，并保证小字号可读性。

### 3.6 可爱元素

- 月亮：今日页、历史页、了解页、睡眠日记页、全屏选项页标题附近使用 `SleepyMoon`；Canvas 绘制，装饰性 `clearAndSetSemantics`。
- 星星：`OrangeSectionHeader` 使用 `CuteStarDot`；背景可有少量 1–2dp 星点。
- 元素必须克制：不遮挡文字、不代替状态、不进入安全/临床警告的视觉焦点。
- 不在安全问询、错误提示、临床摘要里使用装饰性图案。

### 3.7 不要做

- 不要彩虹渐变、mesh gradient、动态流动渐变。
- 不要给正文或长段落加渐变。
- 不要用大面积橙色背景承载长文本。
- 不要用阴影制造层级；用背景、卡片、1dp 描边和间距。
- 不要用“发光”或“霓虹”效果。
- 不要把可爱图案做成表情包或高饱和插画；保持安静、可读、适合夜间使用。

---

## 4. 字体：重标题，可读正文

RawWave 的短界面用全 bold；SleepDiary 有大量解释、安全提示和教育文本，不能整页粗体。原则是：

- 标题、数字、按钮、状态：Black / ExtraBold / Bold。
- 正文、说明、长段落：Medium（500），不要 Light/Thin。
- 行高比默认略宽，中文长句不挤。
- 全部使用 `sp`，跟随系统字体缩放。

| 角色 | 字号 | 字重 | 行高 | 用途 |
| --- | ---: | --- | ---: | --- |
| `displayLarge` | 34sp | Black | 40sp | 首次启动/大数字 |
| `headlineMedium` | 26sp | ExtraBold | 32sp | 页面主标题 |
| `headlineSmall` | 22sp | Bold | 28sp | 二级页标题 |
| `titleLarge` | 20sp | Bold | 26sp | 卡片组标题 |
| `titleMedium` | 16sp | Bold | 22sp | 卡片标题、列表主文字 |
| `bodyLarge` | 16sp | Medium | 24sp | 主要正文 |
| `bodyMedium` | 14sp | Medium | 21sp | 说明、辅助文字 |
| `bodySmall` | 12sp | Medium | 18sp | 脚注、版本、隐私说明 |
| `labelLarge` | 15sp | Bold | 20sp | 按钮 |
| `labelMedium` | 12sp | Bold | 16sp | 状态 pill、标签 |
| `labelSmall` | 11sp | Bold | 14sp | 极小标签（慎用） |

字体族：`FontFamily.SansSerif`。1.1 把页面标题从 Black 降到 ExtraBold、二级标题/卡片组标题降到 Bold，减少硬朗感；如果设备字重回退，不要为了字体再引入字体文件。

字距：标题 `(-0.02).em`，正文 `0.em`，按钮 `0.01.em`。不要给中文正文加负字距。

数字：统计值可用 `FontFeatureSettings("tnum")` 保持等宽，避免数字跳动；不要改变计算逻辑。

---

## 5. 间距、圆角、触控

### 5.1 间距

| Token | 值 | 用途 |
| --- | ---: | --- |
| `xs` | 4dp | 图标与文字、pill 内边距 |
| `s` | 8dp | 紧密元素、按钮之间 |
| `m` | 12dp | 卡片内小组间距 |
| `l` | 16dp | 卡片内边距、列表行内边距 |
| `xl` | 24dp | 区块之间 |
| `xxl` | 32dp | 页面顶部/底部大留白 |
| `screen` | 20dp | 左右屏幕边距 |

### 5.2 圆角

| 元素 | 圆角 |
| --- | ---: |
| 输入框 | 14dp |
| 卡片 | 22dp |
| 主/次按钮 | 24dp |
| 状态 pill | 20dp |
| 对话框/底部 sheet | 28dp |
| 小标签 | 10dp |

### 5.3 触控

- 所有可点击元素 ≥ 48dp。
- 主按钮 ≥ 52dp。
- 列表行 ≥ 54dp。
- 底部导航项 ≥ 64dp 高。
- 不靠颜色表示选中；选中项同时有背景、文字色、图标色变化。
- 字体放大 1.5x 时不允许裁字、重叠、按钮文字被截断；按钮高度随内容增长。

---

## 6. 基础组件

### 6.1 Theme / Palette

```kotlin
// 实际 token 与色值以 OrangePalette.kt 为准。
data class SleepDiaryPalette(
    val background: Color,
    val backgroundBottom: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceAccent: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    // 其余 primary / container / status / ripple token 保持既有命名。
)
```

`LightOrangePalette` 与 `DarkOrangePalette` 的完整色值见 `OrangePalette.kt`；`PaletteContrastTest` 负责验证关键组合。

> 兼容说明：`secondaryGradientStart/End`、`onSecondaryGradient`、`titleGradientEnd` 仍保留在数据类中，避免破坏旧调用；新组件不再使用它们做次级按钮或标题渐变。

`SleepDiaryTheme` 里：

```kotlin
@Composable
fun SleepDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkOrangePalette else LightOrangePalette
    CompositionLocalProvider(LocalSleepDiaryPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(darkTheme),
            typography = SleepDiaryTypography,
            shapes = SleepDiaryShapes,
            content = content,
        )
    }
}
```

### 6.2 主按钮

```kotlin
@Composable
fun OrangePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalSleepDiaryPalette.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .orangePillGradient(palette, primary = true)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}
```

### 6.3 次按钮

- `minHeight = 48.dp`
- 背景 `palette.primaryContainer`
- 1dp 低透明陶土描边
- 文字色 `palette.onPrimaryContainer`
- 用于取消、返回、次要操作、“其他”。

### 6.4 卡片

```kotlin
@Composable
fun OrangeCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    tone: OrangeCardTone = OrangeCardTone.Neutral,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSleepDiaryPalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (tone == OrangeCardTone.Accent) palette.surfaceAccent else palette.surface)
            .border(1.dp, palette.outlineVariant, shape)
            .padding(contentPadding),
        content = content,
    )
}
```

### 6.5 状态 pill

```kotlin
enum class StatusTone { Neutral, Success, Warning, Error }

@Composable
fun StatusPill(
    text: String,
    tone: StatusTone = StatusTone.Neutral,
    modifier: Modifier = Modifier,
) {
    val p = LocalSleepDiaryPalette.current
    val (bg, fg) = when (tone) {
        StatusTone.Neutral -> p.primaryContainer to p.onPrimaryContainer
        StatusTone.Success -> p.successContainer to p.onSuccessContainer
        StatusTone.Warning -> p.warningContainer to p.onWarningContainer
        StatusTone.Error -> p.errorContainer to p.onErrorContainer
    }
    Text(
        text = text,
        color = fg,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}
```

状态必须同时有文字；不要只用绿点/红点。

### 6.6 列表行

用于“我的”和二级页，替代一排大按钮：

- 高度 ≥ 54dp。
- 左侧：主文字 `titleMedium`，可选说明 `bodySmall`。
- 右侧：`›` 或图标。
- 背景：`surface` 实底；输入框和 sunken surface 用 `surfaceVariant`。
- 圆角 24dp，1dp `outlineVariant`。
- 点击整行，不只点文字。

### 6.7 顶部栏

- 左侧：`‹ 返回` 次级按钮（44dp 高，最小宽度 78dp）。
- 中间：暖色实色大标题，24sp Bold/ExtraBold，单行省略。
- 右侧：可选操作，最多一个。
- 不使用系统 ActionBar，避免和暖橙主题脱节。

### 6.8 底部导航

保留 SleepDiary 现有 4 个目的地（今日 / 历史 / 了解 / 我的），只重绘：

- 背景 `surface`，顶部 1dp `outlineVariant`。
- 高 64dp + 系统 inset。
- 选中：`primaryContainer` 圆角指示器，图标/文字 `primary` 或 `onPrimaryContainer`。
- 未选中：`onSurfaceVariant`。
- 图标保留现有 Material 图标，不新增大图标包。
- 不要为了“像 RawWave”把 4 个 tab 改成 3 个；导航结构不变。

### 6.9 对话框 / 底部菜单

- 消费者菜单用 `OrangeActionSheet`：底部弹出、28dp 顶部圆角、拖拽条、暖色实色标题、一叠真按钮。
- 确认对话框用 `OrangeDialog`：标题、正文、主按钮、次按钮；危险操作才用 `error` 色，且不要整块红底。
- 安全/临床确认保留原文案；只换外观，不改措辞。
- 不要用未主题化的平台 `AlertDialog` 列表行作为主要菜单。

---

## 7. 页面应用

### 7.1 Today / 今日

目标：用户第一眼知道“昨晚记录是什么状态、下一步做什么”。

建议结构：

1. 暖色实色大标题“今日”。
2. 状态卡：
   - 左：`昨晚记录`
   - 右：`StatusPill("已保存")` 或 `StatusPill("未填写")`
   - “已保存”用 Success；“未填写”用 Neutral，不用警告黄。
   - 下方一句中性说明。
3. 一个主按钮：
   - 未记录：`记录昨晚睡眠`
   - 已记录：`查看记录`
4. 其余操作改为次级按钮或列表行：
   - `分享记录`
   - `查看最近平均数据`
5. 教育建议卡（如果有）：
   - 标题 `也许可以想一想`
   - 问题文字
   - `为什么会看到这个？` / `了解一下` 用 TextButton 或次级按钮。
6. 不要在同一屏放 3 个以上 filled primary。

### 7.2 History / 历史

1. 暖色实色大标题“历史”。
2. 一句中性说明。
3. 7/14 天 FilterChip：
   - 选中 `primaryContainer` / `onPrimaryContainer`
   - 未选中 `surfaceVariant` / `onSurfaceVariant`
   - 最小 48dp。
4. 平均数据卡：`OrangeCard` + `MetricRow` + `HorizontalDivider`。
5. 周总结卡：标题 `titleMedium`，正文 `bodyMedium`，分隔线 `outlineVariant`。
6. “日记历史”“分享最近 N 天”用列表行/次按钮，不再用大 filled 按钮。

### 7.3 Learn / 了解

1. 暖色实色大标题“了解”（保留现有文案，不改成“学习”除非用户确认）。
2. 说明文字。
3. 4 个入口改成 `OrangeCard` 或列表行：
   - 知识地图
   - 继续上次学习
   - 稍后复习
   - 学习记录与笔记
4. 每行/卡有标题、简短说明、右侧 `›`。
5. 底部保留“教育内容不解锁或启动 CBT-I 治疗”的说明，字号 `bodySmall`，颜色 `onSurfaceVariant`。

### 7.4 Me / 我的

1. 暖色实色大标题“我的”。
2. 按 section 分组：
   - 了解内容偏好
   - 个人记录
   - 导出与恢复
   - 隐私与说明
3. Section 标题 `titleMedium` + `onSurfaceVariant`。
4. 每个条目用列表行，带说明时用两行；不要一排 filled 按钮。
5. Switch 用 `primary` 作为选中色。
6. 退出放在最后，单独分隔；确认对话框用 `OrangeDialog`。
7. 版本信息、隐私、方法、术语表保持现有入口，不新增/删除功能。

### 7.5 Diary form / 记录表单

- 保留现有字段顺序、校验、保存、退出行为。
- 表单分组用 `OrangeCard`，但不要把所有字段塞进一张巨卡；按“入睡相关 / 夜间 / 起床 / 质量 / 备注”分组。
- 输入框：`OutlinedTextField`，14dp 圆角，聚焦边框 `primary`，未聚焦 `outlineVariant`，错误 `error`。
- 时间/数字选择器：保留现有 `AndroidView` 互操作；只改外层颜色和圆角。
- 必填缺失：字段下方 `error` 文字 + 图标；不要只变红。
- 保存按钮固定在底部或表单末尾，是唯一 filled primary；取消/返回用次按钮。
- 字体放大 1.5x 时，输入框、选择器、按钮都不能裁字。

### 7.6 安全 / 临床对话框

- 保留原文案和分流逻辑。
- 标题可用暖色实色大标题；正文 `bodyMedium`。
- 确认按钮用主按钮；取消用次按钮。
- 只有真实安全风险才用 `error` 色；普通睡眠数据不涂红。
- 不做“警告大片红底”“闪烁”“震动惩罚”等视觉。

---

## 8. 无障碍

- 所有文字对比度满足：正常字号 ≥ 4.5:1，大字号 ≥ 3:1。
- 不依赖颜色传递唯一信息；状态 pill 必须有文字。
- 触控目标 ≥ 48dp；列表行 ≥ 54dp。
- 支持系统字体放大；至少测试 1.5x。
- TalkBack：按钮要读出完整动作，例如“记录昨晚睡眠，按钮”，不要只读“记录”。
- `testTag` 保留；不要为了换皮删测试选择器。
- 标题使用实色；不使用渐变文字。装饰性月亮/星星必须 `clearAndSetSemantics`，不朗读、不抢焦点。
- 动效 150–200ms；尊重系统动画缩放；不做庆祝动画、彩带、闪烁。
- 深色模式必须完整；不要只做浅色。

---

## 9. 验收清单

实现完成后逐项打勾：

- [ ] `SleepDiaryTheme` 使用暖麦色/陶土 palette，浅色/深色都生效。
- [ ] 旧的低饱和蓝灰硬编码从 UI 层移除（主题文件除外）。
- [ ] 页面背景只有一层暖色纵向渐变；卡片和标题使用暖色实底。
- [ ] 主按钮是同色系低对比纵向渐变，白字对比度 ≥ 4.5:1。
- [ ] 次级按钮使用 `primaryContainer` 实底，不与主按钮抢层级。
- [ ] 卡片 22dp 圆角、1dp `outlineVariant` 描边、无阴影；关键卡可用 `surfaceAccent`。
- [ ] 月亮/星星装饰不进入安全问询、错误提示和临床摘要的视觉焦点。
- [ ] 页面左右边距 20dp；卡片内边距 16dp；区块间距 24dp。
- [ ] Today 只有一个 filled primary；History/Learn/Me 不再一排大按钮。
- [ ] 状态 pill 有文字，且颜色不是唯一信息。
- [ ] 对话框/菜单使用暖橙主题，不是未主题化平台样式。
- [ ] 底部导航仍是 4 个目的地，选中态用 `primaryContainer`。
- [ ] 48dp 触控目标；1.5x 字体不裁字。
- [ ] 深色模式检查通过。
- [ ] `testDebugUnitTest` 通过；`assembleDebug` 通过。
- [ ] 没有新增依赖；没有 `INTERNET` 权限；没有改 Room/schema/备份。
- [ ] 没有修改受保护规格文件。
- [ ] 输出 Today / History / Learn / Me / Diary 的前后截图。
- [ ] 输出改动文件清单和未完成项。

---

## 10. 建议实现顺序

1. **Theme 层**：palette、`toColorScheme`、Typography、Shapes、`LocalSleepDiaryPalette`。
2. **基础组件**：`OrangePrimaryButton`、`OrangeSecondaryButton`、`OrangeCard`、`StatusPill`、`OrangeListRow`、`OrangeActionSheet`。
3. **Today**：状态卡 + 一个主按钮 + 次级操作。
4. **History**：FilterChip、平均数据卡、周总结卡。
5. **Learn**：入口卡片/列表行。
6. **Me**：分组列表行、Switch、退出。
7. **Diary form**：输入框、分组、错误态、底部主按钮。
8. **对话框/安全页**：只换外观，不改文案和逻辑。
9. **测试与截图**：单元测试、Compose 测试、debug 构建、前后截图。

不要一次性重写所有 screen。先让 Theme + 5 个组件稳定，再逐屏替换；每改一屏跑一次测试，避免把行为改坏。

---

## 11. 一句话给实现者

> 把 SleepDiary 做成“暖麦底、暖象牙卡、1dp 柔边、22dp 圆角、深陶土实色标题、低对比主按钮、浅陶土次按钮、一屏一个主操作”的安静暖色界面；只保留一层背景晨光和克制的月亮/星星装饰；只改视觉层，不改数据、临床、导航和行为。
