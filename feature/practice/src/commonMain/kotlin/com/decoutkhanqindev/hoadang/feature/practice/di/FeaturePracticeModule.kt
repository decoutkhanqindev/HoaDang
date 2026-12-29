package com.decoutkhanqindev.hoadang.feature.practice.di

import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.MalaViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.PracticeViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featurePracticeModule = module {
    viewModel {
        PracticeViewModel(
            observePracticeSettingsUseCase = get(),
            observeTodayPracticeUseCase = get(),
            observeInProgressUseCase = get(),
            observeMindfulnessSettingsUseCase = get(),
            getSutraCategoriesUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        InstrumentViewModel(
            observePracticeSettingsUseCase = get(),
            saveInstrumentSettingsUseCase = get(),
            saveStrikeCountUseCase = get(),
            recordPracticeSessionUseCase = get(),
            soundManager = get(),
            screenAwakeManager = get(),
            appInfoManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        MalaViewModel(
            observePracticeSettingsUseCase = get(),
            observeTodayPracticeUseCase = get(),
            getChantPhrasesUseCase = get(),
            saveMalaSettingsUseCase = get(),
            saveMalaProgressUseCase = get(),
            recordPracticeSessionUseCase = get(),
            screenAwakeManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
