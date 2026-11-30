package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F07, 5.8)
@Composable
fun PrayerScreen(
    backStack: NavBackStack<NavKey>,
    prayerId: String,
    dateIso: String?,
    deceasedId: Long?,
    source: String,
) {
    TemporaryScreen(
        destination = AppDestination.PrayerDestination(prayerId, dateIso, deceasedId, source),
        onNavigateBack = { backStack.navigateBack() },
    )
}
