package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F11, 9.8)
@Composable
fun MeditationDoneScreen(
    backStack: NavBackStack<NavKey>,
    actualMinutes: Int,
) {
    TemporaryScreen(
        destination = AppDestination.MeditationDoneDestination(actualMinutes),
        onNavigateBack = { backStack.navigateBack() },
    )
}
