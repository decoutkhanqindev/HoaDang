package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F02, 3.7)
@Composable
fun HolidaysScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.HolidaysDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
