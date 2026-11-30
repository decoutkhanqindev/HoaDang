package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F05, 10.4)
@Composable
fun FestivalRemindersScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.FestivalRemindersDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
