package app.sleepdiary.offline.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A low-contrast tonal gradient for the one primary action on a screen. */
fun Modifier.orangePillGradient(
    palette: SleepDiaryPalette,
    primary: Boolean = true,
    radius: Dp = 24.dp,
): Modifier = drawBehind {
    val start = if (primary) palette.primaryGradientStart else palette.secondaryGradientStart
    val end = if (primary) palette.primaryGradientEnd else palette.secondaryGradientEnd
    val corner = CornerRadius(radius.toPx())
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(start, end)),
        cornerRadius = corner,
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.10f),
        cornerRadius = corner,
        style = Stroke(width = 1.dp.toPx()),
    )
}

/**
 * One calm dawn wash for the whole app. Cards, titles and secondary buttons stay flat,
 * so the interface feels warm without repeating the same gradient on every surface.
 */
@Composable
fun OrangeBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalSleepDiaryPalette.current
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.background, palette.backgroundBottom)))
            .drawBehind {
                val topGlow = Offset(size.width * 0.96f, size.height * 0.01f)
                val topRadius = size.width * 0.62f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.primary.copy(alpha = 0.075f), Color.Transparent),
                        center = topGlow,
                        radius = topRadius,
                    ),
                    radius = topRadius,
                    center = topGlow,
                )
                val sideGlow = Offset(size.width * 0.02f, size.height * 0.42f)
                val sideRadius = size.width * 0.46f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.warning.copy(alpha = 0.05f), Color.Transparent),
                        center = sideGlow,
                        radius = sideRadius,
                    ),
                    radius = sideRadius,
                    center = sideGlow,
                )
                val star = 2.dp.toPx()
                drawCircle(palette.primary.copy(alpha = 0.10f), star, Offset(size.width * 0.12f, size.height * 0.10f))
                drawCircle(palette.primary.copy(alpha = 0.08f), star * 0.7f, Offset(size.width * 0.83f, size.height * 0.22f))
                drawCircle(palette.warning.copy(alpha = 0.10f), star * 0.8f, Offset(size.width * 0.70f, size.height * 0.06f))
            },
    ) {
        CompositionLocalProvider(LocalContentColor provides palette.onBackground) {
            content()
        }
    }
}

/** Decorative only; TalkBack skips it. */
@Composable
fun SleepyMoon(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    color: Color = LocalSleepDiaryPalette.current.primary,
    starColor: Color = LocalSleepDiaryPalette.current.warning,
) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val radius = this.size.minDimension * 0.30f
        val center = Offset(this.size.width * 0.46f, this.size.height * 0.52f)
        val moon = Path().apply {
            addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
        }
        val bite = Path().apply {
            addOval(Rect(center.x - radius * 0.36f, center.y - radius * 1.05f, center.x + radius * 1.60f, center.y + radius * 0.95f))
        }
        drawPath(Path.combine(PathOperation.Difference, moon, bite), color)
        drawCircle(starColor, radius = this.size.minDimension * 0.035f, center = Offset(this.size.width * 0.79f, this.size.height * 0.24f))
        drawCircle(starColor.copy(alpha = 0.65f), radius = this.size.minDimension * 0.024f, center = Offset(this.size.width * 0.88f, this.size.height * 0.56f))
        drawCircle(color.copy(alpha = 0.45f), radius = this.size.minDimension * 0.020f, center = Offset(this.size.width * 0.20f, this.size.height * 0.23f))
    }
}

