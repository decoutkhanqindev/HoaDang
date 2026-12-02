package com.decoutkhanqindev.hoadang.feature.calendar.di

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureCalendarModule = module {
    viewModel {
        CalendarViewModel(
            observeMonthGridUseCase = get(),
            getCalendarDayUseCase = get(),
            observeDayItemsUseCase = get(),
            observeDayAnniversariesUseCase = get(),
            observeUpcomingUseCase = get(),
            observeAnniversariesUseCase = get(),
            portraitManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
