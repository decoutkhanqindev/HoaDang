package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F12, 10.5)
@Composable
fun DevoteeInfoScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.DevoteeInfoDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
