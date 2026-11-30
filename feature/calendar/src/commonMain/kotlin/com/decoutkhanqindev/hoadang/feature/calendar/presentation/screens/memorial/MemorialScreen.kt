package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F04, 4.7)
@Composable
fun MemorialScreen(
    backStack: NavBackStack<NavKey>,
    deceasedId: Long,
) {
    TemporaryScreen(
        destination = AppDestination.MemorialDestination(deceasedId),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.PrayerDestination("van_khan_gio_thuong", deceasedId = deceasedId, source = "memorial"),
            AppDestination.DeceasedFormDestination(deceasedId),
        ),
        onOpen = { backStack.add(it) },
    )
}
