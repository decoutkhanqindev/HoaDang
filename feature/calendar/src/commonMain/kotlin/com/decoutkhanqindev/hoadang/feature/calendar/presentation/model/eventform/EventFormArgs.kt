package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.eventform

import kotlinx.datetime.LocalDate

data class EventFormArgs(
    val eventId: Long? = null,
    val prefill: LocalDate? = null,
)
