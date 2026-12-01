package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.CompleteOnboardingUseCase
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

// TODO: replace with OnboardingNavDisplay and the five steps (P6-3 step 2)
@Composable
fun OnboardingScreen(backStack: NavBackStack<NavKey>) {
    val completeOnboardingUseCase: CompleteOnboardingUseCase = koinInject()
    val scope = rememberCoroutineScope()

    TemporaryScreen(
        destination = AppDestination.OnboardingDestination,
        links = listOf(AppDestination.MainDestination()),
        onOpen = { destination ->
            scope.launch { completeOnboardingUseCase() }
            backStack.navigateTo(destination, preserveState = false)
        },
    )
}
