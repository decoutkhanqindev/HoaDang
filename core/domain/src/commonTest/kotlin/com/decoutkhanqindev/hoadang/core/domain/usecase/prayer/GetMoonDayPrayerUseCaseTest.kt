package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetMoonDayPrayerUseCaseTest {
    private val useCase = GetMoonDayPrayerUseCase(FakeOccasionRepository(SampleData.occasions))

    @Test
    fun `mung 1 and ram get the prayer of their monthly occasion`() = runTest {
        assertEquals("p_mung1", useCase(1).getOrThrow())
        assertEquals("p_ram", useCase(15).getOrThrow())
    }

    @Test
    fun `another lunar day has no prayer`() = runTest {
        assertNull(useCase(8).getOrThrow())
    }
}
