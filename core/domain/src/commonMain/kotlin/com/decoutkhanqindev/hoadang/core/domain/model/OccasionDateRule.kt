package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm

sealed interface OccasionDateRule {
    data class LunarYearly(val month: Int, val day: Int) : OccasionDateRule

    data class LunarMonthly(val day: Int) : OccasionDateRule

    data class SolarTermDay(val term: SolarTerm) : OccasionDateRule

    data class SolarYearly(val month: Int, val day: Int) : OccasionDateRule
}
