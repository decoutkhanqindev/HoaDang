package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state

sealed interface MemorialsIntent {
    data object ShowAddSheet : MemorialsIntent

    data object DismissAddSheet : MemorialsIntent

    data object NavigateToDeceasedForm : MemorialsIntent

    data class NavigateToEventForm(val eventId: Long? = null) : MemorialsIntent

    data class NavigateToMemorial(val deceasedId: Long) : MemorialsIntent

    data object NavigateToCalendar : MemorialsIntent

    data class DeleteMemorial(val deceasedId: Long) : MemorialsIntent

    data class DeleteEvent(val eventId: Long) : MemorialsIntent

    data class UndoToastResult(val undoToken: Long, val isUndone: Boolean) : MemorialsIntent

    data object Retry : MemorialsIntent

    data object TickClock : MemorialsIntent
}
