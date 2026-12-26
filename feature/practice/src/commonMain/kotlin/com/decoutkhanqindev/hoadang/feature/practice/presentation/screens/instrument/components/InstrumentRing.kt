package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.motion.rememberFrameClock
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha45
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFCF8EEAlpha80
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_khanh

@Composable
fun InstrumentRing(
    state: InstrumentState,
    label: String,
    motion: InstrumentMotion,
    onStrike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val frame = rememberFrameClock(isRunning = motion.isMoving, onFrame = motion::step)
    val latestOnStrike by rememberUpdatedState(onStrike)
    val latestInstrument by rememberUpdatedState(state.instrument)
    val announced = state.todayCount - state.todayCount % InstrumentViewModel.ANNOUNCE_EVERY
    val dots = min(state.goal, InstrumentViewModel.MAX_DOTS)
    val lit = animateFloatAsState(
        targetValue = if (state.goal <= 0) 0f else (min(state.todayCount.toFloat() / state.goal, 1f) * dots).toInt().toFloat(),
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(if (state.todayCount == 0) AppMotion.DurationMillis.Base else AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "InstrumentLitBeads",
    )

    SideEffect(state.instrument) { motion.reset() }

    Box(
        modifier = modifier
            .size(300.dp)
            .graphicsLayer()
            .drawWithCache {
                val radius = size.minDimension / 2f - 6.4.dp.toPx()
                val dotRadius = 3.2.dp.toPx()
                val guruRadius = 6.7.dp.toPx()
                val stroke = Stroke(1.dp.toPx())
                val guruStroke = Stroke(1.4.dp.toPx())
                val centers = List(dots) { index ->
                    val angle = 2 * PI * index / dots - PI / 2
                    Offset(size.width / 2f + radius * cos(angle).toFloat(), size.height / 2f + radius * sin(angle).toFloat())
                }
                val guru = Offset(size.width / 2f, size.height / 2f - radius)
                onDrawBehind {
                    val struck = lit.value
                    for (index in 1 until centers.size) {
                        val glow = (struck - index).coerceIn(0f, 1f)
                        if (glow < 1f) {
                            drawCircle(PaperFCF8EEAlpha80, dotRadius, centers[index])
                            drawCircle(GoldC09423Alpha45, dotRadius, centers[index], style = stroke)
                        }
                        if (glow > 0f) {
                            drawCircle(Jade4A7550Alpha92, dotRadius, centers[index], alpha = glow)
                            drawCircle(GoldF6DD79Alpha90, dotRadius, centers[index], alpha = glow, style = stroke)
                        }
                    }
                    drawCircle(c.accentRed, guruRadius, guru)
                    drawCircle(GoldF6DD79, guruRadius, guru, style = guruStroke)
                }
            }
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
                stateDescription = announced.toString()
                liveRegion = LiveRegionMode.Polite
                onClick {
                    latestOnStrike()
                    true
                }
            }
            .onKeyEvent { event ->
                val isStrikeKey = event.key == Key.Enter || event.key == Key.NumPadEnter ||
                    event.key == Key.DirectionCenter || event.key == Key.Spacebar
                if (isStrikeKey && event.type == KeyEventType.KeyUp) latestOnStrike()
                isStrikeKey
            }
            .focusable()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var lastStrikeMillis = -InstrumentMotion.CHORD_MILLIS
                    while (true) {
                        awaitPointerEvent().changes.forEach { change ->
                            if (change.changedToDown() && change.uptimeMillis - lastStrikeMillis >= InstrumentMotion.CHORD_MILLIS) {
                                lastStrikeMillis = change.uptimeMillis
                                latestOnStrike()
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer()
                .drawWithCache {
                    val start = 80.dp.toPx()
                    val spread = 52.dp.toPx()
                    val stroke = Stroke(1.5.dp.toPx())
                    onDrawBehind {
                        frame.value
                        if (motion.isMoving) {
                            val progress = motion.rippleProgress
                            if (progress < 1f) {
                                drawCircle(c.primaryMain, start + spread * progress, alpha = 0.5f * (1f - progress), style = stroke)
                            }
                        }
                    }
                },
        )
        Crossfade(
            targetState = state.instrument,
            modifier = Modifier.matchParentSize(),
            animationSpec = when (LocalMotionLevel.current) {
                MotionLevel.FULL -> tween(AppMotion.DurationMillis.Base)
                MotionLevel.REDUCED -> tween(AppMotion.DurationMillis.Quick)
                MotionLevel.MINIMAL -> snap()
            },
            label = "InstrumentFace",
        ) { instrument ->
            InstrumentFace(instrument = instrument, motion = motion, frame = frame, isCurrent = { instrument == latestInstrument })
        }
    }
}

@Composable
private fun InstrumentFace(
    instrument: InstrumentValue,
    motion: InstrumentMotion,
    frame: State<Long>,
    isCurrent: () -> Boolean,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (instrument) {
            InstrumentValue.MO -> WoodenFish(
                modifier = Modifier.graphicsLayer {
                    frame.value
                    val squash = if (isCurrent()) motion.squashPercent / 100f else 0f
                    transformOrigin = TransformOrigin(0.5f, 0.85f)
                    scaleX = 1f + squash / 2f
                    scaleY = 1f - squash
                },
            )
            InstrumentValue.BELL -> Image(
                painter = painterResource(DesignRes.drawable.hd_bell),
                contentDescription = null,
                modifier = Modifier.size(160.dp).graphicsLayer {
                    frame.value
                    transformOrigin = TransformOrigin(0.5f, 0.12f)
                    val scale = if (isCurrent()) motion.bodyScale else 1f
                    scaleX = scale
                    scaleY = scale
                    rotationZ = if (isCurrent()) motion.angleDegrees else 0f
                },
            )
            InstrumentValue.KHANH -> Image(
                painter = painterResource(DesignRes.drawable.hd_khanh),
                contentDescription = null,
                modifier = Modifier.size(160.dp).graphicsLayer {
                    frame.value
                    transformOrigin = TransformOrigin(0.5f, 0.08f)
                    rotationZ = if (isCurrent()) motion.angleDegrees else 0f
                },
            )
        }
    }
}
