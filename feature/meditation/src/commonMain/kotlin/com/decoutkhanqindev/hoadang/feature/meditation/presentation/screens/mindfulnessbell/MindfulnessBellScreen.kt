package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell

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
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellIntent
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MindfulnessBellScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<MindfulnessBellViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val permissionManager = koinInject<PermissionManager>()
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    MindfulnessBellEffect.RequestNotificationPermission -> launch {
                        val status = permissionManager.requestNotification()
                        viewModel.onIntent(MindfulnessBellIntent.NotificationPermissionResult(isGranted = status == PermissionStatus.GRANTED))
                    }
                    MindfulnessBellEffect.OpenNotificationSettings -> systemSettingsManager.openNotificationSettings()
                    is MindfulnessBellEffect.ShowMessage -> launch {
                        val label = effect.actionLabel?.let { getString(it) }
                        if (toastState.show(getString(effect.message), label) && label != null) {
                            viewModel.onIntent(MindfulnessBellIntent.OpenNotificationSettings)
                        }
                    }
                    MindfulnessBellEffect.NavigateToExactAlarm -> backStack.navigateTo(AppDestination.ExactAlarmDestination)
                    MindfulnessBellEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Mindfulness bell effect failed" } },
        )
    }

    MindfulnessBellContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
