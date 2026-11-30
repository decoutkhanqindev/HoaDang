package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen

// TODO: replace with the real screen (F02, 3.1)
@Composable
fun CalendarScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    TemporaryScreen(
        destination = AppDestination.CalendarDestination,
        links = listOf(
            AppDestination.DateConverterDestination(),
            AppDestination.HolidaysDestination,
            MainTabValue.MEMORIALS.destination,
        ),
        onOpen = { destination ->
            val tab = MainTabValue.entries.firstOrNull { it.destination == destination }
            if (tab != null) onSelectTab(tab) else backStack.add(destination)
        },
    )
}
