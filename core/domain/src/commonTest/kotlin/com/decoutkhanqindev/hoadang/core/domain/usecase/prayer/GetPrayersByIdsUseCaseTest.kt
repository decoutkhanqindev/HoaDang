package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetPrayersByIdsUseCaseTest {
    @Test
    fun `known ids come back in the given order and unknown ids are skipped`() = runTest {
        val useCase = GetPrayersByIdsUseCase(FakePrayerRepository(listOf(SampleData.prayerMung1)))

        val result = useCase(listOf("missing", "van_khan_mung1")).getOrThrow()

        assertEquals(listOf("van_khan_mung1"), result.map { it.id })
    }
}
