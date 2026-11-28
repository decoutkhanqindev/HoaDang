package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler

class DeletePersonalEventUseCase(
    private val personalEventRepository: PersonalEventRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(id: Long): Result<PersonalEvent> = suspendRunCatching {
        val event = personalEventRepository.get(id) ?: error("Personal event not found: $id")
        personalEventRepository.delete(id)
        reminderScheduler.reschedule()
        event
    }
}
