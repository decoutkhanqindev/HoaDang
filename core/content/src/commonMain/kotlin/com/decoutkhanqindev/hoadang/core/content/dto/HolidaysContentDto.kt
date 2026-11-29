package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class HolidaysContentDto(
    val updatedAt: LocalDate,
    val years: List<HolidayYearContentDto>
)
