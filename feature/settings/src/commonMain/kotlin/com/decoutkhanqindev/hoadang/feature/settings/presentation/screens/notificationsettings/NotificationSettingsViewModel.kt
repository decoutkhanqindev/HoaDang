package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.core.ui.trackBellScheduleSet
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.notification.NotificationSheetValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.state.NotificationSettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_can_quyen_cho_chuong
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_mo_cai_dat
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_luu_duoc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime

class NotificationSettingsViewModel(
    observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    private val saveReminderSettingsUseCase: SaveReminderSettingsUseCase,
    observeMindfulnessSettingsUseCase: ObserveMindfulnessSettingsUseCase,
    private val saveMindfulnessSettingsUseCase: SaveMindfulnessSettingsUseCase,
    private val getReminderOccasionsUseCase: GetReminderOccasionsUseCase,
    private val permissionManager: PermissionManager,
    private val analytics: Analytics,
) : BaseViewModel<NotificationSettingsState, NotificationSettingsIntent, NotificationSettingsEffect>(NotificationSettingsState()) {

    private var reminder: ReminderSettings? = null
    private var mindfulness: MindfulnessSettings? = null
    private var occasions: List<Occasion> = emptyList()
    private var isEnablingBell = false

    init {
        observe(observeReminderSettingsUseCase()) { settings ->
            reminder = settings
            showReminder(settings)
        }
        observe(observeMindfulnessSettingsUseCase()) { settings ->
            mindfulness = settings
            updateState {
                copy(
                    isBellEnabled = settings.isEnabled,
                    bellIntervalMinutes = settings.intervalMinutes,
                    windowStart = settings.windowStart,
                    windowEnd = settings.windowEnd,
                )
            }
        }
        observe(permissionManager.notification) { status ->
            updateState { copy(isNotificationOff = status != PermissionStatus.GRANTED) }
        }
        loadOccasions()
    }

    override fun onIntent(intent: NotificationSettingsIntent) = when (intent) {
        is NotificationSettingsIntent.ToggleMoonDays -> saveReminder { copy(isMoonDaysEnabled = intent.isEnabled) }
        is NotificationSettingsIntent.ToggleMoonDayMorning -> toggleMoonDayMorning(intent.isEnabled)
        is NotificationSettingsIntent.ShowTimeSheet -> showTimeSheet(intent.sheet)
        NotificationSettingsIntent.DismissTimeSheet -> updateState { copy(sheet = null) }
        is NotificationSettingsIntent.ChangeDraftStartTime -> updateState { copy(draftStartMinuteOfDay = intent.minuteOfDay) }
        is NotificationSettingsIntent.ChangeDraftEndTime -> updateState { copy(draftEndMinuteOfDay = intent.minuteOfDay) }
        NotificationSettingsIntent.ConfirmTimeSheet -> confirmTimeSheet()
        is NotificationSettingsIntent.ToggleAnniversaries -> saveReminder { copy(isAnniversariesEnabled = intent.isEnabled) }
        is NotificationSettingsIntent.ToggleMindfulness -> toggleMindfulness(intent.isEnabled)
        NotificationSettingsIntent.EnableNotifications -> enableNotifications()
        is NotificationSettingsIntent.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
        NotificationSettingsIntent.OpenNotificationSettings -> sendEffect(NotificationSettingsEffect.OpenNotificationSettings)
        NotificationSettingsIntent.NavigateToFestivalReminders -> sendEffect(NotificationSettingsEffect.NavigateToFestivalReminders)
        NotificationSettingsIntent.NavigateToMindfulnessBell -> sendEffect(NotificationSettingsEffect.NavigateToMindfulnessBell)
        NotificationSettingsIntent.NavigateBack -> sendEffect(NotificationSettingsEffect.NavigateBack)
    }

    private fun <T> observe(flow: Flow<T>, onEach: (T) -> Unit) {
        viewModelScope.launch {
            flow.collectCatching(
                block = { onEach(it) },
                catch = { e -> log(tag).w(e) { "Observe notification settings failed" } },
            )
        }
    }

    private fun loadOccasions() {
        viewModelScope.launch {
            getReminderOccasionsUseCase()
                .onSuccess { list ->
                    occasions = list
                    reminder?.let(::showReminder)
                }
                .onFailure { e -> log(tag).w(e) { "Load reminder occasions failed" } }
        }
    }

    private fun showReminder(settings: ReminderSettings) {
        updateState {
            copy(
                isMoonDaysEnabled = settings.isMoonDaysEnabled,
                moonDayTime = settings.moonDayTime,
                isMoonDayMorningEnabled = settings.isMoonDayMorningEnabled,
                isOccasionsEnabled = settings.isOccasionsEnabled,
                enabledOccasionCount = occasions.count { settings.occasionEnabled[it.id] ?: it.isReminderDefault },
                occasionDaysBefore = settings.occasionDaysBefore.sortedDescending(),
                isAnniversariesEnabled = settings.isAnniversariesEnabled,
            )
        }
    }

    private fun toggleMoonDayMorning(isEnabled: Boolean) {
        if (!state.value.isMoonDaysEnabled) return
        saveReminder { copy(isMoonDayMorningEnabled = isEnabled) }
    }

    private fun showTimeSheet(sheet: NotificationSheetValue) {
        val current = state.value
        when (sheet) {
            NotificationSheetValue.MOON_DAY_TIME -> {
                if (!current.isMoonDaysEnabled) return
                updateState { copy(sheet = sheet, draftStartMinuteOfDay = current.moonDayTime.minuteOfDay()) }
            }
            NotificationSheetValue.WINDOW -> updateState {
                copy(
                    sheet = sheet,
                    draftStartMinuteOfDay = current.windowStart.minuteOfDay(),
                    draftEndMinuteOfDay = current.windowEnd.minuteOfDay(),
                )
            }
        }
    }

    private fun confirmTimeSheet() {
        val current = state.value
        when (current.sheet) {
            NotificationSheetValue.MOON_DAY_TIME -> saveReminder { copy(moonDayTime = current.draftStartMinuteOfDay.toTime()) }
            NotificationSheetValue.WINDOW -> saveMindfulness {
                copy(windowStart = current.draftStartMinuteOfDay.toTime(), windowEnd = current.draftEndMinuteOfDay.toTime())
            }
            null -> Unit
        }
        updateState { copy(sheet = null) }
    }

    private fun toggleMindfulness(isEnabled: Boolean) {
        if (!isEnabled) {
            saveMindfulness { copy(isEnabled = false) }
            return
        }
        when (permissionManager.notification.value) {
            PermissionStatus.GRANTED -> saveMindfulness { copy(isEnabled = true) }
            PermissionStatus.DENIED -> {
                isEnablingBell = true
                sendEffect(NotificationSettingsEffect.RequestNotificationPermission)
            }
            PermissionStatus.BLOCKED -> showPermissionMessage()
        }
    }

    private fun enableNotifications() {
        when (permissionManager.notification.value) {
            PermissionStatus.DENIED -> sendEffect(NotificationSettingsEffect.RequestNotificationPermission)
            PermissionStatus.BLOCKED -> sendEffect(NotificationSettingsEffect.OpenNotificationSettings)
            PermissionStatus.GRANTED -> Unit
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        val wasEnablingBell = isEnablingBell
        isEnablingBell = false
        if (!wasEnablingBell) return
        if (isGranted) saveMindfulness { copy(isEnabled = true) } else showPermissionMessage()
    }

    private fun showPermissionMessage() {
        sendEffect(
            NotificationSettingsEffect.ShowMessage(
                Res.string.notification_settings_can_quyen_cho_chuong,
                Res.string.notification_settings_mo_cai_dat,
            ),
        )
    }

    private fun saveReminder(change: ReminderSettings.() -> ReminderSettings) {
        val previous = reminder ?: return
        val updated = previous.change()
        reminder = updated
        showReminder(updated)
        viewModelScope.launch {
            saveReminderSettingsUseCase(updated).onFailure { e ->
                log(tag).e(e) { "Save reminder settings failed" }
                reminder = previous
                showReminder(previous)
                sendEffect(NotificationSettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
            }
        }
    }

    private fun saveMindfulness(change: MindfulnessSettings.() -> MindfulnessSettings) {
        val previous = mindfulness ?: return
        val updated = previous.change()
        mindfulness = updated
        updateState {
            copy(isBellEnabled = updated.isEnabled, windowStart = updated.windowStart, windowEnd = updated.windowEnd)
        }
        viewModelScope.launch {
            saveMindfulnessSettingsUseCase(updated)
                .onSuccess { analytics.trackBellScheduleSet(previous, updated) }
                .onFailure { e ->
                    log(tag).e(e) { "Save mindfulness settings failed" }
                    mindfulness = previous
                    updateState {
                        copy(
                            isBellEnabled = previous.isEnabled,
                            windowStart = previous.windowStart,
                            windowEnd = previous.windowEnd,
                        )
                    }
                    sendEffect(NotificationSettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
                }
        }
    }

    private fun LocalTime.minuteOfDay(): Int = hour * MINUTES_PER_HOUR + minute

    private fun Int.toTime(): LocalTime = LocalTime(this / MINUTES_PER_HOUR, this % MINUTES_PER_HOUR)

    companion object {
        const val TIME_STEP_MINUTES = 5
        private const val MINUTES_PER_HOUR = 60
    }
}
