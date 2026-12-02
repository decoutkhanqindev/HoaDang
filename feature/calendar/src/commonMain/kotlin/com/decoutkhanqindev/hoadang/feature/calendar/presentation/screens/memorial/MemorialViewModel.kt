package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.untilMidnight
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedSaveResult
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.GetAnniversaryPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveMemorialUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.SaveDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOfferingChecklistUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ToggleOfferingItemUseCase
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.toMemorialHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialPageState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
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
    )

    private var pageJob: Job? = null
    private var today: LocalDate = currentDate()
    private var anniversary: Anniversary? = null

    init {
        observePage()
        runClock()
    }

    override fun onIntent(intent: MemorialIntent) = when (intent) {
        is MemorialIntent.Page -> onPageIntent(intent)
        is MemorialIntent.Reminder -> onReminderIntent(intent)
        is MemorialIntent.Delete -> onDeleteIntent(intent)
    }

    private fun onPageIntent(intent: MemorialIntent.Page) = when (intent) {
        MemorialIntent.Page.NavigateToPrayer -> navigateToPrayer()
        is MemorialIntent.Page.ToggleOffering -> toggleOffering(intent.index)
        MemorialIntent.Page.NavigateToEdit -> sendEffect(MemorialEffect.Page.NavigateToEdit(deceasedId))
        MemorialIntent.Page.NavigateBack -> sendEffect(MemorialEffect.Page.NavigateBack)
        MemorialIntent.Page.TickClock -> tickClock()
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
                        observeOfferingChecklistUseCase(Deceased.offeringKey(deceasedId), found.nextDate)
                            .map { checked -> PageData(found, prayer, photo, checked) }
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
        val offerings = data.prayer?.offerings.orEmpty().mapIndexed { index, item ->
            OfferingItemUiModel(index = index, text = item.text, isChecked = index in data.checked)
        }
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
        sendEffect(MemorialEffect.Page.NavigateBack)
    }

    private fun navigateToPrayer() {
        val found = anniversary ?: return
        val prayerId = state.value.page.prayerId ?: return
        sendEffect(MemorialEffect.Page.NavigateToPrayer(prayerId, found.nextDate.toString(), deceasedId))
    }

    private fun toggleOffering(index: Int) {
        val found = anniversary ?: return
        viewModelScope.launch(NonCancellable) {
            toggleOfferingItemUseCase(Deceased.offeringKey(deceasedId), found.nextDate, index)
                .onFailure { e -> log(tag).w(e) { "Toggle offering $index of deceased $deceasedId failed" } }
        }
    }

    private fun showReminderSheet() {
        val found = anniversary ?: return
        val saved = found.deceased.reminder
        updateState {
            copy(
                reminder = ReminderSheetUiModel(
                    isVisible = true,
                    daysBefore = saved.daysBefore,
                    minuteOfDay = saved.time.hour * 60 + saved.time.minute,
                    isEveningEnabled = saved.isEveningBeforeEnabled,
                    eveningMinuteOfDay = saved.eveningTime.hour * 60 + saved.eveningTime.minute,
                    nextDate = found.nextDate,
                    today = today,
                ),
            )
        }
    }

    private fun confirmReminder() {
        val found = anniversary ?: return
        val sheet = state.value.reminder
        val deceased = found.deceased
        val newReminder = deceased.reminder.copy(
            daysBefore = sheet.daysBefore,
            time = LocalTime(sheet.minuteOfDay / 60, sheet.minuteOfDay % 60),
            isEveningBeforeEnabled = sheet.isEveningEnabled ?: deceased.reminder.isEveningBeforeEnabled,
        )
        updateState { copy(reminder = reminder.copy(isVisible = false)) }
        if (newReminder == deceased.reminder) return
        viewModelScope.launch(NonCancellable) {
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
