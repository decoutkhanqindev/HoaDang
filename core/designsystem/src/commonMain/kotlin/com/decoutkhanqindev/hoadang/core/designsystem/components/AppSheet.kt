package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_close
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHazeState
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape3dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape28dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha35
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import org.jetbrains.compose.resources.stringResource

@Composable
fun <T : Any> AppSheet(
    value: T?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isDragEnabled: Boolean = true,
    scrimColor: Color = Scrim0F141EAlpha35,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    val lastValue = remember { AppSheetLastValue<T>() }
    val visibleState = remember { MutableTransitionState(false) }
    val dragOffset = remember { mutableFloatStateOf(0f) }

    val isRequested = value != null
    if (isRequested && !lastValue.isRequested) dragOffset.floatValue = 0f
    lastValue.isRequested = isRequested
    if (value != null) lastValue.value = value
    visibleState.targetState = isRequested
    val shown = lastValue.value
    if (shown == null || (!visibleState.currentState && !visibleState.targetState)) return

    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val layer: @Composable () -> Unit = {
        AppSheetLayer(
            visibleState = visibleState,
            dragOffset = dragOffset,
            onDismissRequest = { currentOnDismiss() },
            modifier = modifier,
            isDragEnabled = isDragEnabled,
            scrimColor = scrimColor,
        ) {
            content(shown)
        }
    }
    val host = LocalAppSheetHost.current
    if (host == null) {
        layer()
    } else {
        AppSheetPortal(
            host = host,
            visibleState = visibleState,
            onDismissRequest = { currentOnDismiss() },
            content = layer,
        )
    }
}

@Composable
fun AppSheet(
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isDragEnabled: Boolean = true,
    scrimColor: Color = Scrim0F141EAlpha35,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppSheet(
        value = if (isVisible) Unit else null,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        isDragEnabled = isDragEnabled,
        scrimColor = scrimColor,
    ) {
        content()
    }
}

@Composable
fun AppSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isActionEnabled: Boolean = true,
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = c.textPrimary,
                style = HeadlineSmall,
            )

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    color = c.textMuted,
                    style = BodySmall,
                )
            }
        }

        if (actionLabel != null && onAction != null) {
            AppTextButton(
                text = actionLabel,
                onClick = onAction,
                isEnabled = isActionEnabled,
            )
        }
    }
}

private class AppSheetLastValue<T : Any> {
    var value: T? = null
    var isRequested: Boolean = false
}

private class AppSheetMetrics {
    var heightPx: Int = 0
    var isPastThreshold: Boolean = false

    fun scrimAlpha(progress: Float, dragOffset: Float): Float {
        val dragFraction = if (heightPx > 0) dragOffset / heightPx else 0f
        return progress * (1f - dragFraction).coerceIn(0f, 1f)
    }
}

@Composable
private fun AppSheetPortal(
    host: AppSheetHostState,
    visibleState: MutableTransitionState<Boolean>,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val entry = remember { AppSheetEntry(visibleState) }
    entry.onDismissRequest = onDismissRequest
    entry.locals = currentCompositionLocalContext
    entry.content = content

    DisposableEffect(host, entry) {
        host.sheets.add(entry)
        onDispose { host.sheets.remove(entry) }
    }
}

