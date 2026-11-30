package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DayLeafUiModel
import kotlinx.coroutines.launch

@Composable
fun TearableDayLeaf(
    leaf: DayLeafUiModel,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    modifier: Modifier = Modifier,
    canTear: Boolean = true,
    content: @Composable (leaf: DayLeafUiModel, modifier: Modifier) -> Unit,
) {
    val motionLevel = LocalMotionLevel.current
    val scope = rememberCoroutineScope()
    val drag = remember { Animatable(0f) }
    val flight = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(leaf) }
    var leaving by remember { mutableStateOf<DayLeafUiModel?>(null) }
    var isForward by remember { mutableStateOf(true) }
    var startOffset by remember { mutableFloatStateOf(0f) }
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val returnSpec = motionSpec(motionLevel, full = spring<Float>(), reduced = spring())

    LaunchedEffect(leaf) {
        if (leaf.date == shown.date || motionLevel == MotionLevel.MINIMAL) {
            shown = leaf
            leaving = null
            return@LaunchedEffect
        }
        startOffset = drag.value
        isForward = leaf.date > shown.date
        leaving = shown
        shown = leaf
        drag.snapTo(0f)
        flight.snapTo(0f)
        flight.animateTo(
            targetValue = 1f,
            animationSpec = motionSpec(
                level = motionLevel,
                full = tween(
                    durationMillis = if (canTear) AppMotion.DurationMillis.Enter else AppMotion.DurationMillis.Quick,
                    easing = AppMotion.Easing.Standard,
                ),
                reduced = tween(AppMotion.DurationMillis.Quick),
            ),
        )
        leaving = null
    }

    Box(
        modifier = modifier.pointerInput(motionLevel) {
            val edge = 8.dp.toPx()
            var isTracking = false
            detectHorizontalDragGestures(
                onDragStart = { offset -> isTracking = offset.x > edge && offset.x < size.width - edge },
                onDragEnd = {
                    if (isTracking) {
                        val threshold = size.width * 0.3f
                        when {
                            drag.value <= -threshold -> latestOnSwipeNext()
                            drag.value >= threshold -> latestOnSwipePrevious()
                        }
                        scope.launch { drag.animateTo(0f, returnSpec) }
                    }
                    isTracking = false
                },
                onDragCancel = {
                    isTracking = false
                    scope.launch { drag.animateTo(0f, returnSpec) }
                },
                onHorizontalDrag = { change, amount ->
                    if (isTracking) {
                        change.consume()
                        scope.launch { drag.snapTo(drag.value + amount) }
                    }
                },
            )
        },
    ) {
        val leavingLeaf = leaving
        val isTearing = canTear && motionLevel == MotionLevel.FULL
        if (leavingLeaf != null && isTearing && !isForward) {
            content(
                leavingLeaf,
                Modifier
                    .clearAndSetSemantics {}
                    .graphicsLayer { translationX = startOffset * (1f - flight.value) },
            )
            content(
                shown,
                Modifier.graphicsLayer {
                    val remaining = 1f - flight.value
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    translationX = -size.width * 1.2f * remaining
                    translationY = -12.dp.toPx() * remaining
                    rotationZ = -4f * remaining
                },
            )
        } else {
            content(
                shown,
                Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    translationX = drag.value
                    rotationZ = 4f * (drag.value / size.width).coerceIn(-1f, 1f)
                },
            )
            if (leavingLeaf != null) {
                content(
                    leavingLeaf,
                    Modifier
                        .clearAndSetSemantics {}
                        .graphicsLayer {
                            val progress = flight.value
                            if (isTearing) {
                                val startRotation = 4f * (startOffset / size.width).coerceIn(-1f, 1f)
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                translationX = startOffset + (-size.width * 1.2f - startOffset) * progress
                                translationY = -12.dp.toPx() * progress
                                rotationZ = startRotation + (-4f - startRotation) * progress
                            } else {
                                alpha = 1f - progress
                            }
                        },
                )
            }
        }
    }
}
