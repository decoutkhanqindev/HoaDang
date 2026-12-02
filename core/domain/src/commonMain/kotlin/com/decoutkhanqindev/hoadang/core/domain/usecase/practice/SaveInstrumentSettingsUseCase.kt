package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository

class SaveInstrumentSettingsUseCase(private val practiceSettingsRepository: PracticeSettingsRepository) {
    suspend operator fun invoke(settings: InstrumentSettings): Result<Unit> = suspendRunCatching { practiceSettingsRepository.saveInstrumentSettings(settings) }
}
