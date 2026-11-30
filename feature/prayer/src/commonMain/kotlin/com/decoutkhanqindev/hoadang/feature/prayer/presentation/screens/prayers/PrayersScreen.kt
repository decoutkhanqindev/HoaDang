package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen

// TODO: replace with the real screen (F07, 5.4)
@Composable
fun PrayersScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    TemporaryScreen(
        destination = AppDestination.PrayersDestination,
        links = listOf(
            AppDestination.PrayerSearchDestination,
            AppDestination.PrayerCategoryDestination("hang_thang"),
            MainTabValue.FESTIVALS.destination,
        ),
        onOpen = { destination ->
            val tab = MainTabValue.entries.firstOrNull { it.destination == destination }
            if (tab != null) onSelectTab(tab) else backStack.add(destination)
        },
    )
}
