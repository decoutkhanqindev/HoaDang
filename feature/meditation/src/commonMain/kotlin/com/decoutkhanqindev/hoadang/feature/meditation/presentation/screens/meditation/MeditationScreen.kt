package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.replaceLast
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state.MeditationIntent
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MeditationScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<MeditationViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemBarsManager = koinInject<SystemBarsManager>()

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(isVisible = true))
        onPauseOrDispose { viewModel.onIntent(MeditationIntent.ChangeScreenVisibility(isVisible = false)) }
    }

    LifecycleResumeEffect(systemBarsManager) {
        systemBarsManager.setDarkBackground(tag, isDark = true)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = !state.showEndConfirm,
        onBackCompleted = { viewModel.onIntent(MeditationIntent.ShowEndConfirm) },
    )

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is MeditationEffect.NavigateToDone -> backStack.replaceLast(AppDestination.MeditationDoneDestination(effect.actualMinutes))
                    MeditationEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Meditation effect failed" } },
        )
    }

    MeditationContent(state = state, onIntent = viewModel::onIntent)
}
