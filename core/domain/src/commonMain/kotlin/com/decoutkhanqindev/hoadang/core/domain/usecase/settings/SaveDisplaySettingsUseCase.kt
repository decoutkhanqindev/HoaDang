package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.repository.DisplaySettingsRepository

class SaveDisplaySettingsUseCase(
    private val displaySettingsRepository: DisplaySettingsRepository,
) {
    suspend operator fun invoke(settings: DisplaySettings): Result<Unit> = suspendRunCatching {
        displaySettingsRepository.saveDisplaySettings(settings)
    }
}
