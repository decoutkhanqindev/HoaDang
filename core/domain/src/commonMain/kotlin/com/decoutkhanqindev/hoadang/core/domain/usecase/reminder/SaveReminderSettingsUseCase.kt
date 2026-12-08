package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class SaveReminderSettingsUseCase(
    private val reminderSettingsRepository: ReminderSettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(settings: ReminderSettings): Result<Unit> = suspendRunCatching {
        reminderSettingsRepository.saveReminderSettings(settings)
        reminderScheduler.reschedule()
    }
}
