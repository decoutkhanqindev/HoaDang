package com.decoutkhanqindev.hoadang.feature.today.presentation.model.today

enum class UpcomingKindValue(val isMoonDay: Boolean, val isRed: Boolean) {
    MUNG1(isMoonDay = true, isRed = false),
    RAM(isMoonDay = true, isRed = false),
    OCCASION(isMoonDay = false, isRed = true),
    ANNIVERSARY(isMoonDay = false, isRed = true),
    EVENT(isMoonDay = false, isRed = false),
}
