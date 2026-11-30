package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.TemporaryScreen

// TODO: replace with the real screen (F09, 7.1)
@Composable
fun PracticeScreen(
    backStack: NavBackStack<NavKey>,
) {
    TemporaryScreen(
        destination = AppDestination.PracticeDestination,
        links = listOf(
            AppDestination.InstrumentDestination,
            AppDestination.MalaDestination,
            AppDestination.SutrasDestination,
            AppDestination.MeditationSetupDestination,
            AppDestination.MindfulnessBellDestination,
            AppDestination.ReaderDestination("sutra", "kinh_a_di_da"),
        ),
        onOpen = { backStack.add(it) },
    )
}
