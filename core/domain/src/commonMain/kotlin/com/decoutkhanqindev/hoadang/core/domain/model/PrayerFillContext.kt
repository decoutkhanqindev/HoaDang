package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class PrayerFillContext(
    val date: LocalDate,
    val devoteeName: String?,
    val devoteeAddress: String?,
    val deceasedId: Long?,
)
