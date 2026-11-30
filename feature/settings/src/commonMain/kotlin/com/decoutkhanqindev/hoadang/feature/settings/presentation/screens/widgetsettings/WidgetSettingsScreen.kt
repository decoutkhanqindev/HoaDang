package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F03, 11.1)
@Composable
fun WidgetSettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.WidgetSettingsDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
