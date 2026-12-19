package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DisplaySettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<DisplaySettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is DisplaySettingsEffect.ShowMessage -> launch {
                        toastState.show(getString(effect.message))
                    }
                    DisplaySettingsEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Display settings effect failed" } },
        )
    }

    DisplaySettingsContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
