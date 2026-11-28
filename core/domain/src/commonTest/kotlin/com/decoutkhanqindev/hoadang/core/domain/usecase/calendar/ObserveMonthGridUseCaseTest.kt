package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeCalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ObserveMonthGridUseCaseTest {
    private val calendarRepository = FakeCalendarRepository()
    private val deceasedRepository = FakeDeceasedRepository()
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    
    @Test
    fun `T7 December 2026 has 35 cells starting 2026-11-30`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        val holidaysWithTest = SampleData.holidaysByYear + mapOf(
            2027 to listOf(
                Holiday("New Year", LocalDate(2027, 1, 1), LocalDate(2027, 1, 1), true, "test")
            )
        )
        val contentRepository = FakeContentRepository(
            holidaysByYear = holidaysWithTest,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 12, today).first()

        assertEquals(35, grid.cells.size)
        assertEquals(5, grid.weeks)
        assertEquals(LocalDate(2026, 11, 30), grid.cells.first().day.date)
    }

    @Test
    fun `T7 December 2026 cell 2026-12-09 has lunar day 1`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 12, today).first()

        val dec9 = grid.cells.find { it.day.date == LocalDate(2026, 12, 9) }
        assertEquals(1, dec9?.day?.lunar?.day)
    }

    @Test
    fun `T7 December 2026 cell 2026-12-23 has lunar day 15`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 12, today).first()

        val dec23 = grid.cells.find { it.day.date == LocalDate(2026, 12, 23) }
        assertEquals(15, dec23?.day?.lunar?.day)
    }

    @Test
    fun `T7 December 2026 cell 2026-12-16 hasAnniversary with baNoi`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 12, today).first()

        val dec16 = grid.cells.find { it.day.date == LocalDate(2026, 12, 16) }
        assertTrue(dec16?.hasAnniversary ?: false)
    }

    @Test
    fun `T7 December 2026 cell 2027-01-01 isDayOff false`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val holidaysWithTest = SampleData.holidaysByYear + mapOf(
            2027 to listOf(
                Holiday("New Year", LocalDate(2027, 1, 1), LocalDate(2027, 1, 1), true, "test")
            )
        )
        val contentRepository = FakeContentRepository(
            holidaysByYear = holidaysWithTest,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 12, today).first()

        val jan1 = grid.cells.find { it.day.date == LocalDate(2027, 1, 1) }
        assertNotNull(jan1)
        assertFalse(jan1.isDayOff)
        assertFalse(jan1.isInMonth)
    }

    @Test
    fun `T7 August 2026 has 42 cells`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2026, 8, today).first()

        assertEquals(42, grid.cells.size)
        assertEquals(6, grid.weeks)
    }

    @Test
    fun `T7 February 2027 has 28 cells`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid = useCase(2027, 2, today).first()

        assertEquals(28, grid.cells.size)
        assertEquals(4, grid.weeks)
    }

    @Test
    fun `T7 remove deceased removes hasAnniversary`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        val contentRepository = FakeContentRepository(
            holidaysByYear = SampleData.holidaysByYear,
            anniversaryRulesValue = SampleData.anniversaryRules
        )
        val useCase = ObserveMonthGridUseCase(calendarRepository, deceasedRepository, occasionRepository, contentRepository)

        val grid1 = useCase(2026, 12, today).first()
        val dec16Before = grid1.cells.find { it.day.date == LocalDate(2026, 12, 16) }
        assertTrue(dec16Before?.hasAnniversary ?: false)

        deceasedRepository.setDeceased(emptyList())

        val grid2 = useCase(2026, 12, today).first()
        val dec16After = grid2.cells.find { it.day.date == LocalDate(2026, 12, 16) }
        assertFalse(dec16After?.hasAnniversary ?: true)
    }
}
