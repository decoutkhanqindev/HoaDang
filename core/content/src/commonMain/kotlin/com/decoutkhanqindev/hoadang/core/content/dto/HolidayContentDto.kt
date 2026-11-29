package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class HolidayContentDto(
    val name: String,
    val from: LocalDate,
    val to: LocalDate,
    val isDayOff: Boolean,
    val source: String
)
