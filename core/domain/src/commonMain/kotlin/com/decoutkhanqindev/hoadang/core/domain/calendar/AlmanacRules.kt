package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.LocalDate

data class AlmanacRules(
    val version: Int,
    val goodHoursByDayChi: Map<Chi, List<Chi>>,
    val firstDeityDayChiByMonthChi: Map<Chi, Chi> = emptyMap(),
    val deities: List<DayDeity> = emptyList(),
    val officers: List<DayOfficer> = emptyList(),
    val mansionStartDate: LocalDate? = null,
    val mansions: List<LunarMansion> = emptyList(),
    val clashingCansByDayCan: Map<Can, List<Can>> = emptyMap(),
)
