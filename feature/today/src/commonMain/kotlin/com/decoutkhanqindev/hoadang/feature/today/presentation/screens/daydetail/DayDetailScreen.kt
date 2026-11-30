package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F01, 2.5)
@Composable
fun DayDetailScreen(
    backStack: NavBackStack<NavKey>,
    dateIso: String,
) {
    TemporaryScreen(
        destination = AppDestination.DayDetailDestination(dateIso),
        onNavigateBack = { backStack.navigateBack() },
    )
}
