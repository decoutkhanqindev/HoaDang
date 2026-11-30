package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen
import com.decoutkhanqindev.hoadang.core.ui.navigateBack

// TODO: replace with the real screen (F07, 5.7)
@Composable
fun PrayerCategoryScreen(
    backStack: NavBackStack<NavKey>,
    categoryId: String,
) {
    TemporaryScreen(
        destination = AppDestination.PrayerCategoryDestination(categoryId),
        onNavigateBack = { backStack.navigateBack() },
        links = listOf(
            AppDestination.PrayerDestination("van_khan_mung1"),
        ),
        onOpen = { backStack.add(it) },
    )
}
