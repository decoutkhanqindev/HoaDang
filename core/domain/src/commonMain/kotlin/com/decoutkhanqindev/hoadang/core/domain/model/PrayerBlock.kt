package com.decoutkhanqindev.hoadang.core.domain.model

sealed interface PrayerBlock {
    data class Text(val text: String) : PrayerBlock

    data class Field(val field: PrayerField) : PrayerBlock
}
