package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F04, 4.11)
@Composable
fun PortraitCropScreen(
    backStack: NavBackStack<NavKey>,
    sourcePath: String,
    deceasedId: Long?,
) {
    TemporaryScreen(
        destination = AppDestination.PortraitCropDestination(sourcePath, deceasedId),
        onNavigateBack = { backStack.navigateBack() },
    )
}
