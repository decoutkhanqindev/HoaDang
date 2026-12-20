package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MeditationSetupScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<MeditationSetupViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    MeditationSetupEffect.NavigateToPrepare -> backStack.navigateTo(AppDestination.MeditationPrepareDestination)
                    MeditationSetupEffect.NavigateToMeditation -> backStack.navigateTo(AppDestination.MeditationDestination)
                    MeditationSetupEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Meditation setup effect failed" } },
        )
    }

    MeditationSetupContent(state = state, onIntent = viewModel::onIntent)
}
