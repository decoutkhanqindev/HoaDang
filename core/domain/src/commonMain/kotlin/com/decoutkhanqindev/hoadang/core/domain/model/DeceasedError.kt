package com.decoutkhanqindev.hoadang.core.domain.model

enum class DeceasedError {
    FULL_NAME_MISSING,
    FULL_NAME_TOO_LONG,
    RELATION_MISSING,
    CUSTOM_RELATION_MISSING,
    CUSTOM_RELATION_TOO_LONG,
    DEATH_DATE_MISSING,
    DEATH_YEAR_OUT_OF_RANGE,
    DEATH_DATE_NOT_EXISTING,
    NOTE_TOO_LONG,
}
