package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F12, 10.8)
@Composable
fun ContentInfoScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.ContentInfoDestination,
        onNavigateBack = { backStack.navigateBack() },
    )
}
