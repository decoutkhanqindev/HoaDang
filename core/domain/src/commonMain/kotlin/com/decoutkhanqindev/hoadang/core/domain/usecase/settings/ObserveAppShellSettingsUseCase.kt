package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.model.AppShellSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.AppShellSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveAppShellSettingsUseCase(
    private val appShellSettingsRepository: AppShellSettingsRepository,
) {
    operator fun invoke(): Flow<AppShellSettings> = appShellSettingsRepository.observeAppShellSettings()
}
