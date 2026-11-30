package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F11, 9.4)
@Composable
fun MeditationPrepareScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.MeditationPrepareDestination,
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.MeditationDestination,
        ),
        onOpen = { backStack.add(it) },
    )
}
