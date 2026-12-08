package com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget

enum class WidgetBackgroundValue(val key: String) {
    TRANSPARENT("transparent"),
    GLASS("glass"),
    WHITE("white"),
    DARK("dark");

    companion object {
        fun of(key: String): WidgetBackgroundValue = entries.find { it.key == key } ?: GLASS
    }
}

enum class WidgetTextColorValue(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun of(key: String): WidgetTextColorValue = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class WidgetTextSizeValue(val key: String) {
    NORMAL("normal"),
    LARGE("large"),
    XLARGE("xlarge");

    companion object {
        fun of(key: String): WidgetTextSizeValue = entries.find { it.key == key } ?: LARGE
    }
}

enum class WidgetWideModeValue(val key: String) {
    HOURS("hours"),
    QUOTE("quote");

    companion object {
        fun of(key: String): WidgetWideModeValue = entries.find { it.key == key } ?: HOURS
    }
}

enum class CountdownTargetValue {
    AUTO,
    DECEASED,
    OCCASION,
    MOON_DAY,
}
