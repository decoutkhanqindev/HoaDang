package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveMindfulnessSettingsUseCase(private val mindfulnessSettingsRepository: MindfulnessSettingsRepository) {
    operator fun invoke(): Flow<MindfulnessSettings> = mindfulnessSettingsRepository.observeMindfulnessSettings()
}
