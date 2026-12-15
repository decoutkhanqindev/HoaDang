package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state

sealed interface MemorialEffect {
    sealed interface Page : MemorialEffect {
        data class NavigateToPrayer(val prayerId: String, val dateIso: String, val deceasedId: Long) : Page

        data class NavigateToEdit(val deceasedId: Long) : Page

        data class NavigateBack(val isMissing: Boolean = false) : Page
    }

    sealed interface Offering : MemorialEffect {
        data object ShowMessage : Offering
    }

    sealed interface Reminder : MemorialEffect {
        data object ShowMessage : Reminder
    }

    sealed interface Delete : MemorialEffect {
        data class RequestDelete(val deceasedId: Long) : Delete
    }
}
