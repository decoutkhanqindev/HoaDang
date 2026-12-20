package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingEffect
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingState
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreen(
    backStack: NavBackStack<NavKey>,
    stepBackStack: NavBackStack<NavKey>,
    steps: @Composable (state: State<OnboardingState>, onIntent: (OnboardingIntent) -> Unit) -> Unit,
) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state = viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val permissionManager = koinInject<PermissionManager>()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is OnboardingEffect.NavigateToStep -> {
                        val currentTop = stepBackStack.lastOrNull()
                        val expectedTop = OnboardingStepValue.entries.getOrNull(effect.step.ordinal - 1)?.destination
                        if (currentTop == expectedTop) {
                            stepBackStack.navigateTo(effect.step.destination)
                        }
                    }
                    OnboardingEffect.NavigateToToday -> backStack.navigateTo(AppDestination.MainDestination(), preserveState = false)
                    OnboardingEffect.RequestNotificationPermission -> launch {
                        val status = permissionManager.requestNotification()
                        viewModel.onIntent(
                            OnboardingIntent.Reminders.NotificationPermissionResult(isGranted = status == PermissionStatus.GRANTED),
                        )
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Onboarding effect failed" } },
        )
    }

    steps(state, viewModel::onIntent)
}
