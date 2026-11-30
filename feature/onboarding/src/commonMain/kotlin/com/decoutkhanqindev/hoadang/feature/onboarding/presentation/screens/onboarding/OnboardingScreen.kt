package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import org.koin.compose.koinInject

// TODO: replace with OnboardingNavDisplay and the five steps (P6-3 step 2)
@Composable
fun OnboardingScreen(backStack: NavBackStack<NavKey>) {
    val dataStoreManager: DataStoreManager = koinInject()

    TemporaryScreen(
        destination = AppDestination.OnboardingDestination,
        links = listOf(AppDestination.MainDestination()),
        onOpen = { destination ->
            dataStoreManager.updateAppShell { it.copy(isOnboardingDone = true) }
            backStack.navigateTo(destination, preserveState = false)
        },
    )
}
