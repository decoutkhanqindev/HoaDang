package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.haptic.HapticManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MalaScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<MalaViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val latestState by rememberUpdatedState(state)
    val tag = LocalTag.current
    val soundManager = koinInject<SoundManager>()
    val hapticManager = koinInject<HapticManager>()

    SideEffect(soundManager) {
        soundManager.preload(MalaViewModel.SOUND_IDS)
    }

    LifecycleResumeEffect(viewModel) {
        onPauseOrDispose { viewModel.onIntent(MalaIntent.Session.PauseForBackground) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is MalaEffect.PlayBeadFeedback -> {
                        val settings = latestState.settings
                        if (settings.isBeadHapticEnabled) {
                            hapticManager.perform(
                                when {
                                    effect.isRoundEnd -> HapticToken.CONFIRM
                                    effect.isSwipe -> HapticToken.THRESHOLD
                                    else -> HapticToken.TICK
                                },
                            )
                        }
                        if (settings.isBeadSoundEnabled) soundManager.play(MalaViewModel.BEAD_SOUND, settings.volume)
                        if (effect.isRoundEnd && settings.isRoundBellEnabled) {
                            soundManager.play(MalaViewModel.ROUND_BELL_SOUND, settings.volume)
                        }
                    }
                    MalaEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Mala effect failed" } },
        )
    }

    MalaContent(state = state, onIntent = viewModel::onIntent)
}
