package com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings

enum class WidgetTypeValue(val key: String) {
    DAY_SMALL("day_small"),
    DAY_WIDE("day_wide"),
    MONTH("month"),
    COUNTDOWN("countdown");

    companion object {
        fun of(keys: Set<String>): List<WidgetTypeValue> = entries.filter { it.key in keys }
    }
}