/** A tiny rounded star used by section headers. Decorative only. */
@Composable
fun CuteStarDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(9.dp).clearAndSetSemantics { }) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            lineTo(w * 0.62f, h * 0.38f)
            lineTo(w, h / 2f)
            lineTo(w * 0.62f, h * 0.62f)
            lineTo(w / 2f, h)
            lineTo(w * 0.38f, h * 0.62f)
            lineTo(0f, h / 2f)
            lineTo(w * 0.38f, h * 0.38f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun OrangePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .orangePillGradient(palette, primary = true)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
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

@Composable
fun OrangeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .background(palette.primaryContainer)
            .border(1.dp, palette.primary.copy(alpha = 0.16f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.onPrimaryContainer,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

enum class OrangeCardTone { Neutral, Accent }

@Composable
fun OrangeCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    tone: OrangeCardTone = OrangeCardTone.Neutral,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSleepDiaryPalette.current
    val shape = RoundedCornerShape(22.dp)
    val background = if (tone == OrangeCardTone.Accent) palette.surfaceAccent else palette.surface
    val border = if (tone == OrangeCardTone.Accent) palette.primary.copy(alpha = 0.18f) else palette.outlineVariant
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .padding(contentPadding),
        content = content,
    )
}

enum class StatusTone { Neutral, Success, Warning, Error }

@Composable
fun StatusPill(
    text: String,
    tone: StatusTone = StatusTone.Neutral,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSleepDiaryPalette.current
    val (background, foreground) = when (tone) {
        StatusTone.Neutral -> palette.primaryContainer to palette.onPrimaryContainer
        StatusTone.Success -> palette.successContainer to palette.onSuccessContainer
        StatusTone.Warning -> palette.warningContainer to palette.onWarningContainer
        StatusTone.Error -> palette.errorContainer to palette.onErrorContainer
    }
    Text(
        text = text,
        color = foreground,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun OrangeListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.outlineVariant, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant) }
        }
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = palette.primary,
            modifier = Modifier
                .padding(start = 12.dp)
                .clearAndSetSemantics { },
        )
    }
}

/** Groups related settings rows into one calm surface instead of a stack of identical pills. */
@Composable
fun OrangeListGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSleepDiaryPalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.outlineVariant, shape),
        content = content,
    )
}

@Composable
fun OrangeListGroupRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    accent: Color = LocalSleepDiaryPalette.current.primary,
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .alpha(if (enabled) 1f else 0.42f)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = palette.ripple),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant) }
            }
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clearAndSetSemantics { },
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                color = palette.outlineVariant,
            )
        }
    }
}

@Composable
fun OrangeSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color? = null,
) {
    val palette = LocalSleepDiaryPalette.current
    Row(
        modifier = modifier.padding(top = 8.dp, start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        accent?.let { CuteStarDot(it) }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onSurfaceVariant,
        )
    }
}

/** Compact secondary action. 48dp touch target, 40dp visual pill. */
@Composable
fun OrangeSmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .widthIn(min = 56.dp)
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(palette.primaryContainer)
                .border(1.dp, palette.primary.copy(alpha = 0.16f), shape)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = palette.onPrimaryContainer,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Explanatory affordance: a small 28dp circle with a 52dp invisible touch target.
 * The visual stays quiet; the hit area meets accessibility requirements.
 */
@Composable
fun OrangeHelpButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    symbol: String = "?",
) {
    val palette = LocalSleepDiaryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.ripple, bounded = true),
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(palette.surfaceVariant)
                .border(1.dp, palette.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                color = palette.primary,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

@Composable
fun OrangeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backLabel: String = "← 返回",
    action: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) OrangeSmallButton(backLabel, onBack) else Spacer(Modifier.height(56.dp))
            action?.invoke()
        }
        OrangeGradientTitle(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
        )
    }
}

/**
 * Consumer menu surface: bottom sheet with a gradient title and a stack of real buttons.
 * Kept separate from OrangeDialog so confirmations can stay compact while menus breathe.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrangeActionSheet(
    title: String,
    primaryText: String,
    onPrimary: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    secondaryText: String = "取消",
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val palette = LocalSleepDiaryPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = palette.surface,
        contentColor = palette.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.outline) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OrangeGradientTitle(title, style = MaterialTheme.typography.titleLarge)
            body?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
            }
            content?.invoke(this)
            OrangePrimaryButton(primaryText, onPrimary)
            OrangeSecondaryButton(secondaryText, onDismiss)
        }
    }
}

/** Solid warm title. The historical name is kept to avoid touching every call site. */
@Composable
fun OrangeGradientTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    maxLines: Int = Int.MAX_VALUE,
) {
    val palette = LocalSleepDiaryPalette.current
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = palette.titleGradientStart,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
