package com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display

import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground

enum class FontLevelValue(val key: String) {
    NORMAL("normal"),
    LARGE("large"),
    XLARGE("xlarge");

    companion object {
        fun of(key: String): FontLevelValue = entries.find { it.key == key } ?: NORMAL
    }
}

enum class ThemeModeValue(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun of(key: String): ThemeModeValue = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class ReaderBackgroundValue {
    LIGHT,
    IVORY,
    DARK;

    fun toDomain(): ReaderBackground = when (this) {
        LIGHT -> ReaderBackground.LIGHT
        IVORY -> ReaderBackground.IVORY
        DARK -> ReaderBackground.DARK
    }

    companion object {
        fun fromDomain(domain: ReaderBackground): ReaderBackgroundValue = when (domain) {
            ReaderBackground.LIGHT -> LIGHT
            ReaderBackground.IVORY -> IVORY
            ReaderBackground.DARK -> DARK
        }
    }
}

enum class InterestValue(val key: String) {
    CALENDAR("calendar"),
    PRACTICE("practice"),
    BOTH("both");

    companion object {
        fun of(key: String): InterestValue = entries.find { it.key == key } ?: BOTH
    }
}
