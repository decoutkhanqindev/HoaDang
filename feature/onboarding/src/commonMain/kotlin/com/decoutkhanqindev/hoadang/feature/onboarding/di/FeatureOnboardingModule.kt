package com.decoutkhanqindev.hoadang.feature.onboarding.di

import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.RescheduleRemindersUseCase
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
            // TODO: use get() once iOS binds ReminderScheduler (M-iOS)
            rescheduleRemindersUseCase = getOrNull<ReminderScheduler>()?.let(::RescheduleRemindersUseCase),
            completeOnboardingUseCase = get(),
            permissionManager = get(),
            analytics = get(),
            appInfoManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
