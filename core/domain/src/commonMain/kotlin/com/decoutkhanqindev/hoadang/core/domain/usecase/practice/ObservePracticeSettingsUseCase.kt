package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObservePracticeSettingsUseCase(private val practiceSettingsRepository: PracticeSettingsRepository) {
    operator fun invoke(): Flow<PracticeSettings> = practiceSettingsRepository.observePracticeSettings()
}
