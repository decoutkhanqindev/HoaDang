package com.decoutkhanqindev.hoadang.core.domain.usecase.meditation

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository

class SaveMeditationSettingsUseCase(private val meditationSettingsRepository: MeditationSettingsRepository) {
    suspend operator fun invoke(settings: MeditationSettings): Result<Unit> =
        suspendRunCatching { meditationSettingsRepository.saveMeditationSettings(settings) }
}
