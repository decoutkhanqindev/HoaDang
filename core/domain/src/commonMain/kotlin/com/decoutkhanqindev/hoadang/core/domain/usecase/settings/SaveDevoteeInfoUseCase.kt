package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository

class SaveDevoteeInfoUseCase(
    private val devoteeSettingsRepository: DevoteeSettingsRepository,
) {
    suspend operator fun invoke(info: DevoteeInfo): Result<Unit> = suspendRunCatching {
        devoteeSettingsRepository.saveDevoteeInfo(
            DevoteeInfo(fullName = info.fullName.trim(), address = info.address.trim()),
        )
    }
}
