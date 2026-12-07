package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler

class SaveMindfulnessSettingsUseCase(
    private val mindfulnessSettingsRepository: MindfulnessSettingsRepository,
    private val bellScheduler: BellScheduler,
) {
    suspend operator fun invoke(settings: MindfulnessSettings): Result<Unit> = suspendRunCatching {
        mindfulnessSettingsRepository.saveMindfulnessSettings(settings)
        bellScheduler.reschedule()
    }
}
