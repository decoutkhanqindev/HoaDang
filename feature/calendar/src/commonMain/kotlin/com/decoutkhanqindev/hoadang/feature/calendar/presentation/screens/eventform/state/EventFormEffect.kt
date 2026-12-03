package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state

sealed interface EventFormEffect {
    sealed interface Form : EventFormEffect {
        data class NavigateBack(val message: Message? = null) : Form

        data class RequestDelete(val eventId: Long) : Form

        data class ShowMessage(val message: Message) : Form

        enum class Message { SAVED, ITEM_MISSING, SAVE_FAILED }
    }
}
