package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding

import com.decoutkhanqindev.hoadang.core.navigation.AppDestination

enum class OnboardingStepValue(val number: Int, val destination: AppDestination) {
    WELCOME(1, AppDestination.WelcomeStepDestination),
    TEXT_SIZE(2, AppDestination.TextSizeStepDestination),
    INTERESTS(3, AppDestination.InterestsStepDestination),
    REMINDERS(4, AppDestination.RemindersStepDestination),
    WIDGET(5, AppDestination.WidgetStepDestination),
}

enum class FontLevelValue(val key: String) {
    NORMAL("normal"),
    LARGE("large"),
    XLARGE("xlarge");

    companion object {
        fun of(key: String): FontLevelValue = entries.find { it.key == key } ?: NORMAL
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

enum class PlatformValue {
    ANDROID,
    IPHONE,
}
