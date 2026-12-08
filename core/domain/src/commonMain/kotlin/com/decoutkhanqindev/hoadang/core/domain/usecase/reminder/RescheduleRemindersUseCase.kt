package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class RescheduleRemindersUseCase(private val reminderScheduler: ReminderScheduler) {
    suspend operator fun invoke(): Result<Unit> = suspendRunCatching { reminderScheduler.reschedule() }
}
