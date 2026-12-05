package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.FilledBlock
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_father
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_maternal_grandfather
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_maternal_grandmother
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_mother
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_paternal_grandfather
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_paternal_grandmother
import org.jetbrains.compose.resources.StringResource

sealed interface PrayerBlockUiModel {
    data class Text(val text: String) : PrayerBlockUiModel

    data class Fill(val text: String) : PrayerBlockUiModel

    data object Relation : PrayerBlockUiModel

    data object Missing : PrayerBlockUiModel
}

data class PrayerParagraphUiModel(val blocks: List<PrayerBlockUiModel>) {
    fun plainText(relation: String): String = blocks.joinToString("") { block ->
        when (block) {
            is PrayerBlockUiModel.Text -> block.text
            is PrayerBlockUiModel.Fill -> block.text
            PrayerBlockUiModel.Relation -> relation
            PrayerBlockUiModel.Missing -> MISSING
        }
    }

    fun templateText(): String = blocks.joinToString("") { block ->
        if (block is PrayerBlockUiModel.Text) block.text else MISSING
    }

    companion object {
        const val MISSING = "…"
    }
}

fun List<FilledBlock>.toParagraphs(): List<PrayerParagraphUiModel> {
    val paragraphs = mutableListOf<PrayerParagraphUiModel>()
    var current = mutableListOf<PrayerBlockUiModel>()
    fun closeParagraph() {
        val blocks = current.trimmed()
        if (blocks.isNotEmpty()) paragraphs += PrayerParagraphUiModel(blocks)
        current = mutableListOf()
    }
    forEach { block ->
        when (block) {
            is FilledBlock.Text -> block.text.split('\n').forEachIndexed { index, line ->
                if (index > 0) closeParagraph()
                if (line.isNotEmpty()) current += PrayerBlockUiModel.Text(line)
            }
            is FilledBlock.Value -> current += PrayerBlockUiModel.Fill(block.text)
            is FilledBlock.RelationValue -> current += block.toBlock()
            is FilledBlock.Missing -> current += PrayerBlockUiModel.Missing
        }
    }
    closeParagraph()
    return paragraphs
}

fun List<FilledBlock>.relationLabel(): StringResource? =
    firstNotNullOfOrNull { (it as? FilledBlock.RelationValue)?.relation?.label() }

private fun FilledBlock.RelationValue.toBlock(): PrayerBlockUiModel {
    if (relation != Relation.OTHER) return PrayerBlockUiModel.Relation
    return customRelation?.trim()?.takeIf { it.isNotEmpty() }?.let(PrayerBlockUiModel::Fill) ?: PrayerBlockUiModel.Missing
}

private fun Relation.label(): StringResource? = when (this) {
    Relation.PATERNAL_GRANDFATHER -> Res.string.prayer_relation_paternal_grandfather
    Relation.PATERNAL_GRANDMOTHER -> Res.string.prayer_relation_paternal_grandmother
    Relation.MATERNAL_GRANDFATHER -> Res.string.prayer_relation_maternal_grandfather
    Relation.MATERNAL_GRANDMOTHER -> Res.string.prayer_relation_maternal_grandmother
    Relation.FATHER -> Res.string.prayer_relation_father
    Relation.MOTHER -> Res.string.prayer_relation_mother
    Relation.OTHER -> null
}

private fun List<PrayerBlockUiModel>.trimmed(): List<PrayerBlockUiModel> {
    val blocks = toMutableList()
    val first = blocks.firstOrNull()
    if (first is PrayerBlockUiModel.Text) blocks[0] = PrayerBlockUiModel.Text(first.text.trimStart())
    val last = blocks.lastOrNull()
    if (last is PrayerBlockUiModel.Text) blocks[blocks.lastIndex] = PrayerBlockUiModel.Text(last.text.trimEnd())
    return blocks.filterNot { it is PrayerBlockUiModel.Text && it.text.isEmpty() }
}
