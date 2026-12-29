package com.decoutkhanqindev.hoadang.feature.meditation.di

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.ExactAlarmViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.MeditationViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.MeditationDoneViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.MeditationPrepareViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureMeditationModule = module {
    viewModel {
        MeditationSetupViewModel(
            observeMeditationSettingsUseCase = get(),
            saveMeditationSettingsUseCase = get(),
            soundManager = get(),
        )
    }
    viewModel { MeditationPrepareViewModel(clock = get()) }
    viewModel {
        MeditationViewModel(
            observeMeditationSettingsUseCase = get(),
            getActiveMeditationUseCase = get(),
            saveActiveMeditationUseCase = get(),
            finishMeditationUseCase = get(),
            bellManager = get(),
            soundManager = get(),
            analytics = get(),
            clock = get(),
        )
    }
    viewModel { (actualMinutes: Int) ->
        MeditationDoneViewModel(
            actualMinutes = actualMinutes,
            observeTodayPracticeUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        MindfulnessBellViewModel(
            observeMindfulnessSettingsUseCase = get(),
            saveMindfulnessSettingsUseCase = get(),
            planBellsUseCase = get(),
            permissionManager = get(),
            bellManager = get(),
            soundManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        ExactAlarmViewModel(
            planBellsUseCase = get(),
            bellManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
