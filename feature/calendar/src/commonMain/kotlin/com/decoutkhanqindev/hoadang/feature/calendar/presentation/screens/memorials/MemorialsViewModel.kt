package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.untilMidnight
import com.decoutkhanqindev.hoadang.core.domain.model.DeletedDeceased
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeleteDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeletePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObservePersonalEventsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestoreDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestorePersonalEventUseCase
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toMemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toRelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.DeletedItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.toEventStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class MemorialsViewModel(
    private val observeAnniversariesUseCase: ObserveAnniversariesUseCase,
    private val observePersonalEventsUseCase: ObservePersonalEventsUseCase,
    private val deleteDeceasedUseCase: DeleteDeceasedUseCase,
    private val restoreDeceasedUseCase: RestoreDeceasedUseCase,
    private val deletePersonalEventUseCase: DeletePersonalEventUseCase,
    private val restorePersonalEventUseCase: RestorePersonalEventUseCase,
    private val portraitManager: PortraitManager,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<MemorialsState, MemorialsIntent, MemorialsEffect>(MemorialsState()) {
    private sealed interface UndoSnapshot {
        data class Deceased(val deleted: DeletedDeceased) : UndoSnapshot

        data class Event(val event: PersonalEvent) : UndoSnapshot
    }

    private var listJob: Job? = null
    private var today: LocalDate = currentDate()
    private var lastUndoToken = 0L
    private val undoSnapshots = mutableMapOf<Long, UndoSnapshot>()

    init {
        observeList()
        runClock()
    }

    override fun onIntent(intent: MemorialsIntent) = when (intent) {
        MemorialsIntent.ShowAddSheet -> updateState { copy(showAddSheet = true) }
        MemorialsIntent.DismissAddSheet -> updateState { copy(showAddSheet = false) }
        MemorialsIntent.NavigateToDeceasedForm -> {
            updateState { copy(showAddSheet = false) }
            sendEffect(MemorialsEffect.NavigateToDeceasedForm)
        }
        is MemorialsIntent.NavigateToEventForm -> {
            updateState { copy(showAddSheet = false) }
            sendEffect(MemorialsEffect.NavigateToEventForm(intent.eventId))
        }
        is MemorialsIntent.NavigateToMemorial -> sendEffect(MemorialsEffect.NavigateToMemorial(intent.deceasedId))
        MemorialsIntent.NavigateToCalendar -> sendEffect(MemorialsEffect.NavigateToCalendar)
        is MemorialsIntent.DeleteMemorial -> deleteDeceased(intent.deceasedId)
        is MemorialsIntent.DeleteEvent -> deleteEvent(intent.eventId)
        is MemorialsIntent.UndoToastResult -> undoToastResult(intent.undoToken, intent.isUndone)
        MemorialsIntent.Retry -> {
            updateState { copy(isLoading = true, hasError = false) }
            observeList()
        }
        MemorialsIntent.TickClock -> tickClock()
    }

    private fun observeList() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            combine(
                observeAnniversariesUseCase(today).map { anniversaries ->
                    anniversaries.map { anniversary ->
                        val photo = anniversary.deceased.photoPath?.let { portraitManager.load(it, CARD_PHOTO_EDGE_PX) }
                        anniversary.toMemorialCardUiModel(photo)
                    }
                },
                observePersonalEventsUseCase(today).map { events -> events.map { it.toEventStubUiModel() } },
            ) { memorials, events -> memorials to events }
                .collectCatching(
                    block = { (memorials, events) ->
                        updateState { copy(isLoading = false, hasError = false, memorials = memorials, events = events) }
                    },
                    catch = { e ->
                        log(tag).w(e) { "Observe memorials and events failed" }
                        updateState { copy(isLoading = false, hasError = true) }
                    },
                )
        }
    }

    private fun deleteDeceased(deceasedId: Long) {
        viewModelScope.launchNonCancellable {
            deleteDeceasedUseCase(deceasedId)
                .onSuccess { deleted ->
                    val deceased = deleted.deceased
                    val token = keepForUndo(UndoSnapshot.Deceased(deleted))
                    val item = DeletedItemUiModel.Deceased(deceased.relation.toRelationValue(), deceased.customRelation, deceased.fullName)
                    sendEffect(MemorialsEffect.ShowMessage(token, item))
                }
                .onFailure { e -> log(tag).w(e) { "Delete deceased $deceasedId failed" } }
        }
    }

    private fun deleteEvent(eventId: Long) {
        viewModelScope.launchNonCancellable {
            deletePersonalEventUseCase(eventId)
                .onSuccess { event ->
                    val token = keepForUndo(UndoSnapshot.Event(event))
                    sendEffect(MemorialsEffect.ShowMessage(token, DeletedItemUiModel.Event))
                }
                .onFailure { e -> log(tag).w(e) { "Delete event $eventId failed" } }
        }
    }

    private fun keepForUndo(snapshot: UndoSnapshot): Long {
        lastUndoToken += 1
        undoSnapshots[lastUndoToken] = snapshot
        return lastUndoToken
    }

    private fun undoToastResult(undoToken: Long, isUndone: Boolean) {
        val snapshot = undoSnapshots.remove(undoToken) ?: return
        viewModelScope.launchNonCancellable {
            when (snapshot) {
                is UndoSnapshot.Deceased -> if (isUndone) {
                    restoreDeceasedUseCase(snapshot.deleted)
                        .onFailure { e -> log(tag).w(e) { "Restore deceased ${snapshot.deleted.deceased.id} failed" } }
                } else {
                    snapshot.deleted.trashPhotoPath?.let { portraitManager.delete(it) }
                }
                is UndoSnapshot.Event -> if (isUndone) {
                    restorePersonalEventUseCase(snapshot.event)
                        .onFailure { e -> log(tag).w(e) { "Restore event ${snapshot.event.id} failed" } }
                }
            }
        }
    }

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
        observeList()
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    companion object {
        const val CARD_PHOTO_EDGE_PX = 240
    }
}
