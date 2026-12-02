package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.MemorialHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.OfferingItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel

data class MemorialState(
    val isLoading: Boolean = true,
    val page: MemorialPageState = MemorialPageState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(),
    val delete: MemorialDeleteState = MemorialDeleteState(),
)

data class MemorialPageState(
    val header: MemorialHeaderUiModel? = null,
    val prayerId: String? = null,
    val offerings: List<OfferingItemUiModel> = emptyList(),
    val note: String? = null,
)

data class MemorialDeleteState(
    val showDeleteConfirm: Boolean = false,
)
