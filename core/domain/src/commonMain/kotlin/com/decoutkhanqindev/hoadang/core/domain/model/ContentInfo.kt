package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class ContentInfo(
    val packVersion: Int,
    val contentVersion: String,
    val updatedAt: LocalDate,
    val holidaysUpdatedAt: LocalDate,
    val holidayYears: List<Int>,
    val hasUpdateSource: Boolean = false,
)
