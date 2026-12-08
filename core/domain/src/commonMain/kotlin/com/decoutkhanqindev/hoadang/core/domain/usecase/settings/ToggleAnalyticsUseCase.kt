package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository

class ToggleAnalyticsUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
) {
    suspend operator fun invoke(isEnabled: Boolean): Result<Unit> = suspendRunCatching {
        appShellSettingsRepository.changeAnalyticsEnabled(isEnabled)
    }
}
