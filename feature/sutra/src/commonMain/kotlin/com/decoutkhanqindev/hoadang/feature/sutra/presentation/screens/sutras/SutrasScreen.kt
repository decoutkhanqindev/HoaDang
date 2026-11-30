package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F10, 8.1)
@Composable
fun SutrasScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.SutrasDestination,
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.SutraListDestination("kinh"),
            AppDestination.SutraSearchDestination,
        ),
        onOpen = { backStack.add(it) },
    )
}
