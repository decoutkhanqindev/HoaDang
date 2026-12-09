package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state

import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.InterestValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.ReminderSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.WidgetSampleUiModel
import kotlinx.datetime.LocalTime

data class OnboardingState(
    val preview: MiniLeafUiModel? = null,
    val fontLevel: FontLevelValue = FontLevelValue.NORMAL,
    val interest: InterestValue = InterestValue.BOTH,
    val reminder: OnboardingReminderState = OnboardingReminderState(),
    val platform: PlatformValue = PlatformValue.ANDROID,
    val widgetSample: WidgetSampleUiModel? = null,
)

data class OnboardingReminderState(
    val isRequesting: Boolean = false,
    val isGranted: Boolean? = null,
    val moonDayTime: LocalTime = LocalTime(18, 0),
    val occasionDaysBefore: List<Int> = listOf(7, 1),
    val anniversaryDaysBefore: Int = 7,
    val anniversaryTime: LocalTime = LocalTime(9, 0),
    val sample: ReminderSampleUiModel? = null,
)
