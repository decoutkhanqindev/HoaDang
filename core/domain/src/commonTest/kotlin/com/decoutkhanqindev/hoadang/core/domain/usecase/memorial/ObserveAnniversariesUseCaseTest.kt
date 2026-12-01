package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveAnniversariesUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val contentRepository = FakeContentRepository(
        anniversaryRulesValue = SampleData.anniversaryRules
    )
    private val useCase = ObserveAnniversariesUseCase(deceasedRepository, contentRepository)

    @Test
    fun `T4 3 deceased sorted by daysLeft`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val deceased1 = SampleData.baNoi.copy(
            id = 1,
            deathDate = com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate(30, 10, 2024, false)
        )
        val deceased2 = SampleData.baNoi.copy(
            id = 2,
            fullName = "Nguyễn Văn Minh",
            deathDate = com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate(15, 5, 2020, false)
        )
        val deceased3 = SampleData.baNoi.copy(
            id = 3,
            fullName = "Trần Thị Hồng",
            deathDate = com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate(1, 1, 2015, false)
        )
        deceasedRepository.setDeceased(listOf(deceased1, deceased2, deceased3))

        val result = useCase(today).first()

        assertEquals(3, result.size)
        assertEquals(true, result.map { it.daysLeft }.sorted() == result.map { it.daysLeft })
    }

    @Test
    fun `T4 new deceased emits updated list`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))

        val firstResult = useCase(today).first()
        assertEquals(1, firstResult.size)

        val newDeceased = SampleData.baNoi.copy(
            id = 2,
            fullName = "Nguyễn Văn An",
            deathDate = com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate(10, 6, 2018, false)
        )
        deceasedRepository.save(newDeceased)

        val secondResult = useCase(today).first()
        assertEquals(2, secondResult.size)
    }
}
