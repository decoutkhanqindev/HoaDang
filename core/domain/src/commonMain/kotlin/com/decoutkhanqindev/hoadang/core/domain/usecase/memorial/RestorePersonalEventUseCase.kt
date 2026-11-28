package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class RestorePersonalEventUseCase(
    private val personalEventRepository: PersonalEventRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(event: PersonalEvent): Result<Unit> = suspendRunCatching {
        personalEventRepository.restore(event)
        reminderScheduler.reschedule()
    }
}
