package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F12, 10.2)
@Composable
fun DisplaySettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.DisplaySettingsDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
