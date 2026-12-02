package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.EventStubUiModel

data class MemorialsState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val memorials: List<MemorialCardUiModel> = emptyList(),
    val events: List<EventStubUiModel> = emptyList(),
    val showAddSheet: Boolean = false,
)
