package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsIntent
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is SettingsEffect.ShowMessage -> launch {
                        toastState.show(getString(effect.message))
                    }
                    SettingsEffect.NavigateToDisplaySettings -> backStack.add(AppDestination.DisplaySettingsDestination)
                    SettingsEffect.NavigateToNotificationSettings ->
                        backStack.add(AppDestination.NotificationSettingsDestination)
                    SettingsEffect.NavigateToWidgetSettings -> backStack.add(AppDestination.WidgetSettingsDestination)
                    SettingsEffect.NavigateToDevoteeInfo -> backStack.add(AppDestination.DevoteeInfoDestination)
                    SettingsEffect.NavigateToBackup -> backStack.add(AppDestination.BackupDestination)
                    SettingsEffect.NavigateToContentInfo -> backStack.add(AppDestination.ContentInfoDestination)
                    SettingsEffect.NavigateToAbout -> backStack.add(AppDestination.AboutDestination)
                    SettingsEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Settings effect failed" } },
        )
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(SettingsIntent.SettingsShown)
        onPauseOrDispose {}
    }

    SettingsContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
