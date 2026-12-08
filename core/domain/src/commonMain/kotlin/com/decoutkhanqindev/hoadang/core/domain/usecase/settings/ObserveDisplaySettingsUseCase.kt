package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveDisplaySettingsUseCase(
    private val displaySettingsRepository: DisplaySettingsRepository,
) {
    operator fun invoke(): Flow<DisplaySettings> = displaySettingsRepository.observeDisplaySettings()
}
