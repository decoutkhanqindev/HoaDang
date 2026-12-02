package com.decoutkhanqindev.hoadang.feature.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MoonMarkValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toMonthGridUiModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarMapperTest {
    private val today = LocalDate(2026, 12, 8)
    private val deceased = FakeDeceasedRepository(
        listOf(
            Deceased(
                id = 1,
                fullName = "Nguyễn Thị Lan",
                relation = Relation.PATERNAL_GRANDMOTHER,
                customRelation = null,
                deathDate = LunarDate(8, 11, 1998, false),
                photoPath = null,
                note = null,
                reminder = AnniversaryReminder(),
            ),
        ),
    )
    private val useCase = ObserveMonthGridUseCase(FakeCalendarRepository(), deceased, FakeOccasionRepository(), FakeContentRepository())

    private suspend fun grid(year: Int, month: Int, selected: LocalDate = LocalDate(year, month, 1)): MonthGridUiModel =
        useCase(year, month, today).first().toMonthGridUiModel(selected)

    private fun MonthGridUiModel.cell(date: LocalDate) = cells.single { it.date == date }

    @Test
    fun `F02-2 December 2026 marks mung 1 ram and the anniversary`() = runTest {
        val grid = grid(2026, 12, today)

        assertEquals(35, grid.cells.size)
        assertEquals(5, grid.weeks)
        assertTrue(grid.cell(today).isSelected)
        assertEquals("1/11", grid.cell(LocalDate(2026, 12, 9)).lunarLabel)
        assertEquals(MoonMarkValue.NEW_MOON, grid.cell(LocalDate(2026, 12, 9)).moonMark)
        assertEquals(MoonMarkValue.FULL_MOON, grid.cell(LocalDate(2026, 12, 23)).moonMark)
        assertTrue(grid.cell(LocalDate(2026, 12, 16)).hasAnniversary)
        assertTrue(grid.cell(LocalDate(2026, 12, 13)).isSunday)
        assertEquals("Thứ Tư", grid.cell(LocalDate(2026, 12, 16)).weekdayName)
        assertEquals("8 tháng 11", grid.cell(LocalDate(2026, 12, 16)).lunarDateText)
    }

    @Test
    fun `F02-2 a cell outside the month has no mark`() = runTest {
        val cell = grid(2026, 12, today).cell(LocalDate(2027, 1, 1))

        assertFalse(cell.isInMonth)
        assertEquals(MoonMarkValue.NONE, cell.moonMark)
        assertFalse(cell.hasAnniversary || cell.hasOccasion || cell.isDayOff)
    }

    @Test
    fun `F02-2 January 2027 spans month 11 and the last month of one lunar year`() = runTest {
        val months = grid(2027, 1).lunarMonths

        assertEquals(listOf("11", "Chạp"), months.map { it.shortName })
        assertEquals(setOf("Bính Ngọ"), months.map { it.yearCanChi }.toSet())
    }

    @Test
    fun `F02-2 February 2027 spans two lunar years in 28 cells`() = runTest {
        val grid = grid(2027, 2)

        assertEquals(28, grid.cells.size)
        assertEquals(listOf("tháng Chạp" to "Bính Ngọ", "tháng Giêng" to "Đinh Mùi"), grid.lunarMonths.map { it.monthName to it.yearCanChi })
    }

    @Test
    fun `the first and last months close the matching arrows`() = runTest {
        assertFalse(grid(1900, 1).canGoPrevious)
        assertTrue(grid(1900, 1).canGoNext)
        assertFalse(grid(2100, 12).canGoNext)
        assertTrue(grid(2100, 12).canGoPrevious)
    }
}
