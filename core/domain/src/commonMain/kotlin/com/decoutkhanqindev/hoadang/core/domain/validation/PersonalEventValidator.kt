package com.decoutkhanqindev.hoadang.core.domain.validation

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventError
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInput

object PersonalEventValidator {
    private const val TITLE_MAX_LENGTH = 60

    fun validate(input: PersonalEventInput): Set<PersonalEventError> {
        val errors = mutableSetOf<PersonalEventError>()

        val trimmedTitle = input.title.trim()
        when {
            trimmedTitle.isEmpty() -> errors.add(PersonalEventError.TITLE_MISSING)
            trimmedTitle.length > TITLE_MAX_LENGTH -> errors.add(PersonalEventError.TITLE_TOO_LONG)
        }

        if (input.date is EventDate.Lunar && LunarCalendar.toSolar(input.date.date) == null) {
            errors.add(PersonalEventError.DATE_NOT_EXISTING)
        }

        return errors
    }
}
