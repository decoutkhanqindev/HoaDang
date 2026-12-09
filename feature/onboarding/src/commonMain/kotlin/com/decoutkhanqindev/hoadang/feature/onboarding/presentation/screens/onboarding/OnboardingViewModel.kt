package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.RescheduleRemindersUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.CompleteOnboardingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.toWidgetRender
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.InterestValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.PlatformValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.ReminderSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.toMiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.toWidgetSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingEffect
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.state.OnboardingState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class OnboardingViewModel(
    observeDisplaySettingsUseCase: ObserveDisplaySettingsUseCase,
    private val saveDisplaySettingsUseCase: SaveDisplaySettingsUseCase,
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val observeUpcomingUseCase: ObserveUpcomingUseCase,
    private val observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    private val rescheduleRemindersUseCase: RescheduleRemindersUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val buildWidgetSnapshotUseCase: BuildWidgetSnapshotUseCase,
    private val permissionManager: PermissionManager,
    private val analytics: Analytics,
    appInfoManager: AppInfoManager,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<OnboardingState, OnboardingIntent, OnboardingEffect>(
    OnboardingState(platform = if (appInfoManager.isIos) PlatformValue.IPHONE else PlatformValue.ANDROID),
) {

    private var displaySettings: DisplaySettings? = null
    private var isLeaving = false

    init {
        viewModelScope.launch {
            observeDisplaySettingsUseCase().collectCatching(
                block = { settings ->
                    displaySettings = settings
                    updateState {
                        copy(fontLevel = FontLevelValue.of(settings.fontLevel), interest = InterestValue.of(settings.interest))
                    }
                },
                catch = { e -> log(tag).w(e) { "Observe display settings failed" } },
            )
        }
        loadPreview()
        loadReminders()
        loadWidgetSample()
    }

    override fun onIntent(intent: OnboardingIntent) = when (intent) {
        is OnboardingIntent.Welcome -> onWelcomeIntent(intent)
        is OnboardingIntent.TextSize -> onTextSizeIntent(intent)
        is OnboardingIntent.Interests -> onInterestsIntent(intent)
        is OnboardingIntent.Reminders -> onRemindersIntent(intent)
        is OnboardingIntent.Widget -> onWidgetIntent(intent)
    }

    private fun onWelcomeIntent(intent: OnboardingIntent.Welcome) = when (intent) {
        OnboardingIntent.Welcome.StartOnboarding -> leaveStep(OnboardingStepValue.WELCOME, ACTION_NEXT)
        OnboardingIntent.Welcome.SkipOnboarding -> skipOnboarding()
    }

    private fun onTextSizeIntent(intent: OnboardingIntent.TextSize) = when (intent) {
        is OnboardingIntent.TextSize.SelectFontLevel -> saveDisplay { copy(fontLevel = intent.level.key) }
        OnboardingIntent.TextSize.ContinueTextSize -> leaveStep(OnboardingStepValue.TEXT_SIZE, ACTION_NEXT)
        OnboardingIntent.TextSize.SkipTextSize -> leaveStep(OnboardingStepValue.TEXT_SIZE, ACTION_SKIP)
    }

    private fun onInterestsIntent(intent: OnboardingIntent.Interests) = when (intent) {
        is OnboardingIntent.Interests.SelectInterest -> saveDisplay { copy(interest = intent.interest.key) }
        OnboardingIntent.Interests.ContinueInterests -> leaveStep(OnboardingStepValue.INTERESTS, ACTION_NEXT)
        OnboardingIntent.Interests.SkipInterests -> leaveStep(OnboardingStepValue.INTERESTS, ACTION_SKIP)
    }

    private fun onRemindersIntent(intent: OnboardingIntent.Reminders) = when (intent) {
        OnboardingIntent.Reminders.EnableReminders -> enableReminders()
        is OnboardingIntent.Reminders.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
        OnboardingIntent.Reminders.PostponeReminders -> leaveStep(OnboardingStepValue.REMINDERS, ACTION_SKIP)
        OnboardingIntent.Reminders.SkipReminders -> leaveStep(OnboardingStepValue.REMINDERS, ACTION_SKIP)
    }

    private fun onWidgetIntent(intent: OnboardingIntent.Widget) = when (intent) {
        OnboardingIntent.Widget.FinishOnboarding -> finishOnboarding(ACTION_NEXT)
        OnboardingIntent.Widget.SkipWidget -> finishOnboarding(ACTION_SKIP)
    }

    private fun loadPreview() {
        viewModelScope.launch {
            getCalendarDayUseCase(clock.todayIn(timeZone()))
                .onSuccess { dayInfo -> updateState { copy(preview = dayInfo.toMiniLeafUiModel()) } }
                .onFailure { e -> log(tag).w(e) { "Load preview day failed" } }
        }
    }

    private fun loadReminders() {
        viewModelScope.launch {
            val sample = reminderSample(clock.todayIn(timeZone()))
            val defaults = AnniversaryReminder()
            updateState {
                copy(
                    reminder = reminder.copy(
                        anniversaryDaysBefore = defaults.daysBefore,
                        anniversaryTime = defaults.time,
                        sample = sample,
                    ),
                )
            }
            suspendRunCatching { observeReminderSettingsUseCase().first() }
                .onSuccess { settings ->
                    updateState {
                        copy(
                            reminder = reminder.copy(
                                moonDayTime = settings.moonDayTime,
                                occasionDaysBefore = settings.occasionDaysBefore,
                            ),
                        )
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Load reminder settings failed" } }
        }
    }

    private fun loadWidgetSample() {
        viewModelScope.launch {
            val today = clock.todayIn(timeZone())
            buildWidgetSnapshotUseCase(today)
                .onSuccess { snapshot ->
                    val sample = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE, today).toWidgetSampleUiModel()
                    updateState { copy(widgetSample = sample) }
                }
                .onFailure { e -> log(tag).w(e) { "Load widget sample failed" } }
        }
    }

    private fun saveDisplay(change: DisplaySettings.() -> DisplaySettings) {
        val updated = displaySettings?.change() ?: return
        displaySettings = updated
        updateState { copy(fontLevel = FontLevelValue.of(updated.fontLevel), interest = InterestValue.of(updated.interest)) }
        viewModelScope.launch {
            saveDisplaySettingsUseCase(updated).onFailure { e -> log(tag).e(e) { "Save display settings failed" } }
        }
    }

    private fun leaveStep(step: OnboardingStepValue, action: String) {
        val next = OnboardingStepValue.entries.getOrNull(step.ordinal + 1) ?: return
        analytics.track(EVENT_STEP, mapOf(PARAM_STEP to step.number, PARAM_ACTION to action))
        sendEffect(OnboardingEffect.NavigateToStep(next))
    }

    private fun enableReminders() {
        if (state.value.reminder.isRequesting) return
        when (permissionManager.notification.value) {
            PermissionStatus.GRANTED -> grantReminders()
            PermissionStatus.DENIED -> {
                updateState { copy(reminder = reminder.copy(isRequesting = true)) }
                sendEffect(OnboardingEffect.RequestNotificationPermission)
            }
            PermissionStatus.BLOCKED -> leaveStep(OnboardingStepValue.REMINDERS, ACTION_NEXT)
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        updateState { copy(reminder = reminder.copy(isRequesting = false)) }
        if (isGranted) {
            grantReminders()
        } else {
            updateState { copy(reminder = reminder.copy(isGranted = false)) }
            leaveStep(OnboardingStepValue.REMINDERS, ACTION_NEXT)
        }
    }

    private fun grantReminders() {
        updateState { copy(reminder = reminder.copy(isGranted = true)) }
        viewModelScope.launch {
            rescheduleRemindersUseCase().onFailure { e -> log(tag).e(e) { "Reschedule reminders failed" } }
            delay(SEAL_DELAY_MILLIS)
            leaveStep(OnboardingStepValue.REMINDERS, ACTION_NEXT)
        }
    }

    private fun skipOnboarding() {
        if (isLeaving) return
        isLeaving = true
        analytics.track(EVENT_STEP, mapOf(PARAM_STEP to OnboardingStepValue.WELCOME.number, PARAM_ACTION to ACTION_SKIP))
        viewModelScope.launch {
            completeOnboardingUseCase().onFailure { e -> log(tag).e(e) { "Complete onboarding failed" } }
            sendEffect(OnboardingEffect.NavigateToToday)
        }
    }

    private fun finishOnboarding(action: String) {
        if (isLeaving) return
        isLeaving = true
        val current = state.value
        analytics.track(EVENT_STEP, mapOf(PARAM_STEP to OnboardingStepValue.WIDGET.number, PARAM_ACTION to action))
        analytics.track(
            EVENT_COMPLETE,
            mapOf(
                PARAM_FONT_LEVEL to current.fontLevel.key,
                PARAM_INTEREST to current.interest.key,
                PARAM_NOTIF_GRANTED to (current.reminder.isGranted == true),
            ),
        )
        viewModelScope.launch {
            completeOnboardingUseCase().onFailure { e -> log(tag).e(e) { "Complete onboarding failed" } }
            sendEffect(OnboardingEffect.NavigateToToday)
        }
    }

    private suspend fun reminderSample(today: LocalDate): ReminderSampleUiModel? {
        val item = suspendRunCatching {
            observeUpcomingUseCase(today.plus(DatePeriod(days = 1)), limit = 1, kinds = MOON_KINDS).first().firstOrNull()
        }.onFailure { e -> log(tag).w(e) { "Load next moon day failed" } }.getOrNull() ?: return null
        val lunar = getCalendarDayUseCase(item.date)
            .onFailure { e -> log(tag).w(e) { "Load moon day failed" } }
            .getOrNull()?.day?.lunar ?: return null
        val evening = item.date.plus(DatePeriod(days = -1))
        return ReminderSampleUiModel(
            eveningDate = "${weekdayName(evening)}, ${dayMonthName(evening)}",
            moonDay = "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}",
            moonWeekday = weekdayName(item.date).replaceFirstChar { it.lowercase() },
            isFullMoon = item.kind == UpcomingKind.RAM,
        )
    }

    companion object {
        const val EVENT_STEP = "onboarding_step"
        const val EVENT_COMPLETE = "onboarding_complete"
        const val PARAM_STEP = "step"
        const val PARAM_ACTION = "action"
        const val PARAM_FONT_LEVEL = "font_level"
        const val PARAM_INTEREST = "interest"
        const val PARAM_NOTIF_GRANTED = "notif_granted"
        const val ACTION_NEXT = "next"
        const val ACTION_SKIP = "skip"
        const val SEAL_DELAY_MILLIS = 600L
        private val MOON_KINDS = setOf(UpcomingKind.MUNG1, UpcomingKind.RAM)
    }
}
