package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.domain.model.Relation

enum class RelationValue {
    PATERNAL_GRANDFATHER,
    PATERNAL_GRANDMOTHER,
    MATERNAL_GRANDFATHER,
    MATERNAL_GRANDMOTHER,
    FATHER,
    MOTHER,
    OTHER,
}

fun Relation.toRelationValue(): RelationValue = when (this) {
    Relation.PATERNAL_GRANDFATHER -> RelationValue.PATERNAL_GRANDFATHER
    Relation.PATERNAL_GRANDMOTHER -> RelationValue.PATERNAL_GRANDMOTHER
    Relation.MATERNAL_GRANDFATHER -> RelationValue.MATERNAL_GRANDFATHER
    Relation.MATERNAL_GRANDMOTHER -> RelationValue.MATERNAL_GRANDMOTHER
    Relation.FATHER -> RelationValue.FATHER
    Relation.MOTHER -> RelationValue.MOTHER
    Relation.OTHER -> RelationValue.OTHER
}
