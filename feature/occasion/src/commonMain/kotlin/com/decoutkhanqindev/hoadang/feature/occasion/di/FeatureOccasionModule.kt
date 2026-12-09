package com.decoutkhanqindev.hoadang.feature.occasion.di

import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.FestivalViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.FestivalRemindersViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.FestivalsViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureOccasionModule = module {
    viewModel {
        FestivalsViewModel(
            observeOccasionsUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (occasionId: String) ->
        FestivalViewModel(
            occasionId = occasionId,
            observeOccasionsUseCase = get(),
            observeOfferingChecklistUseCase = get(),
            toggleOfferingItemUseCase = get(),
            observeCustomOfferingsUseCase = get(),
            addCustomOfferingUseCase = get(),
            removeCustomOfferingUseCase = get(),
            getPrayersByIdsUseCase = get(),
            observeReminderSettingsUseCase = get(),
            toggleOccasionReminderUseCase = get(),
            permissionManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        FestivalRemindersViewModel(
            observeReminderSettingsUseCase = get(),
            saveReminderSettingsUseCase = get(),
            toggleOccasionReminderUseCase = get(),
            getReminderOccasionsUseCase = get(),
        )
    }
}
