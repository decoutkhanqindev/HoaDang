package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state

sealed interface DeceasedFormEffect {
    sealed interface Form : DeceasedFormEffect {
        data class NavigateToMemorial(val deceasedId: Long, val reminderDays: Int) : Form

        data class NavigateBack(val message: Message? = null) : Form

        data class ShowMessage(val message: Message) : Form

        enum class Message { SAVED, ITEM_MISSING, SAVE_FAILED }
    }
}
