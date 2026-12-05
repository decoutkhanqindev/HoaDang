package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.FilledBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerBlockUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.relationLabel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toParagraphs
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_relation_father
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PrayerParagraphUiModelTest {
    @Test
    fun `text is split into paragraphs on new lines with the ends trimmed and empty lines dropped`() {
        val paragraphs = listOf(
            FilledBlock.Text("  Đoạn một  \n\n Đoạn hai, ngày "),
            FilledBlock.Value(PrayerField.LUNAR_DATE, "rằm tháng 11"),
            FilledBlock.Text(" \n   \nĐoạn ba\n"),
        ).toParagraphs()

        assertEquals(
            listOf(
                PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Đoạn một"))),
                PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Đoạn hai, ngày "), PrayerBlockUiModel.Fill("rằm tháng 11"))),
                PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Đoạn ba"))),
            ),
            paragraphs,
        )
    }

    @Test
    fun `a known relation uses its label and another relation uses the custom text or stays missing`() {
        val father = listOf(FilledBlock.RelationValue(Relation.FATHER, null))
        assertEquals(listOf(PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Relation))), father.toParagraphs())
        assertEquals(Res.string.prayer_relation_father, father.relationLabel())

        val custom = listOf(FilledBlock.RelationValue(Relation.OTHER, " Chú "))
        assertEquals(listOf(PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Fill("Chú")))), custom.toParagraphs())
        assertNull(custom.relationLabel())

        val blank = listOf(FilledBlock.RelationValue(Relation.OTHER, " "), FilledBlock.Missing(PrayerField.DECEASED_NAME))
        assertEquals(
            listOf(PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Missing, PrayerBlockUiModel.Missing))),
            blank.toParagraphs(),
        )
    }

    @Test
    fun `plain text fills every slot while template text hides them`() {
        val paragraph = PrayerParagraphUiModel(
            listOf(
                PrayerBlockUiModel.Text("Con là "),
                PrayerBlockUiModel.Fill("Nguyễn Văn A"),
                PrayerBlockUiModel.Text(", "),
                PrayerBlockUiModel.Relation,
                PrayerBlockUiModel.Text(" "),
                PrayerBlockUiModel.Missing,
            ),
        )

        assertEquals("Con là Nguyễn Văn A, Cha …", paragraph.plainText("Cha"))
        assertEquals("Con là …, … …", paragraph.templateText())
    }
}
