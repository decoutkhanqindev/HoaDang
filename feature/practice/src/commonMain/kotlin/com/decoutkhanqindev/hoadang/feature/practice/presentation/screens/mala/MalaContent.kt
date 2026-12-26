package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.count
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.goldRimBrush
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.rememberFrameClock
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C3014Alpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C3014Alpha22
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha45
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.JadeA9C29A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusB4574AAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusB4574AAlpha85
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LotusF4ABA6
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperDCCB9F
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF3E8CF
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFFFDF6
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape22dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components.MalaMotion
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components.MalaPhraseSheet
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components.MalaSettingsSheet
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_beads_per_round_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_beads_suffix
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_change_phrase
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_count_one
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_end_session
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_hint
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_new_string_confirm
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_new_string_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_next_round
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_pause
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_paused_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_paused_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_label
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_phrase_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_progress
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_progress_paused
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_progress_round_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_reset
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_reset_description
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_reset_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_resume
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_round_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_settings_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_counter_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_gear_six
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pause
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play

@Composable
fun MalaContent(
    state: MalaState,
    onIntent: (MalaIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val scrollState = rememberScrollState()
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        if (!state.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appBlurSource(zIndex = 1f)
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 68.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PhraseBlock(state = state, onIntent = onIntent)
                Row(modifier = Modifier.padding(top = 16.dp), verticalAlignment = Alignment.Bottom) {
                    BeadCounter(bead = state.bead, color = c.primaryDeep)
                    BasicText(
                        text = stringResource(Res.string.mala_beads_suffix, state.beadsPerRound),
                        color = { c.textMuted },
                        style = BodyXLargeBold.withHalo(),
                        modifier = Modifier.padding(start = 8.dp, bottom = 1.dp),
                    )
                }
                BasicText(
                    text = progressLine(state),
                    color = { c.textMuted },
                    style = BodySmallMedium.withHalo().copy(textAlign = TextAlign.Center),
                    modifier = Modifier.padding(start = 16.dp, top = 1.dp, end = 16.dp),
                )
                Box(modifier = Modifier.fillMaxWidth().padding(top = 42.dp), contentAlignment = Alignment.Center) {
                    MalaString(state = state, colors = c, onCount = { onIntent(MalaIntent.Bead.Count(isSwipe = it)) })
                    PausedCard(state = state, onIntent = onIntent)
                }
                if (!state.isPaused) {
                    Column(
                        modifier = Modifier.heightIn(min = 59.dp).padding(start = 16.dp, top = 7.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (state.isRoundComplete) {
                            BasicText(
                                text = stringResource(Res.string.mala_round_done),
                                modifier = Modifier.padding(top = 4.dp),
                                color = { c.accentRedDeep },
                                style = HeadlineMedium.withHalo(),
                            )
                            BasicText(text = stringResource(Res.string.mala_next_round, state.round + 1), color = { c.textMuted }, style = BodySmall.withHalo())
                        } else {
                            BasicText(
                                text = stringResource(Res.string.mala_hint),
                                color = { c.textMuted },
                                style = BodySmallMedium.withHalo().copy(textAlign = TextAlign.Center),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 17.dp, end = 16.dp)
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppSecondaryButton(
                            text = stringResource(Res.string.mala_pause),
                            onClick = { onIntent(MalaIntent.Session.Pause) },
                            icon = DesignRes.drawable.ic_pause,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        AppSecondaryButton(
                            text = stringResource(Res.string.mala_reset),
                            onClick = { onIntent(MalaIntent.Session.RequestReset) },
                            icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                            color = c.textMuted,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }
        AppTopBar(
            title = stringResource(Res.string.mala_title),
            onNavigateBack = { onIntent(MalaIntent.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            AppIconButton(
                icon = DesignRes.drawable.ic_hd_scroll,
                contentDescription = stringResource(Res.string.mala_phrase_title),
                onClick = { onIntent(MalaIntent.Phrase.ShowPhraseSheet) },
            )
            AppIconButton(
                icon = DesignRes.drawable.ic_gear_six,
                contentDescription = stringResource(Res.string.mala_settings_title),
                onClick = { onIntent(MalaIntent.Settings.ShowSettingsSheet) },
            )
        }
        MalaSettingsSheet(state = state, onIntent = onIntent)
        MalaPhraseSheet(phrase = state.phrase, onIntent = onIntent)
        AppConfirmSheet(
            isVisible = state.showResetConfirm,
            title = stringResource(Res.string.mala_reset_title),
            description = stringResource(Res.string.mala_reset_description),
            confirmLabel = stringResource(Res.string.mala_reset),
            onConfirm = { onIntent(MalaIntent.Session.ConfirmReset) },
            onDismiss = { onIntent(MalaIntent.Session.DismissReset) },
        )
        AppConfirmSheet(
            isVisible = state.settings.pendingBeadsPerRound != null,
            title = stringResource(Res.string.mala_new_string_title, state.settings.pendingBeadsPerRound ?: state.beadsPerRound),
            description = stringResource(Res.string.mala_beads_per_round_note),
            confirmLabel = stringResource(Res.string.mala_new_string_confirm),
            onConfirm = { onIntent(MalaIntent.Settings.ConfirmBeadsPerRound) },
            onDismiss = { onIntent(MalaIntent.Settings.DismissBeadsPerRound) },
            isDestructive = false,
        )
    }
}

@Composable
private fun PhraseBlock(
    state: MalaState,
    onIntent: (MalaIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val phrase = state.phrase.phraseText ?: return
    val label = stringResource(Res.string.mala_change_phrase)

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .onClick { onIntent(MalaIntent.Phrase.ShowPhraseSheet) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(text = stringResource(Res.string.mala_phrase_label), color = { c.textMuted }, style = Eyebrow.withHalo())
        BasicText(text = phrase, color = { c.textPrimary }, style = HeadlineMedium.withHalo().copy(textAlign = TextAlign.Center))
    }
}

@Composable
private fun BeadCounter(
    bead: Int,
    color: Color,
) {
    val rise = with(LocalDensity.current) { 8.dp.roundToPx() }

    if (LocalMotionLevel.current == MotionLevel.FULL) {
        AnimatedContent(
            targetState = bead,
            transitionSpec = {
                (slideInVertically(tween(120)) { rise } + fadeIn(tween(120)))
                    .togetherWith(slideOutVertically(tween(120)) { -rise } + fadeOut(tween(120)))
                    .using(SizeTransform(clip = false) { _, _ -> tween(120) })
            },
            label = "MalaBeadCounter",
        ) { shown -> BeadCount(bead = shown, color = color) }
    } else {
        BeadCount(bead = bead, color = color)
    }
}

@Composable
private fun BeadCount(
    bead: Int,
    color: Color,
) {
    BasicText(
        text = bead.toString(),
        modifier = Modifier.lineBox(Number80.lineHeight),
        color = { color },
        style = Number80.withHalo(),
    )
}

@Composable
private fun MalaString(
    state: MalaState,
    colors: AppColors,
    onCount: (isSwipe: Boolean) -> Unit,
) {
    val press = remember { Animatable(1f) }
    var drag by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val motionLevel = LocalMotionLevel.current
    val isAnimated = motionLevel != MotionLevel.MINIMAL
    val current = state.round * state.beadsPerRound + state.bead
    val motion = remember(motionLevel) { MalaMotion(motionLevel, current) }
    val frame = rememberFrameClock(isRunning = motion.isMoving, onFrame = motion::step)
    val latestOnCount by rememberUpdatedState(onCount)
    val beadAlpha by animateFloatAsState(
        targetValue = if (state.isPaused) 0.38f else 1f,
        animationSpec = tween(if (isAnimated) AppMotion.DurationMillis.Base else 0),
    )
    val label = stringResource(Res.string.mala_count_one)
    val announced = if (state.isRoundComplete) state.bead else state.bead - state.bead % MalaViewModel.ANNOUNCE_EVERY
    val latestState by rememberUpdatedState(state)

    SideEffect(current) {
        motion.moveTo(
            position = current,
            guruDistance = min(state.bead, state.beadsPerRound - state.bead),
            isRoundComplete = state.isRoundComplete,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .graphicsLayer { alpha = beadAlpha }
            .drawWithCache {
                val radius = 300.dp.toPx()
                val center = Offset(size.width / 2f, size.height * 0.74f - radius)
                val beadRadius = 15.dp.toPx()
                val highlight = Offset(-beadRadius * 0.32f, -beadRadius * 0.4f)
                val light = beadRadius * 1.924f
                val passed = Brush.radialGradient(0f to JadeA9C29A, 0.56f to colors.primaryMain, 1f to colors.primaryDeep, center = highlight, radius = light)
                val upcoming = Brush.radialGradient(0f to PaperFFFDF6, 0.56f to PaperF3E8CF, 1f to PaperDCCB9F, center = highlight, radius = light)
                val guru = Brush.radialGradient(0f to LotusF4ABA6, 0.56f to colors.accentRed, 1f to colors.accentRedDeep, center = highlight, radius = light)
                val shadowOffset = Offset(0f, 4.dp.toPx())
                val shadowRadius = beadRadius + 5.dp.toPx()
                val shadow = Brush.radialGradient(0.55f to Brown3C3014Alpha22, 1f to Brown3C3014Alpha00, center = shadowOffset, radius = shadowRadius)
                val string = Stroke(2.dp.toPx())
                val ring = Stroke(1.dp.toPx())
                val haloRadius = 33.dp.toPx()
                val haloSize = Size(haloRadius * 2f, haloRadius * 2f)
                val haloCenter = Offset(haloRadius, haloRadius)
                val haloFill = Brush.verticalGradient(0f to colors.pickTop, 0.5f to colors.pickMid, 1f to colors.pickBottom, endY = haloSize.height)
                val haloRim = colors.goldRimBrush(haloSize)
                val haloStroke = Stroke(1.2.dp.toPx())
                val haloShadowRadius = haloRadius + 8.dp.toPx()
                val haloShadow = Brush.radialGradient(
                    0.7f to colors.pickShadow,
                    1f to Color.Transparent,
                    center = haloCenter + shadowOffset,
                    radius = haloShadowRadius,
                )
                val strandGap = 3.dp.toPx()
                val strandLength = 34.dp.toPx()
                val strandWidth = 2.dp.toPx()
                val rippleStart = 40.dp.toPx()
                val rippleSpread = 30.dp.toPx()
                val ripple = Stroke(1.5.dp.toPx())
                val slot = center + Offset(0f, radius)
                fun point(distance: Float, sag: Float): Offset {
                    val angle = (90f - distance * 7f) * PI / 180
                    return Offset(
                        x = center.x + radius * cos(angle).toFloat(),
                        y = center.y - 4f * sag + (radius + 5f * sag) * sin(angle).toFloat(),
                    )
                }
                fun DrawScope.drawBead(brush: Brush, border: Color, at: Offset, factor: Float, alpha: Float) {
                    translate(at.x, at.y) {
                        scale(factor, pivot = Offset.Zero) {
                            drawCircle(shadow, shadowRadius, shadowOffset, alpha = alpha)
                            drawCircle(brush, beadRadius, Offset.Zero, alpha = alpha)
                            drawCircle(border, beadRadius, Offset.Zero, alpha = alpha, style = ring)
                        }
                    }
                }
                fun DrawScope.drawTassel(at: Offset, factor: Float, alpha: Float) {
                    val top = at.y + beadRadius * factor - 1.dp.toPx()
                    rotate(degrees = -motion.tasselDegrees, pivot = Offset(at.x, top)) {
                        for (strand in -4..4) {
                            val angle = strand * 5f * PI.toFloat() / 180f
                            val length = strandLength - abs(strand) * strandGap
                            val start = Offset(at.x + strand * strandGap, top)
                            drawLine(
                                color = LotusB4574AAlpha85,
                                start = start,
                                end = start + Offset(-sin(angle) * length, cos(angle) * length),
                                strokeWidth = strandWidth,
                                cap = StrokeCap.Round,
                                alpha = alpha,
                            )
                        }
                    }
                }
                onDrawBehind {
                    frame.value
                    val bead = latestState.bead
                    val remaining = latestState.beadsPerRound - bead
                    val isRoundComplete = latestState.isRoundComplete
                    val offset = drag
                    val pressed = press.value
                    val sag = motion.sagDp(offset).dp.toPx()
                    fun positionOf(distance: Int): Float = distance + motion.lagNotches(distance) + offset
                    fun nearness(distance: Int): Float = 1f - abs(positionOf(distance)).coerceAtMost(1f)
                    fun drawBeadAt(distance: Int, alpha: Float) {
                        val at = point(positionOf(distance), sag)
                        val near = nearness(distance)
                        val pressFactor = 1f - near * (1f - pressed)
                        when {
                            distance == remaining || distance == -bead -> {
                                val factor = (1.267f + 0.266f * near) * pressFactor
                                drawBead(guru, GoldF6DD79Alpha90, at, factor, alpha)
                                drawTassel(at, factor, alpha)
                            }
                            distance == 0 || (distance < 0 && -distance < bead) ->
                                drawBead(passed, GoldF6DD79Alpha90, at, (1f + 0.333f * near) * pressFactor, alpha)
                            else -> drawBead(upcoming, GoldC09423Alpha45, at, 1f + 0.333f * near, alpha)
                        }
                    }
                    drawArc(
                        color = Jade4A7550Alpha35,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius - 9f * sag),
                        size = Size(radius * 2f, (radius + 5f * sag) * 2f),
                        style = string,
                    )
                    for (index in 0 until MalaMotion.RIPPLE_RINGS) {
                        val progress = AppMotion.Easing.Calm.transform(motion.rippleProgress(index))
                        if (progress > 0f && progress < 1f) {
                            drawCircle(LotusB4574AAlpha35, rippleStart + rippleSpread * progress, slot, alpha = 1f - progress, style = ripple)
                        }
                    }
                    for (distance in -MalaMotion.SIDE_BEADS..MalaMotion.SIDE_BEADS) drawBeadAt(distance, alpha = 1f)
                    if (!isRoundComplete) {
                        translate(slot.x - haloRadius, slot.y - haloRadius) {
                            drawCircle(haloShadow, haloShadowRadius, haloCenter + shadowOffset)
                            drawCircle(haloFill, haloRadius, haloCenter)
                            drawCircle(haloRim, haloRadius, haloCenter, style = haloStroke)
                        }
                        for (distance in -1..1) {
                            val near = nearness(distance)
                            if (near > 0f) drawBeadAt(distance, alpha = near)
                        }
                    }
                }
            }
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
                stateDescription = announced.toString()
                liveRegion = LiveRegionMode.Polite
                onClick {
                    latestOnCount(false)
                    true
                }
            }
            .pointerInput(motion, state.isPaused) {
                if (state.isPaused) return@pointerInput
                val threshold = 24.dp.toPx()
                val notch = MalaMotion.NOTCH_DP.dp.toPx()
                val slop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (isAnimated) scope.launch { press.animateTo(0.94f, AppMotion.Spring.press()) }
                    var dx = 0f
                    var dy = 0f
                    var isMulti = false
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } > 1) isMulti = true
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val delta = change.positionChange()
                        dx += delta.x
                        dy += delta.y
                        if (isAnimated && !isMulti) drag = (dx / notch).coerceIn(-1f, 0f)
                        if (!change.pressed) break
                    }
                    val isSwipe = -dx > minOf(threshold, notch * 0.4f) && abs(dy) < abs(dx)
                    val isTap = abs(dx) < slop && abs(dy) < slop
                    if (!isMulti && (isSwipe || isTap)) latestOnCount(isSwipe)
                    scope.launch { press.animateTo(1f, AppMotion.Spring.press()) }
                    motion.release(drag)
                    drag = 0f
                }
            },
    )
}

@Composable
private fun PausedCard(
    state: MalaState,
    onIntent: (MalaIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val rise = with(LocalDensity.current) { 16.dp.roundToPx() }
    val duration = if (LocalMotionLevel.current != MotionLevel.MINIMAL) 300 else 0

    AnimatedVisibility(
        visible = state.isPaused,
        enter = fadeIn(tween(duration)) + slideInVertically(tween(duration)) { rise },
        exit = fadeOut(tween(duration)) + slideOutVertically(tween(duration)) { rise },
        modifier = Modifier.padding(horizontal = 30.dp),
    ) {
        AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape22dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 19.dp, top = 18.dp, end = 19.dp, bottom = 19.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(DesignRes.drawable.ic_pause),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    colorFilter = ColorFilter.tint(c.primaryMain),
                )
                BasicText(
                    text = stringResource(Res.string.mala_paused_title),
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    color = { c.textPrimary },
                    style = HeadlineSmall,
                )
                BasicText(
                    text = stringResource(Res.string.mala_paused_note, state.bead, state.round),
                    color = { c.textMuted },
                    style = BodySmall.copy(textAlign = TextAlign.Center),
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.mala_resume),
                    onClick = { onIntent(MalaIntent.Session.Resume) },
                    icon = DesignRes.drawable.ic_play,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 6.dp),
                )
                AppTextButton(
                    text = stringResource(Res.string.mala_end_session),
                    onClick = { onIntent(MalaIntent.Session.EndSession) },
                    color = c.textMuted,
                )
            }
        }
    }
}

