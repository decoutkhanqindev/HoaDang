package com.decoutkhanqindev.hoadang.core.domain.usecase.content

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater

class CheckContentUpdateUseCase(
    private val contentRepository: ContentRepository,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(): Result<Boolean> = suspendRunCatching {
        val isUpdated = contentRepository.checkForUpdate()
        if (isUpdated) {
            reminderScheduler.reschedule()
            widgetUpdater.refresh()
        }
        isUpdated
    }
}
