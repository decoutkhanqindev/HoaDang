package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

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
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailEffect
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DayDetailScreen(
    backStack: NavBackStack<NavKey>,
    dateIso: String,
) {
    val viewModel = koinViewModel<DayDetailViewModel> { parametersOf(dateIso) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    DayDetailEffect.NavigateBack -> backStack.navigateBack()
                    is DayDetailEffect.NavigateToPrayer -> backStack.add(
                        AppDestination.PrayerDestination(prayerId = effect.prayerId, dateIso = effect.dateIso, source = "detail"),
                    )
                    is DayDetailEffect.NavigateToEventForm ->
                        backStack.add(AppDestination.EventFormDestination(dateIso = effect.dateIso))
                }
            },
            catch = { e -> log(tag).e(e) { "Day detail effect failed" } },
        )
    }

    DayDetailContent(state = state, onIntent = viewModel::onIntent)
}
