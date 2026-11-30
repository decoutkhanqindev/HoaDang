package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F10, 8.3)
@Composable
fun SutraScreen(
    backStack: NavBackStack<NavKey>,
    sutraId: String,
) {
    TemporaryScreen(
        destination = AppDestination.SutraDestination(sutraId),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.ReaderDestination("sutra", sutraId),
        ),
        onOpen = { backStack.add(it) },
    )
}
