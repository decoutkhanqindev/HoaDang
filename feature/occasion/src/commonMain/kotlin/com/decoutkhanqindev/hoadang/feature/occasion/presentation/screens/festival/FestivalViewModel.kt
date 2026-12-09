package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.untilMidnight
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveCustomOfferingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.RemoveCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalOfferingState
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalReminderState
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_offerings_add_failed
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

@OptIn(ExperimentalCoroutinesApi::class)
class FestivalViewModel(
    private val occasionId: String,
    private val observeOccasionsUseCase: ObserveOccasionsUseCase,
    private val observeOfferingChecklistUseCase: ObserveOfferingChecklistUseCase,
    private val toggleOfferingItemUseCase: ToggleOfferingItemUseCase,
    private val observeCustomOfferingsUseCase: ObserveCustomOfferingsUseCase,
    private val addCustomOfferingUseCase: AddCustomOfferingUseCase,
    private val removeCustomOfferingUseCase: RemoveCustomOfferingUseCase,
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
        is FestivalIntent.Page -> onPageIntent(intent)
        is FestivalIntent.Offering -> onOfferingIntent(intent)
        is FestivalIntent.Reminder -> onReminderIntent(intent)
    }

    private fun onPageIntent(intent: FestivalIntent.Page) = when (intent) {
        is FestivalIntent.Page.NavigateToPrayer -> navigateToPrayer(intent.prayerId)
        FestivalIntent.Page.ShareFestival -> shareFestival()
        FestivalIntent.Page.NavigateBack -> sendEffect(FestivalEffect.Page.NavigateBack)
    }

    private fun onOfferingIntent(intent: FestivalIntent.Offering) = when (intent) {
        is FestivalIntent.Offering.ToggleOffering -> toggleOffering(intent.index)
        is FestivalIntent.Offering.SelectOfferingVariant -> isVegetarian.value = intent.isVegetarian
        FestivalIntent.Offering.ShowAddOffering -> updateOffering { copy(showAddOffering = true, newOfferingName = "") }
        FestivalIntent.Offering.DismissAddOffering -> updateOffering { copy(showAddOffering = false) }
        is FestivalIntent.Offering.ChangeOfferingName ->
            updateOffering { copy(newOfferingName = intent.name.take(AddCustomOfferingUseCase.MAX_LENGTH)) }
        FestivalIntent.Offering.ConfirmAddOffering -> confirmAddOffering()
        is FestivalIntent.Offering.ShowRemoveOffering -> showRemoveOffering(intent.customId)
        FestivalIntent.Offering.DismissRemoveOffering -> updateOffering { copy(showRemoveOffering = false) }
        FestivalIntent.Offering.ConfirmRemoveOffering -> confirmRemoveOffering()
    }

    private fun onReminderIntent(intent: FestivalIntent.Reminder) = when (intent) {
        is FestivalIntent.Reminder.ToggleReminder -> toggleReminder(intent.isEnabled)
        FestivalIntent.Reminder.EnableNotifications -> enableNotifications()
        is FestivalIntent.Reminder.NotificationPermissionResult -> notificationPermissionResult(intent.isGranted)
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
                                tips = found.occasion.tips,
                                offering = offering.copy(hasVegetarianOption = found.occasion.vegetarianOfferings != null),
                                reminder = FestivalReminderState(
                                    isEnabled = settings.occasionEnabled[occasionId] ?: found.occasion.isReminderDefault,
                                    daysBefore = settings.occasionDaysBefore,
                                ),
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
                    val key = offeringKey(vegetarian != null)
                    combine(
                        observeOfferingChecklistUseCase(key, found.date),
                        observeCustomOfferingsUseCase(key),
                    ) { checked, customs ->
                        val builtIn = items.mapIndexed { index, item ->
                            OfferingItemUiModel(index = index, text = item.text, note = item.note, isChecked = index in checked)
                        }
                        val custom = customs.map { item ->
                            OfferingItemUiModel(
                                index = item.checkIndex,
                                text = item.text,
                                note = null,
                                isChecked = item.checkIndex in checked,
                                customId = item.id,
                            )
                        }
                        (vegetarian != null) to builtIn + custom
                    }
                }
                .collectCatching(
                    block = { (isVegetarian, items) -> updateOffering { copy(isVegetarian = isVegetarian, items = items) } },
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
        val key = offeringKey(state.value.offering.isVegetarian)
        viewModelScope.launch {
            toggleOfferingItemUseCase(key, found.date, index)
                .onFailure { e -> log(tag).w(e) { "Toggle offering $index of $key failed" } }
        }
    }

    private fun confirmAddOffering() {
        val name = state.value.offering.newOfferingName
        if (name.isBlank()) return
        val key = offeringKey(state.value.offering.isVegetarian)
        updateOffering { copy(showAddOffering = false) }
        viewModelScope.launch {
            addCustomOfferingUseCase(key, name)
                .onFailure { e ->
                    log(tag).w(e) { "Add custom offering to $key failed" }
                    sendEffect(FestivalEffect.Page.ShowMessage(Res.string.occasion_offerings_add_failed))
                }
        }
    }

    private fun showRemoveOffering(customId: Long) {
        val item = state.value.offering.items.firstOrNull { it.customId == customId } ?: return
        updateOffering { copy(showRemoveOffering = true, removingOffering = item) }
    }

    private fun confirmRemoveOffering() {
        val customId = state.value.offering.removingOffering?.customId ?: return
        val key = offeringKey(state.value.offering.isVegetarian)
        updateOffering { copy(showRemoveOffering = false) }
        viewModelScope.launch {
            removeCustomOfferingUseCase(key, customId)
                .onFailure { e -> log(tag).w(e) { "Remove custom offering $customId of $key failed" } }
        }
    }

    private fun updateOffering(block: FestivalOfferingState.() -> FestivalOfferingState) {
        updateState { copy(offering = offering.block()) }
    }

    private fun toggleReminder(isEnabled: Boolean) {
        viewModelScope.launch {
            toggleOccasionReminderUseCase(occasionId, isEnabled)
                .onFailure { e -> log(tag).w(e) { "Toggle reminder of $occasionId failed" } }
        }
        if (isEnabled && permissionManager.notification.value != PermissionStatus.GRANTED) {
            sendEffect(FestivalEffect.Page.ShowMessage(Res.string.occasion_reminder_needs_permission, Res.string.occasion_enable_notification))
        }
    }

    private fun enableNotifications() {
        when (permissionManager.notification.value) {
            PermissionStatus.DENIED -> sendEffect(FestivalEffect.Reminder.RequestNotificationPermission)
            PermissionStatus.BLOCKED -> sendEffect(FestivalEffect.Reminder.OpenNotificationSettings)
            PermissionStatus.GRANTED -> notificationPermissionResult(isGranted = true)
        }
    }

    private fun notificationPermissionResult(isGranted: Boolean) {
        if (!isGranted) return
        viewModelScope.launch {
            toggleOccasionReminderUseCase(occasionId, isEnabled = true)
                .onSuccess { sendEffect(FestivalEffect.Page.ShowMessage(Res.string.occasion_reminders_enabled)) }
                .onFailure { e -> log(tag).w(e) { "Enable reminder of $occasionId failed" } }
        }
    }

    private fun navigateToPrayer(prayerId: String) {
        val found = instance.value ?: return
        sendEffect(FestivalEffect.Page.NavigateToPrayer(prayerId, found.date.toString()))
    }

    private fun shareFestival() {
        val header = state.value.header ?: return
        sendEffect(
            FestivalEffect.Page.ShareFestival(
                name = header.name,
                weekdayName = header.weekdayName,
                lunarDateText = header.lunarDateText,
                items = state.value.offering.items.map { it.text },
            ),
        )
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(clock.untilMidnight(timeZone()))
                today.value = currentDate()
            }
        }
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    private fun offeringKey(isVegetarian: Boolean): String = if (isVegetarian) "$occasionId$VEGETARIAN_SUFFIX" else occasionId

    companion object {
        const val EVENT_OCCASION_VIEW = "occasion_view"
        const val VEGETARIAN_SUFFIX = ":chay"
    }
}
