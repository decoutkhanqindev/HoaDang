package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.CountdownSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.ReminderSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.WidgetSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components.InterestsStep
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components.RemindersStep
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components.TextSizeStep
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components.WelcomeStep
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components.WidgetStep
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingReminderState
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingState

@Composable
fun OnboardingContent(
    step: OnboardingStepValue,
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (step) {
        OnboardingStepValue.WELCOME -> WelcomeStep(
            preview = state.preview,
            onStart = { onIntent(OnboardingIntent.Welcome.StartOnboarding) },
            onSkip = { onIntent(OnboardingIntent.Welcome.SkipOnboarding) },
            modifier = modifier,
        )
        OnboardingStepValue.TEXT_SIZE -> TextSizeStep(
            preview = state.preview,
            fontLevel = state.fontLevel,
            onSelect = { onIntent(OnboardingIntent.TextSize.SelectFontLevel(it)) },
            onContinue = { onIntent(OnboardingIntent.TextSize.ContinueTextSize) },
            onSkip = { onIntent(OnboardingIntent.TextSize.SkipTextSize) },
            modifier = modifier,
        )
        OnboardingStepValue.INTERESTS -> InterestsStep(
            interest = state.interest,
            onSelect = { onIntent(OnboardingIntent.Interests.SelectInterest(it)) },
            onContinue = { onIntent(OnboardingIntent.Interests.ContinueInterests) },
            onSkip = { onIntent(OnboardingIntent.Interests.SkipInterests) },
            modifier = modifier,
        )
        OnboardingStepValue.REMINDERS -> RemindersStep(
            reminder = state.reminder,
            onEnable = { onIntent(OnboardingIntent.Reminders.EnableReminders) },
            onPostpone = { onIntent(OnboardingIntent.Reminders.PostponeReminders) },
            onSkip = { onIntent(OnboardingIntent.Reminders.SkipReminders) },
            modifier = modifier,
        )
        OnboardingStepValue.WIDGET -> WidgetStep(
            widgetSample = state.widgetSample,
            platform = state.platform,
            onFinish = { onIntent(OnboardingIntent.Widget.FinishOnboarding) },
            onSkip = { onIntent(OnboardingIntent.Widget.SkipWidget) },
            modifier = modifier,
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun WelcomeStepPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.WELCOME, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun TextSizeStepPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.TEXT_SIZE, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun InterestsStepPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.INTERESTS, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun RemindersStepPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.REMINDERS, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun RemindersStepGrantedDarkPreview() {
    Theme(isDark = true) {
        val state = previewOnboardingState()
        OnboardingContent(OnboardingStepValue.REMINDERS, state.copy(reminder = state.reminder.copy(isGranted = true)), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun WidgetStepPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.WIDGET, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun TextSizeStepLargeFontPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.TEXT_SIZE, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun RemindersStepLargeFontPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.REMINDERS, previewOnboardingState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun WidgetStepLargeFontPreview() {
    Theme(isDark = false) { OnboardingContent(OnboardingStepValue.WIDGET, previewOnboardingState(), onIntent = {}) }
}

private fun previewOnboardingState() = OnboardingState(
    preview = MiniLeafUiModel(
        weekday = "THỨ BA",
        monthYear = "12 · 2026",
        solarDay = "8",
        lunarDate = "30 tháng 10",
        lunarYear = "Bính Ngọ",
    ),
    reminder = OnboardingReminderState(
        sample = ReminderSampleUiModel(
            eveningDate = "Thứ Ba, 8 tháng 12",
            moonDay = "mùng 1 tháng 11",
            moonWeekday = "thứ Tư",
            isFullMoon = false,
        ),
    ),
    widgetSample = WidgetSampleUiModel(
        weekday = "THỨ BA",
        solarDay = "8",
        month = 12,
        year = 2026,
        lunarDate = "30 tháng 10",
        lunarDayMonth = "30/10",
        yearCanChi = "Bính Ngọ",
        dayCanChi = "Bính Thìn",
        goodHours = listOf("Dần", "Thìn", "Tỵ", "Thân", "Dậu", "Hợi"),
        countdown = CountdownSampleUiModel(
            kind = WidgetRender.COUNTDOWN_MEMORIAL,
            title = "GIỖ BÀ NỘI",
            daysLeft = 8,
            lunarDate = "8/11",
            solarDate = "Thứ Tư 16/12",
        ),
    ),
)
