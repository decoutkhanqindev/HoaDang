package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ObserveDayAnniversariesUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository().apply { setDeceased(listOf(SampleData.baNoi)) }
    private val useCase = ObserveDayAnniversariesUseCase(
        deceasedRepository,
        FakeContentRepository(anniversaryRulesValue = SampleData.anniversaryRules),
    )
    private val today = LocalDate(2026, 12, 8)

    @Test
    fun `the anniversary day of 2026 gives the regular anniversary of year 28`() = runTest {
        val result = useCase(LocalDate(2026, 12, 16), today).first().single()

        assertEquals(SampleData.baNoi.id, result.deceased.id)
        assertEquals(AnniversaryKind.REGULAR, result.kind)
        assertEquals(28, result.yearNumber)
        assertEquals(8, result.daysLeft)
    }

    @Test
    fun `a past anniversary day counts the days back from today`() = runTest {
        val result = useCase(LocalDate(2025, 12, 27), today).first().single()

        assertEquals(27, result.yearNumber)
        assertEquals(-346, result.daysLeft)
    }

    @Test
    fun `another day has no anniversary`() = runTest {
        assertTrue(useCase(LocalDate(2026, 12, 17), today).first().isEmpty())
    }
}
