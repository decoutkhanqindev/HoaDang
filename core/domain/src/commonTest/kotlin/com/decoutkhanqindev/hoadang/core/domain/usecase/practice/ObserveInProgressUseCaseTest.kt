package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReadingStateRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeSutraRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.InProgressSutra
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveInProgressUseCaseTest {
    private val readingStateRepository = FakeReadingStateRepository()
    private val useCase = ObserveInProgressUseCase(readingStateRepository, FakeSutraRepository(listOf(SampleData.kinhMau)))

    private fun state(type: ContentType, id: String) =
        ReadingState(type, id, partIndex = 1, offset = 40, isFavorite = false, lastOpenedAt = null)

    @Test
    fun `sutra in progress comes with its reading state`() = runTest {
        val state = state(ContentType.SUTRA, "kinh_mau")
        readingStateRepository.inProgress.value = state

        assertEquals(InProgressSutra(SampleData.kinhMau, state), useCase().first())
    }

    @Test
    fun `prayer in progress is not shown`() = runTest {
        readingStateRepository.inProgress.value = state(ContentType.PRAYER, "van_khan_mung1")

        assertNull(useCase().first())
    }

    @Test
    fun `removed sutra is not shown`() = runTest {
        readingStateRepository.inProgress.value = state(ContentType.SUTRA, "da_go")

        assertNull(useCase().first())
    }
}
