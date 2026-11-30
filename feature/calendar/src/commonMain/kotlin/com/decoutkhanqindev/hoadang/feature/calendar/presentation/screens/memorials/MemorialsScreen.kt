package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen

// TODO: replace with the real screen (F04, 4.1)
@Composable
fun MemorialsScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    TemporaryScreen(
        destination = AppDestination.MemorialsDestination,
        links = listOf(
            AppDestination.DeceasedFormDestination(),
            AppDestination.EventFormDestination(),
            AppDestination.MemorialDestination(1),
            MainTabValue.CALENDAR.destination,
        ),
        onOpen = { destination ->
            val tab = MainTabValue.entries.firstOrNull { it.destination == destination }
            if (tab != null) onSelectTab(tab) else backStack.add(destination)
        },
    )
}
