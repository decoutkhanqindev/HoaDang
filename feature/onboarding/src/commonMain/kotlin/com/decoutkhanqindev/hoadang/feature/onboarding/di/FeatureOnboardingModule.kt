package com.decoutkhanqindev.hoadang.feature.onboarding.di

import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val featureOnboardingModule = module {
    viewModelOf(::SplashViewModel)
    viewModel {
        OnboardingViewModel(
            observeDisplaySettingsUseCase = get(),
            saveDisplaySettingsUseCase = get(),
            getCalendarDayUseCase = get(),
            observeUpcomingUseCase = get(),
            observeReminderSettingsUseCase = get(),
            rescheduleRemindersUseCase = get(),
            completeOnboardingUseCase = get(),
            buildWidgetSnapshotUseCase = get(),
            permissionManager = get(),
            analytics = get(),
            appInfoManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
