package com.decoutkhanqindev.hoadang.core.designsystem.modifier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.layout
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall22375F
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall34508A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall5E5378
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall7A5A55
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha30
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun Modifier.onClick(
    shape: Shape? = null,
    timeSource: TimeSource = TimeSource.Monotonic,
    action: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    var lastClick by remember { mutableStateOf<TimeMark?>(null) }
    return this
        .then(if (shape != null) Modifier.clip(shape) else Modifier)
        .clickable(interactionSource = interactionSource, indication = AppPressIndication) {
            if (lastClick?.let { it.elapsedNow() <= 300.milliseconds } != true) {
                lastClick = timeSource.markNow()
                action()
            }
        }
}

fun Modifier.onLongClick(
    onRelease: () -> Unit = {},
    onClick: (() -> Unit)? = null,
    action: () -> Unit,
): Modifier = this.then(LongClickElement(onRelease, onClick, action))

fun Modifier.shimmerLoading(
    backgroundColor: Color? = null,
    shimmerColor: Color = WhiteAlpha30,
    shape: Shape? = null,
    isEnable: Boolean = true,
    durationMillis: Int = 1200,
): Modifier {
    if (!isEnable) return this
    return this
        .then(if (shape != null) Modifier.clip(shape) else Modifier)
        .then(ShimmerElement(backgroundColor, shimmerColor, durationMillis, isBehindContent = false))
}

fun Modifier.shimmerHighlight(
    backgroundColor: Color,
    shimmerColor: Color,
    shape: Shape? = null,
    durationMillis: Int = 1400,
): Modifier = this
    .then(if (shape != null) Modifier.clip(shape) else Modifier)
    .then(ShimmerElement(backgroundColor, shimmerColor, durationMillis, isBehindContent = true))

fun Modifier.dimmed(isDimmed: Boolean, alpha: Float = 0.4f): Modifier =
    if (isDimmed) {
        graphicsLayer {
            this.alpha = alpha
        }
    } else {
        this
    }

@Composable
fun Modifier.topDivider(isVisible: Boolean = true): Modifier {
    if (!isVisible) return this
    val color = LocalAppColors.current.divider
    return drawBehind {
        val y = 0.5.dp.toPx()
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
    }
}

fun Modifier.drawIcon(painter: Painter, tint: () -> Color): Modifier = drawBehind {
    with(painter) { draw(size = size, colorFilter = ColorFilter.tint(tint())) }
}

fun Modifier.scaleToFit(
    isWidthFixed: Boolean = false,
    isWidthFilled: Boolean = false,
    isStartAligned: Boolean = false,
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(
        when {
            !constraints.hasBoundedWidth -> Constraints()
            isWidthFixed -> Constraints.fixedWidth(constraints.maxWidth)
            isWidthFilled -> Constraints(minWidth = constraints.maxWidth)
            else -> Constraints()
        },
    )
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
    val height = if (constraints.hasBoundedHeight) constraints.maxHeight else placeable.height
    val scale = minOf(
        1f,
        width.toFloat() / placeable.width.coerceAtLeast(1),
        height.toFloat() / placeable.height.coerceAtLeast(1),
    )
    layout(width, height) {
        val x = if (isStartAligned) 0 else (width - placeable.width) / 2
        placeable.placeWithLayer(x, (height - placeable.height) / 2) {
            scaleX = scale
            scaleY = scale
            if (isStartAligned) transformOrigin = TransformOrigin(0f, 0.5f)
        }
    }
}

fun Modifier.lineToFit(lineHeight: TextUnit, maxHeight: Dp): Modifier = layout { measurable, constraints ->
    val height = minOf(lineHeight.roundToPx(), maxHeight.roundToPx())
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = height))
    layout(placeable.width, minOf(placeable.height, height)) { placeable.place(0, 0) }
}.scaleToFit()

fun Modifier.touchOutset(horizontal: Dp = 0.dp, vertical: Dp = 0.dp): Modifier = layout { measurable, constraints ->
    val outsetX = horizontal.roundToPx()
    val outsetY = vertical.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = outsetX * 2, vertical = outsetY * 2))
    layout((placeable.width - outsetX * 2).coerceAtLeast(0), (placeable.height - outsetY * 2).coerceAtLeast(0)) {
        placeable.place(-outsetX, -outsetY)
    }
}

fun Modifier.lineBox(lineHeight: TextUnit): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val height = constraints.constrainHeight(lineHeight.roundToPx())
    layout(placeable.width, height) {
        placeable.place(0, (height - placeable.height) / 2)
    }
}

@Composable
fun Modifier.bottomDivider(isVisible: Boolean = true): Modifier {
    if (!isVisible) return this
    val color = LocalAppColors.current.divider
    return drawBehind {
        val y = size.height - 0.5.dp.toPx()
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
    }
}

data object AppPressIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = PressScaleNode(interactionSource)
}

