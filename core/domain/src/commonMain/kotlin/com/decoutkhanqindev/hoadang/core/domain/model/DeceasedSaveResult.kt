package com.decoutkhanqindev.hoadang.core.domain.model

sealed interface DeceasedSaveResult {
    data class Saved(val id: Long) : DeceasedSaveResult

    data class Invalid(val errors: Set<DeceasedError>) : DeceasedSaveResult
}
