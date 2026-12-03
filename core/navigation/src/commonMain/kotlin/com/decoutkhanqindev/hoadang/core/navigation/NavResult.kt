package com.decoutkhanqindev.hoadang.core.navigation

sealed interface NavResult {
    data class DeceasedDeleteRequested(val deceasedId: Long) : NavResult

    data class EventDeleteRequested(val eventId: Long) : NavResult

    data class MainTabRequested(val tab: MainTabValue) : NavResult

    data class ShowMessage(val text: String) : NavResult

    data class PortraitCropped(val tmpPath: String) : NavResult
}
