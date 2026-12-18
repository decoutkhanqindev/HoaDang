package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneIntent
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MeditationDoneScreen(
    actualMinutes: Int,
    onNavigateToPractice: () -> Unit,
) {
    val viewModel = koinViewModel<MeditationDoneViewModel> { parametersOf(actualMinutes) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemBarsManager = koinInject<SystemBarsManager>()

    LifecycleResumeEffect(systemBarsManager) {
        systemBarsManager.setDarkBackground(tag, isDark = true)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = { viewModel.onIntent(MeditationDoneIntent.NavigateToPractice) },
    )

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    MeditationDoneEffect.NavigateToPractice -> onNavigateToPractice()
                }
            },
            catch = { e -> log(tag).e(e) { "Meditation done effect failed" } },
        )
    }

    MeditationDoneContent(state = state, onIntent = viewModel::onIntent)
}
