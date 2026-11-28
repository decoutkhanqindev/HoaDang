package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchPrayersUseCaseTest {
    private val repository = FakePrayerRepository(listOf(SampleData.chuDaiBi, SampleData.prayerMung1))
    private val useCase = SearchPrayersUseCase(repository)

    @Test
    fun `accents and case do not change the result`() = runTest {
        for (query in listOf("chu dai bi", "CHÚ ĐẠI BI", "dai bi")) {
            assertEquals(listOf(SampleData.chuDaiBi), useCase(query).getOrThrow(), query)
        }
    }

    @Test
    fun `blank query returns empty without searching`() = runTest {
        assertEquals(emptyList(), useCase("").getOrThrow())
        assertEquals(emptyList(), useCase("   ").getOrThrow())
        assertEquals(0, repository.searchCount)
    }

    @Test
    fun `query without match returns empty`() = runTest {
        assertEquals(emptyList(), useCase("xyz").getOrThrow())
    }
}
