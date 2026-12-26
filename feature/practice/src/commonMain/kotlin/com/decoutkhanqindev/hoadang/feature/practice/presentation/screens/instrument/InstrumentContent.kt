package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.count
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppConfirmSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSeal
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSlider
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.lineBox
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentGoalSheet
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentMotion
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentRing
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
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_bell
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_bell_large_goal
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_khanh
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_hint_khanh_large_goal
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
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_counter_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pause
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_high
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_slash
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_target

@Composable
fun InstrumentContent(
    state: InstrumentState,
    onIntent: (InstrumentIntent) -> Unit,
    motion: InstrumentMotion,
    onStrike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val scrollState = rememberScrollState()
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, top = 61.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText(
                    text = count(state.todayCount),
                    color = { c.primaryDeep },
                    style = Number80.withHalo(),
                    modifier = Modifier
                        .alignByBaseline()
                        .lineBox(Number80.lineHeight),
                )
                BasicText(
                    text = stringResource(Res.string.instrument_goal_suffix, count(state.goal)),
                    color = { c.textMuted },
                    style = BodyXLargeBold.withHalo(),
                    modifier = Modifier.alignByBaseline(),
                )
            }
            BasicText(
                text = stringResource(Res.string.instrument_all_time, count(state.allTimeCount)),
                color = { c.textMuted },
                style = BodySmallMedium.withHalo().copy(textAlign = TextAlign.Center),
                modifier = Modifier.offset(y = (-3).dp),
            )
            InstrumentRing(
                state = state,
                label = stringResource(titleOf(state.instrument)),
                motion = motion,
                onStrike = onStrike,
                modifier = Modifier.padding(top = 11.dp),
            )
            BasicText(
                text = stringResource(hintOf(state)),
                color = { c.textMuted },
                style = BodySmallMedium.withHalo().copy(textAlign = TextAlign.Center),
                modifier = Modifier.padding(top = 8.dp),
            )
            AppSegmentedTabs(
                options = InstrumentValue.entries.map { stringResource(tabName(it)) },
                selectedIndex = state.instrument.ordinal,
                onSelect = { onIntent(InstrumentIntent.Strike.SelectInstrument(InstrumentValue.entries[it])) },
                modifier = Modifier.padding(top = 21.dp, bottom = 30.dp),
            )
            if (state.isGoalReached) {
                GoalCard(state = state, onIntent = onIntent)
            }
            if (state.auto.isRunning) {
                AutoCard(
                    tempo = state.auto.tempo,
                    onIntent = onIntent,
                    modifier = Modifier.padding(top = if (state.isGoalReached) 10.dp else 0.dp),
                )
            }
            if (!state.isGoalReached && !state.auto.isRunning) {
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AppSecondaryButton(
                        text = stringResource(Res.string.instrument_auto),
                        onClick = { onIntent(InstrumentIntent.Auto.StartAuto) },
                        icon = DesignRes.drawable.ic_play,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    AppSecondaryButton(
                        text = stringResource(Res.string.instrument_reset),
                        onClick = { onIntent(InstrumentIntent.Strike.RequestReset) },
                        icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                        color = c.textMuted,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
        AppTopBar(
            title = stringResource(titleOf(state.instrument)),
            onNavigateBack = { onIntent(InstrumentIntent.NavigateBack) },
            isScrolled = isScrolled,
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
private fun AutoCard(
    tempo: Int,
    onIntent: (InstrumentIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppGlass(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(start = 15.dp, top = 12.dp, end = 15.dp, bottom = 10.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(text = stringResource(Res.string.instrument_auto_tempo_label), color = { c.goldText }, style = Eyebrow)
                    BasicText(text = stringResource(Res.string.instrument_auto_tempo, tempo), color = { c.primaryDeep }, style = BodySmallBold)
                }
                AppSlider(
                    value = tempo,
                    valueRange = InstrumentViewModel.MIN_TEMPO..InstrumentViewModel.MAX_TEMPO,
                    onValueChange = { onIntent(InstrumentIntent.Auto.ChangeTempo(it)) },
                    contentDescription = stringResource(Res.string.instrument_auto_tempo_label),
                    modifier = Modifier.padding(vertical = 10.dp),
                    step = InstrumentViewModel.TEMPO_STEP,
                    ticks = 5,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    BasicText(text = stringResource(Res.string.instrument_auto_slow), color = { c.textMuted }, style = LabelMedium)
                    BasicText(text = stringResource(Res.string.instrument_auto_fast), color = { c.textMuted }, style = LabelMedium)
                }
            }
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

@Composable
private fun GoalCard(
    state: InstrumentState,
    onIntent: (InstrumentIntent) -> Unit,
) {
    val c = LocalAppColors.current
    val checkIcon = painterResource(DesignRes.drawable.ic_check)

    AppGlass(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSeal(size = 44.dp) {
                    Spacer(modifier = Modifier.size(20.dp).drawIcon(checkIcon) { c.accentRedDeep })
                }
                Column {
                    BasicText(text = stringResource(Res.string.instrument_goal_reached, count(state.goal)), color = { c.textPrimary }, style = TitleLarge)
                    BasicText(text = stringResource(Res.string.instrument_all_time, count(state.allTimeCount)), color = { c.textMuted }, style = BodySmall)
                }
            }
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppPrimaryButton(
                    text = stringResource(Res.string.instrument_continue),
                    onClick = { onIntent(InstrumentIntent.Strike.ContinueAfterGoal) },
                    height = 46.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                AppSecondaryButton(
                    text = stringResource(Res.string.instrument_reset),
                    onClick = { onIntent(InstrumentIntent.Strike.RequestReset) },
                    icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                    color = c.textMuted,
                    height = 46.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

private fun hintOf(state: InstrumentState): StringResource = when {
    state.auto.isRunning -> Res.string.instrument_hint_auto
    state.isGoalReached -> Res.string.instrument_hint_done
    state.goal > InstrumentViewModel.MAX_DOTS -> when (state.instrument) {
        InstrumentValue.MO -> Res.string.instrument_hint_large_goal
        InstrumentValue.BELL -> Res.string.instrument_hint_bell_large_goal
        InstrumentValue.KHANH -> Res.string.instrument_hint_khanh_large_goal
    }
    else -> when (state.instrument) {
        InstrumentValue.MO -> Res.string.instrument_hint
        InstrumentValue.BELL -> Res.string.instrument_hint_bell
        InstrumentValue.KHANH -> Res.string.instrument_hint_khanh
    }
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

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun InstrumentContentPreview() {
    Theme {
        InstrumentContent(state = InstrumentState(todayCount = 54, allTimeCount = 12480), onIntent = {}, motion = InstrumentMotion(), onStrike = {})
    }
}

@Preview(widthDp = 360, heightDp = 1300, fontScale = 2f)
@Composable
private fun InstrumentContentGoalPreview() {
    Theme {
        InstrumentContent(state = InstrumentState(todayCount = 108, allTimeCount = 12534, isGoalReached = true), onIntent = {}, motion = InstrumentMotion(), onStrike = {})
    }
}
