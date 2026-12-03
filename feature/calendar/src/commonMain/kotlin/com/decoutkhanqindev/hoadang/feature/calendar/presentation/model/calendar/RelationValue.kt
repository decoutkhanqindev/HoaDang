package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_father
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_maternal_grandfather
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_maternal_grandmother
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_mother
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_paternal_grandfather
import com.decoutkhanqindev.hoadang.feature.calendar.resources.calendar_relation_paternal_grandmother
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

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

fun RelationValue.toRelation(): Relation = when (this) {
    RelationValue.PATERNAL_GRANDFATHER -> Relation.PATERNAL_GRANDFATHER
    RelationValue.PATERNAL_GRANDMOTHER -> Relation.PATERNAL_GRANDMOTHER
    RelationValue.MATERNAL_GRANDFATHER -> Relation.MATERNAL_GRANDFATHER
    RelationValue.MATERNAL_GRANDMOTHER -> Relation.MATERNAL_GRANDMOTHER
    RelationValue.FATHER -> Relation.FATHER
    RelationValue.MOTHER -> Relation.MOTHER
    RelationValue.OTHER -> Relation.OTHER
}

fun RelationValue.labelRes(): StringResource? = when (this) {
    RelationValue.PATERNAL_GRANDFATHER -> Res.string.calendar_relation_paternal_grandfather
    RelationValue.PATERNAL_GRANDMOTHER -> Res.string.calendar_relation_paternal_grandmother
    RelationValue.MATERNAL_GRANDFATHER -> Res.string.calendar_relation_maternal_grandfather
    RelationValue.MATERNAL_GRANDMOTHER -> Res.string.calendar_relation_maternal_grandmother
    RelationValue.FATHER -> Res.string.calendar_relation_father
    RelationValue.MOTHER -> Res.string.calendar_relation_mother
    RelationValue.OTHER -> null
}

@Composable
fun relationLabel(relation: RelationValue, customRelation: String?, fallback: String): String =
    relation.labelRes()?.let { stringResource(it) } ?: customRelation?.takeIf { it.isNotBlank() } ?: fallback

suspend fun relationLabelText(relation: RelationValue, customRelation: String?, fallback: String): String =
    relation.labelRes()?.let { getString(it) } ?: customRelation?.takeIf { it.isNotBlank() } ?: fallback
