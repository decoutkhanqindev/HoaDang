package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F04, 4.8)
@Composable
fun EventFormScreen(
    backStack: NavBackStack<NavKey>,
    eventId: Long?,
    dateIso: String?,
) {
    TemporaryScreen(
        destination = AppDestination.EventFormDestination(eventId, dateIso),
        onNavigateBack = { backStack.navigateBack() },
    )
}
