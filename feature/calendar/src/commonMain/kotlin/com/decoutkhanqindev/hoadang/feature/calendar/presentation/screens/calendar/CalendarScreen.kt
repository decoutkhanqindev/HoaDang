package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarIntent
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CalendarScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    val viewModel = koinViewModel<CalendarViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(CalendarIntent.Month.TickClock)
        onPauseOrDispose {}
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is CalendarEffect.Open.NavigateToDayDetail -> backStack.navigateTo(AppDestination.DayDetailDestination(effect.dateIso))
                    is CalendarEffect.Open.NavigateToMemorial -> backStack.navigateTo(AppDestination.MemorialDestination(effect.deceasedId))
                    is CalendarEffect.Open.NavigateToEventForm -> backStack.navigateTo(AppDestination.EventFormDestination(eventId = effect.eventId))
                    is CalendarEffect.Open.NavigateToFestival -> backStack.navigateTo(AppDestination.FestivalDestination(effect.occasionId))
                    CalendarEffect.Open.NavigateToHolidays -> backStack.navigateTo(AppDestination.HolidaysDestination)
                    CalendarEffect.Open.NavigateToDateConverter -> backStack.navigateTo(AppDestination.DateConverterDestination())
                    CalendarEffect.Open.NavigateToMemorials -> onSelectTab(MainTabValue.MEMORIALS)
                }
            },
            catch = { e -> log(tag).e(e) { "Calendar effect failed" } },
        )
    }

    CalendarContent(state = state, onIntent = viewModel::onIntent)
}
