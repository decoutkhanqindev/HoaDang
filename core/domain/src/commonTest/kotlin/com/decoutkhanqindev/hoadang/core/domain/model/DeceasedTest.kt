package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import kotlin.test.Test
import kotlin.test.assertEquals

class DeceasedTest {
    private fun deceased(
        relation: Relation,
        customRelation: String? = null,
        fullName: String = "Nguyễn Văn A",
    ) = Deceased(
        id = 1L,
        fullName = fullName,
        relation = relation,
        customRelation = customRelation,
        deathDate = LunarDate(1, 1, 2020, false),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder(),
    )

    @Test
    fun `PATERNAL_GRANDFATHER returns ông nội`() {
        assertEquals("ông nội", deceased(relation = Relation.PATERNAL_GRANDFATHER).callName)
    }

    @Test
    fun `PATERNAL_GRANDMOTHER returns bà nội`() {
        assertEquals("bà nội", deceased(relation = Relation.PATERNAL_GRANDMOTHER).callName)
    }

    @Test
    fun `MATERNAL_GRANDFATHER returns ông ngoại`() {
        assertEquals("ông ngoại", deceased(relation = Relation.MATERNAL_GRANDFATHER).callName)
    }

    @Test
    fun `MATERNAL_GRANDMOTHER returns bà ngoại`() {
        assertEquals("bà ngoại", deceased(relation = Relation.MATERNAL_GRANDMOTHER).callName)
    }

    @Test
    fun `FATHER returns cha`() {
        assertEquals("cha", deceased(relation = Relation.FATHER).callName)
    }

    @Test
    fun `MOTHER returns mẹ`() {
        assertEquals("mẹ", deceased(relation = Relation.MOTHER).callName)
    }

    @Test
    fun `OTHER with customRelation returns trimmed customRelation`() {
        assertEquals("Cậu ruột", deceased(relation = Relation.OTHER, customRelation = "  Cậu ruột  ").callName)
    }

    @Test
    fun `OTHER with empty customRelation returns fullName`() {
        assertEquals("Nguyễn Văn A", deceased(relation = Relation.OTHER, customRelation = "").callName)
    }

    @Test
    fun `OTHER with blank customRelation returns fullName`() {
        assertEquals("Nguyễn Văn A", deceased(relation = Relation.OTHER, customRelation = "   ").callName)
    }

    @Test
    fun `OTHER with null customRelation returns fullName`() {
        assertEquals("Nguyễn Văn A", deceased(relation = Relation.OTHER, customRelation = null).callName)
    }
}
