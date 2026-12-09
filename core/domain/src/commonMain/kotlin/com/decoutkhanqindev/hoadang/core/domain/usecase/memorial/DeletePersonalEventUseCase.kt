package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class DeletePersonalEventUseCase(
    private val personalEventRepository: PersonalEventRepository,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(id: Long): Result<PersonalEvent> = suspendRunCatching {
        val event = personalEventRepository.get(id) ?: error("Personal event not found: $id")
        personalEventRepository.delete(id)
        reminderScheduler.reschedule()
        widgetUpdater.refresh()
        event
    }
}
