package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HolidaysScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<HolidaysViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is HolidaysEffect.NavigateToFestival -> backStack.navigateTo(AppDestination.FestivalDestination(effect.occasionId))
                    HolidaysEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Holidays effect failed" } },
        )
    }

    HolidaysContent(state = state, onIntent = viewModel::onIntent)
}
