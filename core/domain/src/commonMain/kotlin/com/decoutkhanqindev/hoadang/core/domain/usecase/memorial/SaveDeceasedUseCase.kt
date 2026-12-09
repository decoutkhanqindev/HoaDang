package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedSaveResult
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.validation.DeceasedValidator
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import kotlinx.datetime.LocalDate

class SaveDeceasedUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    companion object {
        private const val MIN_DAYS_BEFORE = 1
        private const val MAX_DAYS_BEFORE = 30
    }

    suspend operator fun invoke(input: DeceasedInput, today: LocalDate): Result<DeceasedSaveResult> = suspendRunCatching {
        val errors = DeceasedValidator.validate(input, today)
        if (errors.isNotEmpty()) {
            return@suspendRunCatching DeceasedSaveResult.Invalid(errors)
        }

        val trimmedFullName = input.fullName.trim()
        val trimmedNote = input.note?.trim()?.takeIf { it.isNotEmpty() }
        val customRelation = if (input.relation == Relation.OTHER) {
            input.customRelation?.trim()
        } else null

        val reminder = input.reminder.copy(
            daysBefore = input.reminder.daysBefore.coerceIn(MIN_DAYS_BEFORE, MAX_DAYS_BEFORE)
        )

        val deceased = Deceased(
            id = input.id ?: 0,
            fullName = trimmedFullName,
            relation = input.relation!!,
            customRelation = customRelation,
            deathDate = input.deathDate!!,
            photoPath = input.photoPath,
            note = trimmedNote,
            reminder = reminder
        )

        val savedId = deceasedRepository.save(deceased)
        reminderScheduler.reschedule()
        widgetUpdater.refresh()
        DeceasedSaveResult.Saved(savedId)
    }
}
