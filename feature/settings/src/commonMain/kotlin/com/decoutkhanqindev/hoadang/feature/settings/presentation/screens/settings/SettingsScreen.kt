package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F12, 10.1)
@Composable
fun SettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.SettingsDestination,
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.DisplaySettingsDestination,
            AppDestination.NotificationSettingsDestination,
            AppDestination.DevoteeInfoDestination,
            AppDestination.BackupDestination,
            AppDestination.ContentInfoDestination,
            AppDestination.AboutDestination,
            AppDestination.WidgetSettingsDestination,
        ),
        onOpen = { backStack.add(it) },
    )
}