@Composable
private fun AppSheetLayer(
    visibleState: MutableTransitionState<Boolean>,
    dragOffset: MutableFloatState,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    isDragEnabled: Boolean,
    scrimColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val motionLevel = LocalMotionLevel.current
    val metrics = remember { AppSheetMetrics() }
    val closeLabel = stringResource(Res.string.action_close)
    val closingVelocity = with(LocalDensity.current) { 1000.dp.toPx() }
    val isBlurEnabled = HazeBlurDefaults.isBlurEnabledByDefault()
    val transition = rememberTransition(visibleState, label = "AppSheet")
    val sheetProgress = transition.animateFloat(
        transitionSpec = {
            when {
                motionLevel == MotionLevel.MINIMAL -> snap()
                motionLevel == MotionLevel.REDUCED -> tween(AppMotion.DurationMillis.Quick)
                targetState -> tween(AppMotion.DurationMillis.Enter, easing = AppMotion.Easing.Enter)
                else -> tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Exit)
            }
        },
        label = "AppSheetProgress",
    ) { isVisible -> if (isVisible) 1f else 0f }
    val scrimProgress = transition.animateFloat(
        transitionSpec = {
            when (motionLevel) {
                MotionLevel.MINIMAL -> snap()
                MotionLevel.REDUCED -> tween(AppMotion.DurationMillis.Quick)
                MotionLevel.FULL -> tween(AppMotion.DurationMillis.Base)
            }
        },
        label = "AppSheetScrim",
    ) { isVisible -> if (isVisible) 1f else 0f }
    val isSliding = motionLevel == MotionLevel.FULL
    val drag = remember(haptic, closingVelocity) {
        AppSheetDrag(dragOffset, metrics, closingVelocity, onThreshold = { haptic(HapticToken.THRESHOLD) })
    }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val nestedScroll = remember(drag) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0f && dragOffset.floatValue > 0f) Offset(0f, drag.dragBy(available.y)) else Offset.Zero

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (available.y > 0f && source == NestedScrollSource.UserInput) Offset(0f, drag.dragBy(available.y)) else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragOffset.floatValue <= 0f) return Velocity.Zero
                drag.settle(available.y) { currentOnDismiss() }
                return available
            }
        }
    }

    val hazeState = LocalHazeState.current
    val host = LocalAppSheetHost.current
    val backdrop = remember(hazeState, host) {
        if (hazeState != null && host != null) {
            HazeInput.Sources(hazeState, HazeSourceSelection.All.where { it.key === host })
        } else {
            null
        }
    }
    val backdropStyle = remember(scrimProgress, dragOffset, metrics) {
        HazeBlurStyle {
            blurRadius(4.dp)
            noiseFactor(0f)
            alpha(metrics.scrimAlpha(scrimProgress.value, dragOffset.floatValue))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (backdrop != null && isBlurEnabled) {
                        Modifier.hazeBlur(input = backdrop, style = backdropStyle)
                    } else {
                        Modifier
                    },
                )
                .drawBehind {
                    drawRect(scrimColor, alpha = metrics.scrimAlpha(scrimProgress.value, dragOffset.floatValue))
                }
                .pointerInput(Unit) { detectTapGestures { if (visibleState.targetState) currentOnDismiss() } }
                .clearAndSetSemantics {
                    contentDescription = closeLabel
                    onClick {
                        if (visibleState.targetState) currentOnDismiss()
                        true
                    }
                },
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Column(
                modifier = modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .onSizeChanged { metrics.heightPx = it.height }
                    .graphicsLayer {
                        val progress = sheetProgress.value
                        if (isSliding) {
                            translationY = (1f - progress) * size.height + dragOffset.floatValue
                        } else {
                            alpha = progress
                            translationY = dragOffset.floatValue
                        }
                    }
                    .appGlass(
                        shape = RoundedCornerTopShape28dp,
                        fill = if (isBlurEnabled) c.glass78 else c.glassSolid,
                        isBlurred = isBlurEnabled,
                    )
                    .pointerInput(Unit) { detectTapGestures { } }
                    .then(
                        if (isDragEnabled) {
                            Modifier
                                .nestedScroll(nestedScroll)
                                .draggable(
                                    state = rememberDraggableState { delta -> drag.dragBy(delta) },
                                    orientation = Orientation.Vertical,
                                    onDragStopped = { velocity -> drag.settle(velocity) { currentOnDismiss() } },
                                )
                        } else {
                            Modifier
                        },
                    )
                    .semantics { isTraversalGroup = true }
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppSheetHandle()
                CompositionLocalProvider(LocalHazeState provides null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 24.dp),
                        content = content,
                    )
                }
            }
        }
    }
}

private class AppSheetDrag(
    private val offset: MutableFloatState,
    private val metrics: AppSheetMetrics,
    private val closingVelocity: Float,
    private val onThreshold: () -> Unit,
) {
    fun dragBy(delta: Float): Float {
        val old = offset.floatValue
        val new = (old + delta).coerceAtLeast(0f)
        offset.floatValue = new
        val isPast = metrics.heightPx > 0 && new > metrics.heightPx * CLOSE_FRACTION
        if (isPast && !metrics.isPastThreshold) onThreshold()
        metrics.isPastThreshold = isPast
        return new - old
    }

    suspend fun settle(velocity: Float, onClose: () -> Unit) {
        val start = offset.floatValue
        if (start <= 0f) return
        if (velocity > closingVelocity || (metrics.heightPx > 0 && start > metrics.heightPx * CLOSE_FRACTION)) {
            onClose()
            return
        }
        animate(start, 0f, animationSpec = tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard)) { value, _ ->
            offset.floatValue = value
        }
        metrics.isPastThreshold = false
    }

    companion object {
        const val CLOSE_FRACTION = 0.3f
    }
}

@Composable
private fun AppSheetHandle() {
    val c = LocalAppColors.current

    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 12.dp)
            .size(width = 44.dp, height = 5.dp)
            .background(c.handle, RoundedCornerShape3dp),
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetHeaderPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                    subtitle = "Chọn ngày âm lịch",
                    actionLabel = "Xong",
                    onAction = {},
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetHeaderDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                    subtitle = "Chọn ngày âm lịch",
                )
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSheetHeaderLargeFontPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                )
            }
        }
    }
}
