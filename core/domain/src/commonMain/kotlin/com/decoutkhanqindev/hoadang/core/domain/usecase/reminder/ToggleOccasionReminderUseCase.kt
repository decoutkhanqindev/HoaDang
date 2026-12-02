package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class ToggleOccasionReminderUseCase(
    private val reminderSettingsRepository: ReminderSettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(occasionId: String, isEnabled: Boolean): Result<Unit> = suspendRunCatching {
        reminderSettingsRepository.setOccasionReminderEnabled(occasionId, isEnabled)
        reminderScheduler.reschedule()
    }
}
