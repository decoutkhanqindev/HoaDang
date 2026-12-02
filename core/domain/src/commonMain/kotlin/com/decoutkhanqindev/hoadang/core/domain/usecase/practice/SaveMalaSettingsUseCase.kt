package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository

class SaveMalaSettingsUseCase(private val practiceSettingsRepository: PracticeSettingsRepository) {
    suspend operator fun invoke(settings: MalaSettings): Result<Unit> = suspendRunCatching { practiceSettingsRepository.saveMalaSettings(settings) }
}
