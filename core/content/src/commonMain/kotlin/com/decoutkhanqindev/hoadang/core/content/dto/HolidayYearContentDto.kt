package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class HolidayYearContentDto(
    val year: Int,
    val holidays: List<HolidayContentDto>
)
