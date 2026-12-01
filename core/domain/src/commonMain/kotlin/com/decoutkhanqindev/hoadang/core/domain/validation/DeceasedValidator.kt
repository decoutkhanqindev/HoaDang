package com.decoutkhanqindev.hoadang.core.domain.validation

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedError
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import kotlinx.datetime.LocalDate

object DeceasedValidator {
    private const val FULL_NAME_MAX_LENGTH = 60
    private const val CUSTOM_RELATION_MAX_LENGTH = 30
    private const val NOTE_MAX_LENGTH = 500
    private const val MIN_YEAR = 1900

    fun validate(input: DeceasedInput, today: LocalDate): Set<DeceasedError> {
        val errors = mutableSetOf<DeceasedError>()

        val trimmedFullName = input.fullName.trim()
        when {
            trimmedFullName.isEmpty() -> errors.add(DeceasedError.FULL_NAME_MISSING)
            trimmedFullName.length > FULL_NAME_MAX_LENGTH -> errors.add(DeceasedError.FULL_NAME_TOO_LONG)
        }

        when {
            input.relation == null -> errors.add(DeceasedError.RELATION_MISSING)
            input.relation == Relation.OTHER -> {
                val custom = input.customRelation?.trim()
                when {
                    custom.isNullOrEmpty() -> errors.add(DeceasedError.CUSTOM_RELATION_MISSING)
                    custom.length > CUSTOM_RELATION_MAX_LENGTH -> errors.add(DeceasedError.CUSTOM_RELATION_TOO_LONG)
                }
            }
        }

        val deathDate = input.deathDate
        when {
            deathDate == null -> errors.add(DeceasedError.DEATH_DATE_MISSING)
            else -> {
                val maxYear = LunarCalendar.toLunar(today).year
                when {
                    deathDate.year !in MIN_YEAR..maxYear ->
                        errors.add(DeceasedError.DEATH_YEAR_OUT_OF_RANGE)
                    LunarCalendar.toSolar(deathDate) == null -> 
                        errors.add(DeceasedError.DEATH_DATE_NOT_EXISTING)
                }
            }
        }

        if (input.note != null && input.note.length > NOTE_MAX_LENGTH) {
            errors.add(DeceasedError.NOTE_TOO_LONG)
        }

        return errors
    }
}
