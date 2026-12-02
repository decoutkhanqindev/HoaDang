package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository

class SaveStrikeCountUseCase(private val practiceSettingsRepository: PracticeSettingsRepository) {
    suspend operator fun invoke(count: StrikeCount): Result<Unit> = suspendRunCatching { practiceSettingsRepository.saveStrikeCount(count) }
}
