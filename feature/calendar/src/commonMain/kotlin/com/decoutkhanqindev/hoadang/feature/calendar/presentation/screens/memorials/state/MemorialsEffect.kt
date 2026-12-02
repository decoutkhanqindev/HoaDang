package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.DeletedItemUiModel

sealed interface MemorialsEffect {
    data object NavigateToDeceasedForm : MemorialsEffect

    data class NavigateToEventForm(val eventId: Long?) : MemorialsEffect

    data class NavigateToMemorial(val deceasedId: Long) : MemorialsEffect

    data object NavigateToCalendar : MemorialsEffect

    data class ShowMessage(val undoToken: Long, val deleted: DeletedItemUiModel) : MemorialsEffect
}
