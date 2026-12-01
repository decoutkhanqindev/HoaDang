package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate

sealed interface EventDate {
    data class Solar(val date: LocalDate) : EventDate

    data class Lunar(val date: LunarDate) : EventDate
}
