package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class Holiday(val name: String, val from: LocalDate, val to: LocalDate, val isDayOff: Boolean, val source: String)
