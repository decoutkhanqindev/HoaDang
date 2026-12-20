package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentMotion
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InstrumentScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<InstrumentViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val latestState by rememberUpdatedState(state)
    val tag = LocalTag.current
    val soundManager = koinInject<SoundManager>()
    val hapticManager = koinInject<HapticManager>()
    val strikePlayer = remember(soundManager) { StrikePlayer(soundManager) }
    val motion = remember { InstrumentMotion() }
    val motionLevel by rememberUpdatedState(LocalMotionLevel.current)

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(InstrumentIntent.Strike.TickClock)
        onPauseOrDispose { viewModel.onIntent(InstrumentIntent.Auto.PauseForBackground) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    InstrumentEffect.PlayGoalHaptic -> hapticManager.perform(HapticToken.CONFIRM)
                    InstrumentEffect.AutoBeat -> {
                        strikePlayer.play(latestState)
                        motion.strike(latestState.instrument, motionLevel)
                        viewModel.onIntent(InstrumentIntent.Strike.Strike)
                    }
                    is InstrumentEffect.PreviewSound -> soundManager.play(effect.soundId, latestState.sound.volume)
                    InstrumentEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Instrument effect failed" } },
        )
    }

    InstrumentContent(
        state = state,
        onIntent = viewModel::onIntent,
        motion = motion,
        onStrike = {
            strikePlayer.play(state)
            motion.strike(state.instrument, motionLevel)
            hapticManager.perform(HapticToken.TICK)
            viewModel.onIntent(InstrumentIntent.Strike.Strike)
        },
    )
}

