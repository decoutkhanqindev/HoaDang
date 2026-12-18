package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.replaceLast
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareEffect
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MeditationPrepareScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<MeditationPrepareViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemBarsManager = koinInject<SystemBarsManager>()

    LifecycleResumeEffect(systemBarsManager) {
        systemBarsManager.setDarkBackground(tag, isDark = true)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    MeditationPrepareEffect.NavigateToMeditation -> backStack.replaceLast(AppDestination.MeditationDestination)
                    MeditationPrepareEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Meditation prepare effect failed" } },
        )
    }

    MeditationPrepareContent(state = state, onIntent = viewModel::onIntent)
}
