package com.decoutkhanqindev.hoadang.core.domain.model

data class FilledPrayer(val prayer: Prayer, val blocks: List<FilledBlock>, val missingFields: Set<PrayerField>)
