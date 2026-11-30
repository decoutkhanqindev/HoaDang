package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashTarget
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SplashScreen(
    backStack: NavBackStack<NavKey>,
    mainStack: List<AppDestination>,
) {
    val viewModel = koinViewModel<SplashViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val target = state.target

    SideEffect(target) {
        when (target) {
            SplashTarget.ONBOARDING -> backStack.replaceWith(listOf(AppDestination.OnboardingDestination))
            SplashTarget.MAIN -> backStack.replaceWith(mainStack)
            SplashTarget.MEDITATION -> backStack.replaceWith(
                listOf(AppDestination.MainDestination(MainTabValue.PRACTICE.name), AppDestination.MeditationDestination)
            )
            null -> Unit
        }
    }

    SplashContent()
}

private fun NavBackStack<NavKey>.replaceWith(destinations: List<NavKey>) {
    navigateTo(destinations.first(), preserveState = false)
    destinations.drop(1).forEach(::add)
}
