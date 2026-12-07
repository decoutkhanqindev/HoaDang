package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.state.ExactAlarmEffect
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExactAlarmScreen(
    backStack: NavBackStack<NavKey>,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<ExactAlarmViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val systemSettingsManager = koinInject<SystemSettingsManager>()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    ExactAlarmEffect.OpenExactAlarmSettings -> systemSettingsManager.openExactAlarmSettings()
                    is ExactAlarmEffect.ShowMessage -> onMessage(getString(effect.message))
                    ExactAlarmEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Exact alarm effect failed" } },
        )
    }

    ExactAlarmContent(state = state, onIntent = viewModel::onIntent)
}