private class PressScaleNode(
    private val interactionSource: InteractionSource,
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private val scale = Animatable(1f)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collectLatest { interaction ->
                val level = currentValueOf(LocalMotionLevel)
                when (interaction) {
                    is PressInteraction.Press -> scale.animateTo(
                        targetValue = 0.95f,
                        animationSpec = motionSpec(level, tween(AppMotion.DurationMillis.Tap), tween(AppMotion.DurationMillis.Tap)),
                    )
                    is PressInteraction.Release, is PressInteraction.Cancel -> scale.animateTo(
                        targetValue = 1f,
                        animationSpec = motionSpec(level, AppMotion.Spring.press(), AppMotion.Spring.press()),
                    )
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val value = scale.value
        if (value == 1f) {
            drawContent()
        } else {
            scale(value) { this@draw.drawContent() }
        }
    }
}

private data class LongClickElement(
    val onRelease: () -> Unit,
    val onClick: (() -> Unit)?,
    val action: () -> Unit,
) : ModifierNodeElement<LongClickNode>() {
    override fun create() = LongClickNode(onRelease, onClick, action)

    override fun update(node: LongClickNode) {
        node.onRelease = onRelease
        node.onClick = onClick
        node.action = action
    }
}

private class LongClickNode(
    var onRelease: () -> Unit,
    var onClick: (() -> Unit)?,
    var action: () -> Unit,
) : DelegatingNode(), CompositionLocalConsumerModifierNode {
    init {
        delegate(
            SuspendingPointerInputModifierNode {
                var isHolding = false
                detectTapGestures(
                    onPress = {
                        tryAwaitRelease()
                        if (isHolding) {
                            isHolding = false
                            onRelease()
                        }
                    },
                    onLongPress = {
                        isHolding = true
                        currentValueOf(LocalHapticFeedback).performHapticFeedback(HapticFeedbackType.LongPress)
                        action()
                    },
                    onTap = { onClick?.invoke() },
                )
            }
        )
    }
}

private data class ShimmerElement(
    val backgroundColor: Color?,
    val shimmerColor: Color,
    val durationMillis: Int,
    val isBehindContent: Boolean,
) : ModifierNodeElement<ShimmerNode>() {
    override fun create() = ShimmerNode(backgroundColor, shimmerColor, durationMillis, isBehindContent)

    override fun update(node: ShimmerNode) {
        node.update(backgroundColor, shimmerColor, durationMillis, isBehindContent)
    }
}

private class ShimmerNode(
    private var backgroundColor: Color?,
    private var shimmerColor: Color,
    private var durationMillis: Int,
    private var isBehindContent: Boolean,
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private val progress = Animatable(0f)
    private var isAnimated = false
    private var job: Job? = null

    override fun onAttach() {
        start()
    }

    fun update(backgroundColor: Color?, shimmerColor: Color, durationMillis: Int, isBehindContent: Boolean) {
        this.backgroundColor = backgroundColor
        this.shimmerColor = shimmerColor
        this.isBehindContent = isBehindContent
        if (this.durationMillis != durationMillis) {
            this.durationMillis = durationMillis
            start()
        }
        invalidateDraw()
    }

    private fun start() {
        job?.cancel()
        isAnimated = currentValueOf(LocalMotionLevel) == MotionLevel.FULL
        if (!isAnimated) return
        job = coroutineScope.launch {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Restart),
            )
        }
    }

    override fun ContentDrawScope.draw() {
        backgroundColor?.let { drawRect(it) }
        if (isBehindContent) {
            drawBand()
            drawContent()
        } else {
            drawContent()
            drawBand()
        }
    }

    private fun DrawScope.drawBand() {
        if (!isAnimated) return
        val bandHalf = 100f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val bx = progress.value * (size.width + bandHalf * 4) - bandHalf * 2
        val startRelX = bx - bandHalf - cx
        val endRelX = bx + bandHalf - cx
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, shimmerColor, Color.Transparent),
                start = Offset(startRelX * COS_ANGLE + cx, startRelX * SIN_ANGLE + cy),
                end = Offset(endRelX * COS_ANGLE + cx, endRelX * SIN_ANGLE + cy),
            ),
        )
    }

    companion object {
        private val COS_ANGLE = cos(20.0 * PI / 180.0).toFloat()
        private val SIN_ANGLE = sin(20.0 * PI / 180.0).toFloat()
    }
}

fun Modifier.appWallpaper(): Modifier = drawWithCache {
    val wall = Brush.linearGradient(
        0f to Wall22375F,
        0.34f to Wall34508A,
        0.66f to Wall5E5378,
        1f to Wall7A5A55,
        start = Offset(size.width * 0.19f, -size.height * 0.02f),
        end = Offset(size.width * 0.81f, size.height * 1.02f),
    )
    onDrawBehind { drawRect(wall) }
}

