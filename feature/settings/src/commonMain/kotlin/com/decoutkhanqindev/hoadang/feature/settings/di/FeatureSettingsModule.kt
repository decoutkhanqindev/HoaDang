package com.decoutkhanqindev.hoadang.feature.settings.di

import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.DisplaySettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.SettingsViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureSettingsModule = module {
    viewModel {
        SettingsViewModel(
            observeDisplaySettingsUseCase = get(),
            observeAppShellSettingsUseCase = get(),
            observeReminderSettingsUseCase = get(),
            observeMindfulnessSettingsUseCase = get(),
            observeDevoteeInfoUseCase = get(),
            getContentInfoUseCase = get(),
            toggleAnalyticsUseCase = get(),
            permissionManager = get(),
            widgetManager = getOrNull(),
            appInfoManager = get(),
        )
    }
    viewModel {
        DisplaySettingsViewModel(
            observeDisplaySettingsUseCase = get(),
            saveDisplaySettingsUseCase = get(),
            observeReaderSettingsUseCase = get(),
            saveReaderSettingsUseCase = get(),
            getCalendarDayUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        NotificationSettingsViewModel(
            observeReminderSettingsUseCase = get(),
            saveReminderSettingsUseCase = get(),
            observeMindfulnessSettingsUseCase = get(),
            saveMindfulnessSettingsUseCase = get(),
            getReminderOccasionsUseCase = get(),
            permissionManager = get(),
        )
    }
}