@Composable
private fun progressLine(state: MalaState): String = when {
    state.isPaused -> stringResource(Res.string.mala_progress_paused, state.round, state.sessionMinutes)
    state.isRoundComplete -> stringResource(Res.string.mala_progress_round_done, state.round, count(state.todayBeads))
    else -> stringResource(Res.string.mala_progress, state.round, count(state.todayBeads), state.todayMinutes)
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MalaContentPreview() {
    Theme {
        MalaContent(
            state = MalaState(
                isLoading = false,
                bead = 42,
                round = 2,
                todayBeads = 258,
                todayMinutes = 14,
                phrase = MalaState().phrase.copy(phraseText = "Câu niệm mẫu 1"),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MalaContentRoundDonePreview() {
    Theme {
        MalaContent(
            state = MalaState(isLoading = false, bead = 108, round = 2, isRoundComplete = true, todayBeads = 216),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MalaContentPausedPreview() {
    Theme {
        MalaContent(state = MalaState(isLoading = false, bead = 42, round = 2, isPaused = true, sessionMinutes = 14), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun MalaContentLargeFontPreview() {
    Theme {
        MalaContent(
            state = MalaState(
                isLoading = false,
                bead = 42,
                round = 2,
                todayBeads = 258,
                todayMinutes = 14,
                phrase = MalaState().phrase.copy(phraseText = "Câu niệm mẫu 1"),
            ),
            onIntent = {},
        )
    }
}
