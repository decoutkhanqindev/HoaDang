package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveDevoteeInfoUseCase(
    private val devoteeSettingsRepository: DevoteeSettingsRepository,
) {
    operator fun invoke(): Flow<DevoteeInfo> = devoteeSettingsRepository.observeDevoteeInfo()
}
