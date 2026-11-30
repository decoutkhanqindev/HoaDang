package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F04, 4.4)
@Composable
fun DeceasedFormScreen(
    backStack: NavBackStack<NavKey>,
    deceasedId: Long?,
    lunarDay: Int?,
    lunarMonth: Int?,
    lunarYear: Int?,
    isLeapMonth: Boolean,
) {
    TemporaryScreen(
        destination = AppDestination.DeceasedFormDestination(deceasedId, lunarDay, lunarMonth, lunarYear, isLeapMonth),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.PortraitCropDestination("portraits/tmp/source.jpg"),
        ),
        onOpen = { backStack.add(it) },
    )
}
