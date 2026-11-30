package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F08, 6.1)
@Composable
fun ReaderScreen(
    backStack: NavBackStack<NavKey>,
    contentType: String,
    contentId: String,
) {
    TemporaryScreen(
        destination = AppDestination.ReaderDestination(contentType, contentId),
        onNavigateBack = { backStack.navigateBack() },
    )
}
