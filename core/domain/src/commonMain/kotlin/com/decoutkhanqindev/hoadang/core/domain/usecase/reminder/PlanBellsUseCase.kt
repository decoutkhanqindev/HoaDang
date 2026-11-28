package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.bell.BellPlanner
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.datetime.LocalDateTime

class PlanBellsUseCase(
    private val mindfulnessSettingsRepository: MindfulnessSettingsRepository,
    private val limits: NotificationLimits,
) {
    suspend operator fun invoke(now: LocalDateTime): Result<BellPlan> = suspendRunCatching {
        BellPlanner.plan(now, mindfulnessSettingsRepository.mindfulnessSettings(), limits)
    }
}
