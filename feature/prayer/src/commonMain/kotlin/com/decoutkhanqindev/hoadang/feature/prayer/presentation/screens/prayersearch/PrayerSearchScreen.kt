package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F07, 5.5)
@Composable
fun PrayerSearchScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.PrayerSearchDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
