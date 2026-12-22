package com.decoutkhanqindev.hoadang.core.domain.calendar

data class DayDeity(val name: String, val isAuspicious: Boolean)

data class DayOfficer(val name: String, val goodFor: List<String>, val avoidFor: List<String>)

data class LunarMansion(val name: String, val isGood: Boolean)

data class AlmanacDay(
    val goodHours: List<Chi>,
    val deity: DayDeity? = null,
    val officer: DayOfficer? = null,
    val mansion: LunarMansion? = null,
    val clashingAges: List<CanChi> = emptyList(),
)
