package com.decoutkhanqindev.hoadang.core.domain.usecase.meditation

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveMeditationSettingsUseCase(private val meditationSettingsRepository: MeditationSettingsRepository) {
    operator fun invoke(): Flow<MeditationSettings> = meditationSettingsRepository.observeMeditationSettings()
}
