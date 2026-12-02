package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue

sealed interface DeletedItemUiModel {
    data class Deceased(
        val relation: RelationValue,
        val customRelation: String?,
        val fullName: String,
    ) : DeletedItemUiModel

    data object Event : DeletedItemUiModel
}
