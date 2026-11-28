package com.decoutkhanqindev.hoadang.core.domain.model

data class PersonalEventInput(
    val id: Long?,
    val title: String,
    val date: EventDate,
    val isYearly: Boolean,
    val reminder: EventReminder,
)
