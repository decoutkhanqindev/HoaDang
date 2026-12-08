package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state

import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue

sealed interface OnboardingEffect {
    data class NavigateToStep(val step: OnboardingStepValue) : OnboardingEffect
    data object NavigateToToday : OnboardingEffect
    data object RequestNotificationPermission : OnboardingEffect
}
