package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventSaveResult
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.validation.PersonalEventValidator
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInput

class SavePersonalEventUseCase(
    private val personalEventRepository: PersonalEventRepository,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    companion object {
        private const val MIN_DAYS_BEFORE = 1
        private const val MAX_DAYS_BEFORE = 30
    }

    suspend operator fun invoke(input: PersonalEventInput): Result<PersonalEventSaveResult> = suspendRunCatching {
        val errors = PersonalEventValidator.validate(input)
        if (errors.isNotEmpty()) {
            return@suspendRunCatching PersonalEventSaveResult.Invalid(errors)
        }

        val trimmedTitle = input.title.trim()
        val reminder = input.reminder.copy(
            daysBefore = input.reminder.daysBefore.coerceIn(MIN_DAYS_BEFORE, MAX_DAYS_BEFORE)
        )

        val event = PersonalEvent(
            id = input.id ?: 0,
            title = trimmedTitle,
            date = input.date,
            isYearly = input.isYearly,
            reminder = reminder
        )

        val savedId = personalEventRepository.save(event)
        reminderScheduler.reschedule()
        widgetUpdater.refresh()
        PersonalEventSaveResult.Saved(savedId)
    }
}
