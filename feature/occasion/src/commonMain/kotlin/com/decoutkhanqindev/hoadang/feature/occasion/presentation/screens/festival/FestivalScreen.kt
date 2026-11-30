package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F06, 5.2)
@Composable
fun FestivalScreen(
    backStack: NavBackStack<NavKey>,
    occasionId: String,
) {
    TemporaryScreen(
        destination = AppDestination.FestivalDestination(occasionId),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.PrayerDestination("van_khan_giao_thua", source = "festival"),
        ),
        onOpen = { backStack.add(it) },
    )
}
