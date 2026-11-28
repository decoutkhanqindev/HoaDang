package com.decoutkhanqindev.hoadang.core.domain.model

data class PersonalEvent(
    val id: Long,
    val title: String,
    val date: EventDate,
    val isYearly: Boolean,
    val reminder: EventReminder,
)
