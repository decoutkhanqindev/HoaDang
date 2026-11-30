package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F10, 8.4)
@Composable
fun SutraSearchScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.SutraSearchDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
