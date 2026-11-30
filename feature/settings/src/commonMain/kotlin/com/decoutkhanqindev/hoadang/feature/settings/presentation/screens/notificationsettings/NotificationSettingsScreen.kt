package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F05, 10.3)
@Composable
fun NotificationSettingsScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.NotificationSettingsDestination,
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.FestivalRemindersDestination,
        ),
        onOpen = { backStack.add(it) },
    )
}
