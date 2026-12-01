package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository

class CompleteOnboardingUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
) {
    suspend operator fun invoke(): Result<Unit> = suspendRunCatching {
        appShellSettingsRepository.completeOnboarding()
    }
}
