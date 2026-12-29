package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.collectLatestCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.core.ui.trackBellScheduleSet
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.MindfulnessSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_choose_one_day
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_needs_permission
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_open_settings
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class MindfulnessBellViewModel(
    private val observeMindfulnessSettingsUseCase: ObserveMindfulnessSettingsUseCase,
    private val saveMindfulnessSettingsUseCase: SaveMindfulnessSettingsUseCase,
    private val planBellsUseCase: PlanBellsUseCase,
    private val permissionManager: PermissionManager,
    private val bellManager: BellManager,
    private val soundManager: SoundManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<MindfulnessBellState, MindfulnessBellIntent, MindfulnessBellEffect>(MindfulnessBellState()) {
    private var settings: MindfulnessSettings? = null
    private var pendingSaves = 0

    init {
        soundManager.preload(BellSoundValue.entries.map { it.id })
        viewModelScope.launch {
            observeMindfulnessSettingsUseCase().collectLatestCatching(
                block = { saved ->
                    if (pendingSaves == 0) {
                        settings = saved
                        showSettings(saved)
                    }
                    planBellsUseCase(clock.now().toLocalDateTime(timeZone()))
                        .onSuccess { plan -> updateState { copy(nextAt = plan.nextAt?.time) } }
                        .onFailure { e -> log(tag).w(e) { "Plan bells failed" } }
                },
                catch = { e -> log(tag).e(e) { "Observe mindfulness settings failed" } },
            )
        }
        viewModelScope.launch {
            bellManager.canScheduleExact.collectCatching(
                block = { canSchedule -> updateState { copy(canScheduleExact = canSchedule) } },
                catch = { e -> log(tag).w(e) { "Observe exact alarm failed" } },
            )
        }
    }

    override fun onIntent(intent: MindfulnessBellIntent) = when (intent) {
        is MindfulnessBellIntent.ToggleBell -> toggleBell(intent.isEnabled)
        is MindfulnessBellIntent.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
        MindfulnessBellIntent.OpenNotificationSettings -> sendEffect(MindfulnessBellEffect.OpenNotificationSettings)
        is MindfulnessBellIntent.SelectInterval -> changeSettings { copy(intervalMinutes = intent.minutes) }
        is MindfulnessBellIntent.ToggleDay -> toggleDay(intent.day)
        is MindfulnessBellIntent.ShowSheet -> showSheet(intent.sheet)
        MindfulnessBellIntent.DismissSheet -> updateState { copy(sheet = null) }
        is MindfulnessBellIntent.ChangeDraftTime -> updateState { copy(draftMinuteOfDay = intent.minuteOfDay) }
        MindfulnessBellIntent.ConfirmTime -> confirmTime()
        is MindfulnessBellIntent.SelectBell -> selectBell(intent.soundId)
        is MindfulnessBellIntent.PreviewBell -> soundManager.play(intent.soundId, PREVIEW_VOLUME)
        MindfulnessBellIntent.NavigateToExactAlarm -> sendEffect(MindfulnessBellEffect.NavigateToExactAlarm)
        MindfulnessBellIntent.NavigateBack -> sendEffect(MindfulnessBellEffect.NavigateBack)
    }

    private fun showSettings(saved: MindfulnessSettings) = updateState {
        copy(
            isLoading = false,
            isEnabled = saved.isEnabled,
            intervalMinutes = saved.intervalMinutes,
            windowStart = saved.windowStart,
            windowEnd = saved.windowEnd,
            days = saved.days,
            bell = BellSoundValue.of(saved.bellId),
        )
    }

    private fun toggleBell(isEnabled: Boolean) {
        if (!isEnabled) {
            changeSettings { copy(isEnabled = false) }
            return
        }
        when (permissionManager.notification.value) {
            PermissionStatus.GRANTED -> changeSettings { copy(isEnabled = true) }
            PermissionStatus.DENIED -> sendEffect(MindfulnessBellEffect.RequestNotificationPermission)
            PermissionStatus.BLOCKED -> showPermissionMessage()
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        if (isGranted) changeSettings { copy(isEnabled = true) } else showPermissionMessage()
    }

    private fun showPermissionMessage() {
        sendEffect(MindfulnessBellEffect.ShowMessage(Res.string.mindfulness_needs_permission, Res.string.mindfulness_open_settings))
    }

    private fun toggleDay(day: DayOfWeek) {
        val days = state.value.days
        if (day in days && days.size == 1) {
            sendEffect(MindfulnessBellEffect.ShowMessage(Res.string.mindfulness_choose_one_day))
            return
        }
        changeSettings { copy(days = if (day in days) days - day else days + day) }
    }

    private fun showSheet(sheet: MindfulnessSheetValue) {
        val time = when (sheet) {
            MindfulnessSheetValue.WINDOW_START -> state.value.windowStart
            MindfulnessSheetValue.WINDOW_END -> state.value.windowEnd
            MindfulnessSheetValue.BELL -> null
        }
        updateState { copy(sheet = sheet, draftMinuteOfDay = time?.let { it.hour * MINUTES_PER_HOUR + it.minute } ?: draftMinuteOfDay) }
    }

    private fun confirmTime() {
        val draft = state.value.draftMinuteOfDay
        val time = LocalTime(draft / MINUTES_PER_HOUR, draft % MINUTES_PER_HOUR)
        when (state.value.sheet) {
            MindfulnessSheetValue.WINDOW_START -> changeSettings { copy(windowStart = time) }
            MindfulnessSheetValue.WINDOW_END -> changeSettings { copy(windowEnd = time) }
            MindfulnessSheetValue.BELL, null -> Unit
        }
        updateState { copy(sheet = null) }
    }

    private fun selectBell(soundId: String) {
        changeSettings { copy(bellId = soundId) }
        updateState { copy(sheet = null) }
        soundManager.play(soundId, PREVIEW_VOLUME)
    }

    private fun changeSettings(block: MindfulnessSettings.() -> MindfulnessSettings) {
        val current = settings ?: return
        val updated = current.block()
        settings = updated
        showSettings(updated)
        pendingSaves++
        viewModelScope.launch {
            saveMindfulnessSettingsUseCase(updated)
                .onSuccess { analytics.trackBellScheduleSet(current, updated) }
                .onFailure { e -> log(tag).e(e) { "Save mindfulness settings failed" } }
            pendingSaves--
        }
    }

    companion object {
        const val PREVIEW_VOLUME = 1f
        val INTERVAL_OPTIONS = listOf(15, 30, 45, 60)
        const val TIME_STEP_MINUTES = 5
        const val MINUTES_PER_HOUR = 60
    }
}
