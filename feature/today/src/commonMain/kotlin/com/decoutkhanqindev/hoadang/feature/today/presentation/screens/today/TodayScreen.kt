package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen

// TODO: replace with the real screen (F01, 2.1)
@Composable
fun TodayScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.TodayDestination,
        links = listOf(
            AppDestination.DayDetailDestination("2026-12-16"),
            AppDestination.SettingsDestination,
        ),
        onOpen = { backStack.add(it) },
    )
}
