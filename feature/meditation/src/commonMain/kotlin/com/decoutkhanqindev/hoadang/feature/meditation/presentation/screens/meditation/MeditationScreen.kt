package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F11, 9.5)
@Composable
fun MeditationScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.MeditationDestination,
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.MeditationDoneDestination(20),
        ),
        onOpen = { backStack.add(it) },
    )
}
