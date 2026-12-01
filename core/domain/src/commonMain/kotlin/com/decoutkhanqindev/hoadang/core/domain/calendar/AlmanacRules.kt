package com.decoutkhanqindev.hoadang.core.domain.calendar

data class AlmanacRules(val version: Int, val goodHoursByDayChi: Map<Chi, List<Chi>>)
