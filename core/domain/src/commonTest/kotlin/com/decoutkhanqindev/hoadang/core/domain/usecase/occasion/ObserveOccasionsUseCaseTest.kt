package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ObserveOccasionsUseCaseTest {
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    private val contentRepository = FakeContentRepository()
    private val useCase = ObserveOccasionsUseCase(occasionRepository, contentRepository)

    @Test
    fun `T8 first upcoming occasion is mung1 on 2026-12-09`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today).first()

        val firstUpcoming = result.filter { !it.isPast }.firstOrNull()
        assertEquals("Mùng 1", firstUpcoming?.occasion?.name)
        assertEquals(LocalDate(2026, 12, 9), firstUpcoming?.date)
        assertEquals(1, firstUpcoming?.daysLeft)
    }

    @Test
    fun `T8 vu lan 2026 isPast true`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today).first()

        val vuLan2026 = result.find { 
            it.occasion.id == "vu_lan" && it.date.year == 2026 
        }
        assertTrue(vuLan2026?.isPast ?: false)
    }
}
