package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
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
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSlider
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number72
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentGoalSheet
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentSoundSheet
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_all_time
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto_fast
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto_slow
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto_stop
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto_tempo
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_auto_tempo_label
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_continue
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_reached
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_goal_suffix
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_auto
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_large_goal
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_pick_sound
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_reset
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_reset_description
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_reset_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_tab_bell
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_tab_khanh
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_tab_mo
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_title_bell
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_title_khanh
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_title_mo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_counter_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_khanh
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pause
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_high
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_slash
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_target

@Composable
fun InstrumentContent(
    state: InstrumentState,
    onIntent: (InstrumentIntent) -> Unit,
    onStrike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(redX = 238.dp, redY = 612.dp, redSize = 190.dp, blueX = (-130).dp, blueY = 300.dp, blueSize = 240.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                BasicText(text = count(state.todayCount), color = { c.primaryDeep }, style = Number72)
                BasicText(
                    text = stringResource(Res.string.instrument_goal_suffix, count(state.goal)),
                    color = { c.textMuted },
                    style = Number26,
                    modifier = Modifier.padding(start = 6.dp, bottom = 12.dp),
                )
            }
            BasicText(
                text = stringResource(Res.string.instrument_all_time, count(state.allTimeCount)),
                color = { c.textMuted },
                style = LabelLarge,
            )
            InstrumentRing(state = state, colors = c, onStrike = onStrike)
            BasicText(
                text = stringResource(hintOf(state)),
                color = { c.textMuted },
                style = BodyMedium.copy(textAlign = TextAlign.Center),
            )
            when {
                state.isGoalReached -> GoalCard(state = state, onIntent = onIntent)
                state.auto.isRunning -> AutoCard(tempo = state.auto.tempo, onIntent = onIntent)
                else -> {
                    AppSegmentedTabs(
                        options = InstrumentValue.entries.map { stringResource(tabName(it)) },
                        selectedIndex = state.instrument.ordinal,
                        onSelect = { onIntent(InstrumentIntent.Strike.SelectInstrument(InstrumentValue.entries[it])) },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppSecondaryButton(
                            text = stringResource(Res.string.instrument_auto),
                            onClick = { onIntent(InstrumentIntent.Auto.StartAuto) },
                            icon = DesignRes.drawable.ic_play,
                            modifier = Modifier.weight(1f),
                        )
                        AppSecondaryButton(
                            text = stringResource(Res.string.instrument_reset),
                            onClick = { onIntent(InstrumentIntent.Strike.RequestReset) },
                            icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                            color = c.textMuted,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        AppTopBar(
            title = stringResource(titleOf(state.instrument)),
            onNavigateBack = { onIntent(InstrumentIntent.NavigateBack) },
        ) {
            AppIconButton(
                icon = if (state.sound.isMuted) DesignRes.drawable.ic_speaker_slash else DesignRes.drawable.ic_speaker_high,
                contentDescription = stringResource(Res.string.instrument_pick_sound),
                onClick = { onIntent(InstrumentIntent.Sound.ShowSoundSheet) },
            )
            AppIconButton(
                icon = DesignRes.drawable.ic_target,
                contentDescription = stringResource(Res.string.instrument_goal),
                onClick = { onIntent(InstrumentIntent.Goal.ShowGoalSheet) },
            )
        }
        InstrumentSoundSheet(state = state, onIntent = onIntent)
        InstrumentGoalSheet(goal = state.goalSheet, onIntent = onIntent)
        AppConfirmSheet(
            isVisible = state.showResetConfirm,
            title = stringResource(Res.string.instrument_reset_title),
            description = stringResource(Res.string.instrument_reset_description),
            confirmLabel = stringResource(Res.string.instrument_reset),
            onConfirm = { onIntent(InstrumentIntent.Strike.ConfirmReset) },
            onDismiss = { onIntent(InstrumentIntent.Strike.DismissReset) },
        )
    }
}

@Composable
private fun InstrumentRing(
    state: InstrumentState,
    colors: AppColors,
    onStrike: () -> Unit,
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val isAnimated = LocalMotionLevel.current != MotionLevel.MINIMAL
    val label = stringResource(titleOf(state.instrument))
    val announced = state.todayCount - state.todayCount % InstrumentViewModel.ANNOUNCE_EVERY
    val dots = min(state.goal, InstrumentViewModel.MAX_DOTS)
    val filled = if (state.goal <= 0) 0 else (min(state.todayCount.toFloat() / state.goal, 1f) * dots).toInt()

    Box(
        modifier = Modifier
            .size(300.dp)
            .drawWithCache {
                val radius = size.minDimension / 2f - 6.dp.toPx()
                val dotRadius = 4.dp.toPx()
                val stroke = Stroke(1.dp.toPx())
                val centers = List(dots) { index ->
                    val angle = 2 * PI * index / dots - PI / 2
                    Offset(size.width / 2f + radius * cos(angle).toFloat(), size.height / 2f + radius * sin(angle).toFloat())
                }
                onDrawBehind {
                    centers.forEachIndexed { index, center ->
                        when {
                            index == 0 -> drawCircle(colors.accentRed, dotRadius, center)
                            index < filled -> drawCircle(colors.primaryMain, dotRadius, center)
                            else -> drawCircle(colors.primaryMain, dotRadius, center, style = stroke)
                        }
                    }
                }
            }
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
                stateDescription = announced.toString()
                liveRegion = LiveRegionMode.Polite
            }
            .onClick {
                onStrike()
                if (isAnimated) {
                    scope.launch {
                        scale.snapTo(0.95f)
                        scale.animateTo(1f, tween(AppMotion.DurationMillis.Quick, easing = AppMotion.Easing.Enter))
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(instrumentIcon(state.instrument)),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
            colorFilter = ColorFilter.tint(colors.primaryDeep),
        )
    }
}

@Composable
private fun AutoCard(
    tempo: Int,
    onIntent: (InstrumentIntent) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicText(text = stringResource(Res.string.instrument_auto_tempo_label), color = { c.textMuted }, style = LabelMediumBold)
            BasicText(text = stringResource(Res.string.instrument_auto_tempo, tempo), color = { c.primaryDeep }, style = BodyLargeBold)
            AppSlider(
                value = tempo,
                valueRange = InstrumentViewModel.MIN_TEMPO..InstrumentViewModel.MAX_TEMPO,
                onValueChange = { onIntent(InstrumentIntent.Auto.ChangeTempo(it)) },
                contentDescription = stringResource(Res.string.instrument_auto_tempo_label),
                step = InstrumentViewModel.TEMPO_STEP,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BasicText(text = stringResource(Res.string.instrument_auto_slow), color = { c.textMuted }, style = LabelLarge)
                BasicText(text = stringResource(Res.string.instrument_auto_fast), color = { c.textMuted }, style = LabelLarge)
            }
            AppPrimaryButton(
                text = stringResource(Res.string.instrument_auto_stop),
                onClick = { onIntent(InstrumentIntent.Auto.StopAuto) },
                icon = DesignRes.drawable.ic_pause,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun GoalCard(
    state: InstrumentState,
    onIntent: (InstrumentIntent) -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp, tint = AppGlassTint.RED) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicText(text = stringResource(Res.string.instrument_goal_reached, count(state.goal)), color = { c.textPrimary }, style = BodyLargeBold)
            BasicText(text = stringResource(Res.string.instrument_all_time, count(state.allTimeCount)), color = { c.textMuted }, style = LabelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppPrimaryButton(
                    text = stringResource(Res.string.instrument_continue),
                    onClick = { onIntent(InstrumentIntent.Strike.ContinueAfterGoal) },
                    modifier = Modifier.weight(1f),
                )
                AppSecondaryButton(
                    text = stringResource(Res.string.instrument_reset),
                    onClick = { onIntent(InstrumentIntent.Strike.RequestReset) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun hintOf(state: InstrumentState): StringResource = when {
    state.auto.isRunning -> Res.string.instrument_hint_auto
    state.isGoalReached -> Res.string.instrument_hint_done
    state.goal > InstrumentViewModel.MAX_DOTS -> Res.string.instrument_hint_large_goal
    else -> Res.string.instrument_hint
}

private fun titleOf(instrument: InstrumentValue): StringResource = when (instrument) {
    InstrumentValue.MO -> Res.string.instrument_title_mo
    InstrumentValue.BELL -> Res.string.instrument_title_bell
    InstrumentValue.KHANH -> Res.string.instrument_title_khanh
}

private fun tabName(instrument: InstrumentValue): StringResource = when (instrument) {
    InstrumentValue.MO -> Res.string.instrument_tab_mo
    InstrumentValue.BELL -> Res.string.instrument_tab_bell
    InstrumentValue.KHANH -> Res.string.instrument_tab_khanh
}

private fun instrumentIcon(instrument: InstrumentValue) = when (instrument) {
    InstrumentValue.MO -> DesignRes.drawable.ic_hd_mo
    InstrumentValue.BELL -> DesignRes.drawable.ic_hd_bell
    InstrumentValue.KHANH -> DesignRes.drawable.ic_hd_khanh
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun InstrumentContentPreview() {
    Theme(isDark = false) {
        InstrumentContent(state = InstrumentState(todayCount = 54, allTimeCount = 12480), onIntent = {}, onStrike = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun InstrumentContentAutoPreview() {
    Theme(isDark = true) {
        InstrumentContent(
            state = InstrumentState(todayCount = 72, allTimeCount = 12498, auto = InstrumentState().auto.copy(isRunning = true)),
            onIntent = {},
            onStrike = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 1300, fontScale = 2f)
@Composable
private fun InstrumentContentGoalPreview() {
    Theme(isDark = false) {
        InstrumentContent(state = InstrumentState(todayCount = 108, allTimeCount = 12534, isGoalReached = true), onIntent = {}, onStrike = {})
    }
}
