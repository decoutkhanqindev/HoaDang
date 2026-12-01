package com.decoutkhanqindev.hoadang.core.domain.validation

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.*
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeceasedValidatorTest {
    private val today = LocalDate(2026, 12, 8)

    @Test
    fun `empty full name returns FULL_NAME_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.FULL_NAME_MISSING in errors)
    }

    @Test
    fun `whitespace-only full name returns FULL_NAME_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "   ",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.FULL_NAME_MISSING in errors)
    }

    @Test
    fun `full name over 60 chars returns FULL_NAME_TOO_LONG`() {
        val input = DeceasedInput(
            id = null,
            fullName = "a".repeat(61),
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.FULL_NAME_TOO_LONG in errors)
    }

    @Test
    fun `missing relation returns RELATION_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = null,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.RELATION_MISSING in errors)
    }

    @Test
    fun `OTHER relation with empty custom returns CUSTOM_RELATION_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.OTHER,
            customRelation = "",
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.CUSTOM_RELATION_MISSING in errors)
    }

    @Test
    fun `OTHER relation with null custom returns CUSTOM_RELATION_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.OTHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.CUSTOM_RELATION_MISSING in errors)
    }

    @Test
    fun `custom relation over 30 chars returns CUSTOM_RELATION_TOO_LONG`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.OTHER,
            customRelation = "a".repeat(31),
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.CUSTOM_RELATION_TOO_LONG in errors)
    }

    @Test
    fun `missing death date returns DEATH_DATE_MISSING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = null,
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.DEATH_DATE_MISSING in errors)
    }

    @Test
    fun `death year 1899 returns DEATH_YEAR_OUT_OF_RANGE`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 1899, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.DEATH_YEAR_OUT_OF_RANGE in errors)
    }

    @Test
    fun `death year after current lunar year returns DEATH_YEAR_OUT_OF_RANGE`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2027, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.DEATH_YEAR_OUT_OF_RANGE in errors)
    }

    @Test
    fun `non-existing lunar date 30-12-2026 returns DEATH_DATE_NOT_EXISTING`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(30, 12, 2026, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.DEATH_DATE_NOT_EXISTING in errors)
    }

    @Test
    fun `note over 500 chars returns NOTE_TOO_LONG`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = "a".repeat(501),
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertTrue(DeceasedError.NOTE_TOO_LONG in errors)
    }

    @Test
    fun `valid input returns empty set`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Nguyen Van A",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertEquals(emptySet<DeceasedError>(), errors)
    }

    @Test
    fun `valid input with OTHER relation returns empty set`() {
        val input = DeceasedInput(
            id = null,
            fullName = "Nguyen Van A",
            relation = Relation.OTHER,
            customRelation = "Friend",
            deathDate = LunarDate(1, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val errors = DeceasedValidator.validate(input, today)
        assertEquals(emptySet<DeceasedError>(), errors)
    }
}
