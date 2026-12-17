package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.untilMidnight
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedSaveResult
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetAnniversaryPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveMemorialUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.AddCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveCustomOfferingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.RemoveCustomOfferingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toAnniversaryReminder
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toMemorialHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialOfferingState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialPageState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

@OptIn(ExperimentalCoroutinesApi::class)
class MemorialViewModel(
    private val deceasedId: Long,
    private val observeMemorialUseCase: ObserveMemorialUseCase,
    private val getAnniversaryPrayerUseCase: GetAnniversaryPrayerUseCase,
    private val observeOfferingChecklistUseCase: ObserveOfferingChecklistUseCase,
    private val toggleOfferingItemUseCase: ToggleOfferingItemUseCase,
    private val observeCustomOfferingsUseCase: ObserveCustomOfferingsUseCase,
    private val addCustomOfferingUseCase: AddCustomOfferingUseCase,
    private val removeCustomOfferingUseCase: RemoveCustomOfferingUseCase,
    private val saveDeceasedUseCase: SaveDeceasedUseCase,
    private val portraitManager: PortraitManager,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<MemorialState, MemorialIntent, MemorialEffect>(MemorialState()) {
    private data class PageData(
        val anniversary: Anniversary,
        val prayer: Prayer?,
        val photo: ImageBitmap?,
        val checked: Set<Int>,
        val customOfferings: List<CustomOffering>,
    )

    private var pageJob: Job? = null
    private var today: LocalDate = currentDate()
    private var anniversary: Anniversary? = null
    private var isDeleteRequested = false

    init {
        observePage()
        runClock()
    }

    override fun onIntent(intent: MemorialIntent) = when (intent) {
        is MemorialIntent.Page -> onPageIntent(intent)
        is MemorialIntent.Offering -> onOfferingIntent(intent)
        is MemorialIntent.Reminder -> onReminderIntent(intent)
        is MemorialIntent.Delete -> onDeleteIntent(intent)
    }

    private fun onPageIntent(intent: MemorialIntent.Page) = when (intent) {
        MemorialIntent.Page.NavigateToPrayer -> navigateToPrayer()
        MemorialIntent.Page.NavigateToEdit -> sendEffect(MemorialEffect.Page.NavigateToEdit(deceasedId))
        MemorialIntent.Page.NavigateBack -> sendEffect(MemorialEffect.Page.NavigateBack())
        MemorialIntent.Page.TickClock -> tickClock()
    }

    private fun onOfferingIntent(intent: MemorialIntent.Offering) = when (intent) {
        is MemorialIntent.Offering.ToggleOffering -> toggleOffering(intent.index)
        MemorialIntent.Offering.ShowAddOffering -> updateOffering { copy(showAddOffering = true, newOfferingName = "") }
        MemorialIntent.Offering.DismissAddOffering -> updateOffering { copy(showAddOffering = false) }
        is MemorialIntent.Offering.ChangeOfferingName ->
            updateOffering { copy(newOfferingName = intent.name.take(AddCustomOfferingUseCase.MAX_LENGTH)) }
        MemorialIntent.Offering.ConfirmAddOffering -> confirmAddOffering()
        is MemorialIntent.Offering.ShowRemoveOffering -> showRemoveOffering(intent.customId)
        MemorialIntent.Offering.DismissRemoveOffering -> updateOffering { copy(showRemoveOffering = false) }
        MemorialIntent.Offering.ConfirmRemoveOffering -> confirmRemoveOffering()
    }

    private fun onReminderIntent(intent: MemorialIntent.Reminder) = when (intent) {
        MemorialIntent.Reminder.ShowReminderSheet -> showReminderSheet()
        MemorialIntent.Reminder.DismissReminderSheet -> updateState { copy(reminder = reminder.copy(isVisible = false)) }
        is MemorialIntent.Reminder.ChangeReminderDays -> updateState {
            copy(reminder = reminder.copy(daysBefore = intent.days.coerceIn(MIN_DAYS_BEFORE, MAX_DAYS_BEFORE)))
        }
        is MemorialIntent.Reminder.ChangeReminderTime -> updateState { copy(reminder = reminder.copy(minuteOfDay = intent.minuteOfDay)) }
        is MemorialIntent.Reminder.ToggleEveningReminder -> updateState {
            copy(reminder = reminder.copy(isEveningEnabled = intent.isEnabled))
        }
        MemorialIntent.Reminder.ConfirmReminder -> confirmReminder()
    }

    private fun onDeleteIntent(intent: MemorialIntent.Delete) = when (intent) {
        MemorialIntent.Delete.ShowDeleteConfirm -> updateState { copy(delete = delete.copy(showDeleteConfirm = true)) }
        MemorialIntent.Delete.DismissDeleteConfirm -> updateState { copy(delete = delete.copy(showDeleteConfirm = false)) }
        MemorialIntent.Delete.ConfirmDelete -> confirmDelete()
    }

    private fun confirmDelete() {
        if (!state.value.delete.showDeleteConfirm) return
        isDeleteRequested = true
        updateState { copy(delete = delete.copy(showDeleteConfirm = false)) }
        sendEffect(MemorialEffect.Delete.RequestDelete(deceasedId))
    }

    private fun observePage() {
        pageJob?.cancel()
        pageJob = viewModelScope.launch {
            observeMemorialUseCase(deceasedId, today)
                .flatMapLatest { found ->
                    if (found == null) {
                        flowOf(null)
                    } else {
                        val prayer = getAnniversaryPrayerUseCase(found.kind)
                            .onFailure { e -> log(tag).w(e) { "Read the prayer of ${found.kind} failed" } }
                            .getOrNull()
                        val photo = found.deceased.photoPath?.let { portraitManager.load(it) }
                        val key = Deceased.offeringKey(deceasedId)
                        combine(
                            observeOfferingChecklistUseCase(key, found.nextDate),
                            observeCustomOfferingsUseCase(key),
                        ) { checked, customs -> PageData(found, prayer, photo, checked, customs) }
                    }
                }
                .collectCatching(
                    block = { data -> if (data == null) closeMissingPage() else showPage(data) },
                    catch = { e ->
                        log(tag).w(e) { "Observe memorial $deceasedId failed" }
                        updateState { copy(isLoading = false) }
                    },
                )
        }
    }

    private fun showPage(data: PageData) {
        anniversary = data.anniversary
        val builtIn = data.prayer?.offerings.orEmpty().mapIndexed { index, item ->
            OfferingItemUiModel(index = index, text = item.text, isChecked = index in data.checked)
        }
        val custom = data.customOfferings.map { item ->
            OfferingItemUiModel(index = item.checkIndex, text = item.text, isChecked = item.checkIndex in data.checked, customId = item.id)
        }
        val offerings = builtIn + custom
        updateState {
            copy(
                isLoading = false,
                page = MemorialPageState(
                    header = data.anniversary.toMemorialHeaderUiModel(data.photo),
                    prayerId = data.prayer?.id,
                    offerings = offerings,
                    note = data.anniversary.deceased.note,
                ),
            )
        }
    }

    private fun closeMissingPage() {
        anniversary = null
        if (!isDeleteRequested) sendEffect(MemorialEffect.Page.NavigateBack(isMissing = true))
    }

    private fun navigateToPrayer() {
        val found = anniversary ?: return
        val prayerId = state.value.page.prayerId ?: return
        sendEffect(MemorialEffect.Page.NavigateToPrayer(prayerId, found.nextDate.toString(), deceasedId))
    }

    private fun toggleOffering(index: Int) {
        val found = anniversary ?: return
        viewModelScope.launchNonCancellable {
            toggleOfferingItemUseCase(Deceased.offeringKey(deceasedId), found.nextDate, index)
                .onFailure { e -> log(tag).w(e) { "Toggle offering $index of deceased $deceasedId failed" } }
        }
    }

    private fun confirmAddOffering() {
        val name = state.value.offering.newOfferingName
        if (name.isBlank()) return
        updateOffering { copy(showAddOffering = false) }
        viewModelScope.launchNonCancellable {
            addCustomOfferingUseCase(Deceased.offeringKey(deceasedId), name)
                .onFailure { e ->
                    log(tag).w(e) { "Add custom offering to deceased $deceasedId failed" }
                    sendEffect(MemorialEffect.Offering.ShowMessage)
                }
        }
    }

    private fun showRemoveOffering(customId: Long) {
        val item = state.value.page.offerings.firstOrNull { it.customId == customId } ?: return
        updateOffering { copy(showRemoveOffering = true, removingOffering = item) }
    }

    private fun confirmRemoveOffering() {
        val customId = state.value.offering.removingOffering?.customId ?: return
        updateOffering { copy(showRemoveOffering = false) }
        viewModelScope.launchNonCancellable {
            removeCustomOfferingUseCase(Deceased.offeringKey(deceasedId), customId)
                .onFailure { e -> log(tag).w(e) { "Remove custom offering $customId of deceased $deceasedId failed" } }
        }
    }

    private fun updateOffering(block: MemorialOfferingState.() -> MemorialOfferingState) {
        updateState { copy(offering = offering.block()) }
    }

    private fun showReminderSheet() {
        val found = anniversary ?: return
        val sheet = found.deceased.reminder.toReminderSheetUiModel(found.nextDate, today)
        updateState { copy(reminder = sheet.copy(isVisible = true)) }
    }

    private fun confirmReminder() {
        val found = anniversary ?: return
        val sheet = state.value.reminder
        val deceased = found.deceased
        val newReminder = sheet.toAnniversaryReminder(deceased.reminder)
        updateState { copy(reminder = reminder.copy(isVisible = false)) }
        if (newReminder == deceased.reminder) return
        viewModelScope.launchNonCancellable {
            saveDeceasedUseCase(deceased.toInput(newReminder), today)
                .onSuccess { result ->
                    when (result) {
                        is DeceasedSaveResult.Saved -> sendEffect(MemorialEffect.Reminder.ShowMessage)
                        is DeceasedSaveResult.Invalid -> log(tag).w { "Reminder of deceased $deceasedId rejected: ${result.errors}" }
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Save reminder of deceased $deceasedId failed" } }
        }
    }

    private fun Deceased.toInput(reminder: AnniversaryReminder): DeceasedInput = DeceasedInput(
        id = id,
        fullName = fullName,
        relation = relation,
        customRelation = customRelation,
        deathDate = deathDate,
        photoPath = photoPath,
        note = note,
        reminder = reminder,
    )

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(clock.untilMidnight(timeZone()))
                tickClock()
            }
        }
    }

    private fun tickClock() {
        val date = currentDate()
        if (date == today) return
        today = date
        observePage()
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    companion object {
        const val MIN_DAYS_BEFORE = 1
        const val MAX_DAYS_BEFORE = 30
    }
}
