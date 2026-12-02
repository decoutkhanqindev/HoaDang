package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import kotlinx.datetime.LocalDate

class SkipMindfulnessBellsUseCase(
    private val mindfulnessSettingsRepository: MindfulnessSettingsRepository,
    private val bellScheduler: BellScheduler,
) {
    suspend operator fun invoke(until: LocalDate): Result<Unit> = suspendRunCatching {
        mindfulnessSettingsRepository.skipMindfulnessUntil(until)
        bellScheduler.reschedule()
    }
}
