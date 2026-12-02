package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository

class SaveMalaProgressUseCase(private val practiceSettingsRepository: PracticeSettingsRepository) {
    suspend operator fun invoke(progress: MalaProgress): Result<Unit> = suspendRunCatching { practiceSettingsRepository.saveMalaProgress(progress) }
}
