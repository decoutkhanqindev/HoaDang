package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeSutraRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchSutrasUseCaseTest {
    @Test
    fun `query without accents finds the sutra`() = runTest {
        val useCase = SearchSutrasUseCase(FakeSutraRepository(listOf(SampleData.kinhMau)))

        assertEquals(listOf(SampleData.kinhMau), useCase("KINH mau").getOrThrow())
    }
}
