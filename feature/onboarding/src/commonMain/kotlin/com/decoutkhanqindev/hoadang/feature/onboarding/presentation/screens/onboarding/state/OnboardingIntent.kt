package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state

import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.InterestValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue

sealed interface OnboardingIntent {
    sealed interface Welcome : OnboardingIntent {
        data object StartOnboarding : Welcome
        data object SkipOnboarding : Welcome
    }

    sealed interface TextSize : OnboardingIntent {
        data class SelectFontLevel(val level: FontLevelValue) : TextSize
        data object ContinueTextSize : TextSize
        data object SkipTextSize : TextSize
    }

    sealed interface Interests : OnboardingIntent {
        data class SelectInterest(val interest: InterestValue) : Interests
        data object ContinueInterests : Interests
        data object SkipInterests : Interests
    }

    sealed interface Reminders : OnboardingIntent {
        data object EnableReminders : Reminders
        data class NotificationPermissionResult(val isGranted: Boolean) : Reminders
        data object PostponeReminders : Reminders
        data object SkipReminders : Reminders
    }

    sealed interface Widget : OnboardingIntent {
        data class SelectPlatformTab(val platform: PlatformValue) : Widget
        data object FinishOnboarding : Widget
        data object SkipWidget : Widget
    }
}
