package com.decoutkhanqindev.hoadang.core.domain.model

sealed interface FilledBlock {
    data class Text(val text: String) : FilledBlock

    data class Value(val field: PrayerField, val text: String) : FilledBlock

    data class RelationValue(val relation: Relation, val customRelation: String?) : FilledBlock

    data class Missing(val field: PrayerField) : FilledBlock
}
