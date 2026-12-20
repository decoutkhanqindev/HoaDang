package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsIntent
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotificationSettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<NotificationSettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val permissionManager = koinInject<PermissionManager>()
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    NotificationSettingsEffect.RequestNotificationPermission -> launch {
                        val status = permissionManager.requestNotification()
                        viewModel.onIntent(
                            NotificationSettingsIntent.NotificationPermissionResult(isGranted = status == PermissionStatus.GRANTED),
                        )
                    }
                    NotificationSettingsEffect.OpenNotificationSettings -> systemSettingsManager.openNotificationSettings()
                    is NotificationSettingsEffect.ShowMessage -> launch {
                        val label = effect.actionLabel?.let { getString(it) }
                        if (toastState.show(getString(effect.message), label) && label != null) {
                            viewModel.onIntent(NotificationSettingsIntent.OpenNotificationSettings)
                        }
                    }
                    NotificationSettingsEffect.NavigateToFestivalReminders ->
                        backStack.navigateTo(AppDestination.FestivalRemindersDestination)
                    NotificationSettingsEffect.NavigateToMindfulnessBell -> backStack.navigateTo(AppDestination.MindfulnessBellDestination)
                    NotificationSettingsEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Notification settings effect failed" } },
        )
    }

    NotificationSettingsContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
