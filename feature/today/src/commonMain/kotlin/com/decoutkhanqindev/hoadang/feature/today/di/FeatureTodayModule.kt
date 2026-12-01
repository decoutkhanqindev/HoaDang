package com.decoutkhanqindev.hoadang.feature.today.di

import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureTodayModule = module {
    viewModel {
        TodayViewModel(
            getCalendarDayUseCase = get(),
            observeUpcomingUseCase = get(),
            observeDayItemsUseCase = get(),
            observeMonthGridUseCase = get(),
            getLunarMonthGridUseCase = get(),
            observeAppShellSettingsUseCase = get(),
            hideReminderCardUseCase = get(),
            observeReminderSettingsUseCase = get(),
            permissionManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (dateIso: String) ->
        DayDetailViewModel(
            dateIso = dateIso,
            getCalendarDayUseCase = get(),
            getMoonDayPrayerUseCase = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
