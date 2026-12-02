package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.PrayerLinkUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival.toHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_enable_notification
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminder_needs_permission
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_reminders_enabled
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class FestivalViewModel(
    private val occasionId: String,
    private val observeOccasionsUseCase: ObserveOccasionsUseCase,
    private val observeOfferingChecklistUseCase: ObserveOfferingChecklistUseCase,
    private val toggleOfferingItemUseCase: ToggleOfferingItemUseCase,
    private val getPrayersByIdsUseCase: GetPrayersByIdsUseCase,
    private val observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    private val toggleOccasionReminderUseCase: ToggleOccasionReminderUseCase,
    private val permissionManager: PermissionManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<FestivalState, FestivalIntent, FestivalEffect>(FestivalState()) {
    private val today = MutableStateFlow(currentDate())
    private val isVegetarian = MutableStateFlow(false)
    private val instance = MutableStateFlow<OccasionInstance?>(null)
    private var loadedPrayerIds: List<String>? = null
    private var hasTrackedView = false

    init {
        observeOccasion()
        observeOfferings()
        runClock()
    }

    override fun onIntent(intent: FestivalIntent) = when (intent) {
        is FestivalIntent.ToggleOffering -> toggleOffering(intent.index)
        is FestivalIntent.SelectOfferingVariant -> isVegetarian.value = intent.isVegetarian
        is FestivalIntent.ToggleReminder -> toggleReminder(intent.isEnabled)
        FestivalIntent.EnableNotifications -> enableNotifications()
        is FestivalIntent.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
        is FestivalIntent.NavigateToPrayer -> navigateToPrayer(intent.prayerId)
        FestivalIntent.ShareFestival -> shareFestival()
        FestivalIntent.NavigateBack -> sendEffect(FestivalEffect.NavigateBack)
    }

    private fun observeOccasion() {
        viewModelScope.launch {
            today
                .flatMapLatest { day ->
                    observeOccasionsUseCase(day).map { instances ->
                        instances.filter { it.occasion.id == occasionId && it.daysLeft >= 0 }.minByOrNull { it.date }
                    }
                }
                .distinctUntilChanged()
                .combine(observeReminderSettingsUseCase()) { found, settings -> found to settings }
                .collectCatching(
                    block = { (found, settings) ->
                        if (found == null) {
                            updateState { copy(isLoading = false, hasError = true) }
                            return@collectCatching
                        }
                        instance.value = found
                        trackView(found)
                        loadPrayers(found.occasion.prayerIds)
                        updateState {
                            copy(
                                isLoading = false,
                                hasError = false,
                                header = found.toHeaderUiModel(),
                                hasVegetarianOption = found.occasion.vegetarianOfferings != null,
                                tips = found.occasion.tips,
                                isReminderEnabled = settings.occasionEnabled[occasionId] ?: found.occasion.isReminderDefault,
                                reminderDaysBefore = settings.occasionDaysBefore,
                            )
                        }
                    },
                    catch = { e ->
                        log(tag).w(e) { "Observe occasion $occasionId failed" }
                        updateState { copy(isLoading = false, hasError = true) }
                    },
                )
        }
    }

    private fun observeOfferings() {
        viewModelScope.launch {
            combine(instance.filterNotNull(), isVegetarian) { found, isVegetarian -> found to isVegetarian }
                .flatMapLatest { (found, isVegetarian) ->
                    val vegetarian = found.occasion.vegetarianOfferings.takeIf { isVegetarian }
                    val items = vegetarian ?: found.occasion.offerings
                    observeOfferingChecklistUseCase(offeringKey(vegetarian != null), found.date).map { checked ->
                        (vegetarian != null) to items.mapIndexed { index, item ->
                            OfferingItemUiModel(index = index, text = item.text, note = item.note, isChecked = index in checked)
                        }
                    }
                }
                .collectCatching(
                    block = { (isVegetarian, offerings) -> updateState { copy(isVegetarian = isVegetarian, offerings = offerings) } },
                    catch = { e -> log(tag).w(e) { "Observe offerings of $occasionId failed" } },
                )
        }
    }

    private suspend fun loadPrayers(ids: List<String>) {
        if (ids == loadedPrayerIds) return
        getPrayersByIdsUseCase(ids)
            .onSuccess { prayers ->
                loadedPrayerIds = ids
                updateState { copy(prayers = prayers.map { PrayerLinkUiModel(prayerId = it.id, title = it.title, minutes = it.minutes) }) }
            }
            .onFailure { e -> log(tag).w(e) { "Read prayers of $occasionId failed" } }
    }

    private fun trackView(found: OccasionInstance) {
        if (hasTrackedView) return
        hasTrackedView = true
        analytics.track(EVENT_OCCASION_VIEW, mapOf("occasion_id" to occasionId, "days_to_occasion" to found.daysLeft))
    }

    private fun toggleOffering(index: Int) {
        val found = instance.value ?: return
        val key = offeringKey(state.value.isVegetarian)
        viewModelScope.launch {
            toggleOfferingItemUseCase(key, found.date, index)
                .onFailure { e -> log(tag).w(e) { "Toggle offering $index of $key failed" } }
        }
    }

    private fun toggleReminder(isEnabled: Boolean) {
        viewModelScope.launch {
            toggleOccasionReminderUseCase(occasionId, isEnabled)
                .onFailure { e -> log(tag).w(e) { "Toggle reminder of $occasionId failed" } }
        }
        if (isEnabled && permissionManager.notification.value != PermissionStatus.GRANTED) {
            sendEffect(FestivalEffect.ShowMessage(Res.string.occasion_reminder_needs_permission, Res.string.occasion_enable_notification))
        }
    }

    private fun enableNotifications() {
        when (permissionManager.notification.value) {
            PermissionStatus.DENIED -> sendEffect(FestivalEffect.RequestNotificationPermission)
            PermissionStatus.BLOCKED -> sendEffect(FestivalEffect.OpenNotificationSettings)
            PermissionStatus.GRANTED -> notificationPermissionResult(isGranted = true)
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        if (!isGranted) return
        viewModelScope.launch {
            toggleOccasionReminderUseCase(occasionId, isEnabled = true)
                .onSuccess { sendEffect(FestivalEffect.ShowMessage(Res.string.occasion_reminders_enabled)) }
                .onFailure { e -> log(tag).w(e) { "Enable reminder of $occasionId failed" } }
        }
    }

    private fun navigateToPrayer(prayerId: String) {
        val found = instance.value ?: return
        sendEffect(FestivalEffect.NavigateToPrayer(prayerId, found.date.toString()))
    }

    private fun shareFestival() {
        val header = state.value.header ?: return
        sendEffect(
            FestivalEffect.ShareFestival(
                name = header.name,
                weekdayName = header.weekdayName,
                lunarDateText = header.lunarDateText,
                items = state.value.offerings.map { it.text },
            ),
        )
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(untilMidnight())
                today.value = currentDate()
            }
        }
    }

    private fun untilMidnight(): Duration {
        val instant = clock.now()
        val zone = timeZone()
        return instant.toLocalDateTime(zone).date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone) - instant
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    private fun offeringKey(isVegetarian: Boolean): String = if (isVegetarian) "$occasionId$VEGETARIAN_SUFFIX" else occasionId

    companion object {
        const val EVENT_OCCASION_VIEW = "occasion_view"
        const val VEGETARIAN_SUFFIX = ":chay"
    }
}
