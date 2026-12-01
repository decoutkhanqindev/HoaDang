package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.model.LaunchState
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveLaunchStateUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
    private val meditationSettingsRepository: MeditationSettingsRepository,
) {
    operator fun invoke(): Flow<LaunchState> = combine(
        appShellSettingsRepository.observeAppShellSettings(),
        meditationSettingsRepository.observeHasActiveSession(),
    ) { appShell, hasActiveSession ->
        LaunchState(
            isOnboardingDone = appShell.isOnboardingDone,
            hasActiveMeditation = hasActiveSession,
        )
    }
}
