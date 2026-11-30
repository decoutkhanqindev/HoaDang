package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F10, 8.2)
@Composable
fun SutraListScreen(
    backStack: NavBackStack<NavKey>,
    categoryId: String,
) {
    TemporaryScreen(
        destination = AppDestination.SutraListDestination(categoryId),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.SutraDestination("kinh_a_di_da"),
        ),
        onOpen = { backStack.add(it) },
    )
}
