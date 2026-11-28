package com.decoutkhanqindev.hoadang.core.domain.model

sealed interface PersonalEventSaveResult {
    data class Saved(val id: Long) : PersonalEventSaveResult

    data class Invalid(val errors: Set<PersonalEventError>) : PersonalEventSaveResult
}
