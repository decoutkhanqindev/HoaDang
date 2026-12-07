package com.decoutkhanqindev.hoadang.feature.sutra

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.ReadingProgressUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraChipUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SutrasViewModelTest {
    @Test
    fun `F10-3 without favorites or a sutra in progress both sections stay hidden`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutrasViewModel(repository, states) }) { viewModel, _ ->
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertNull(state.inProgress)
            assertTrue(state.favorites.isEmpty())
            assertEquals(listOf("kinh" to 3, "chu" to 2), state.categories.map { it.categoryId to it.count })
        }
    }

    @Test
    fun `a sutra read to part 5 of 7 and the favorites appear and follow the reading state`() {
        val states = FakeReadingStateRepository().apply {
            put(A_DI_DA, partIndex = 4, offset = 120, isFavorite = true)
            put(DAI_BI, isFavorite = true)
        }
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutrasViewModel(repository, states) }) { viewModel, _ ->
            assertEquals(ReadingProgressUiModel(A_DI_DA, "Kinh A Di Đà", partIndex = 4, partCount = 7), viewModel.state.value.inProgress)
            assertEquals(
                listOf(SutraChipUiModel(A_DI_DA, "Kinh A Di Đà"), SutraChipUiModel(DAI_BI, "Chú Đại Bi")),
                viewModel.state.value.favorites,
            )
            states.put(DAI_BI, isFavorite = false)
            runCurrent()
            assertEquals(listOf(A_DI_DA), viewModel.state.value.favorites.map { it.sutraId })
        }
    }

    @Test
    fun `categories that fail to load show the error and retry loads again`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states).apply { isBroken = true }
        viewModelTest({ sutrasViewModel(repository, states) }) { viewModel, _ ->
            assertTrue(viewModel.state.value.hasError)
            repository.isBroken = false
            viewModel.onIntent(SutrasIntent.Retry)
            runCurrent()
            assertFalse(viewModel.state.value.hasError)
            assertEquals(2, viewModel.state.value.categories.size)
        }
    }

    @Test
    fun `each tap sends its own navigation`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutrasViewModel(repository, states) }) { viewModel, effects ->
            viewModel.onIntent(SutrasIntent.NavigateToSearch)
            viewModel.onIntent(SutrasIntent.NavigateToReader(A_DI_DA))
            viewModel.onIntent(SutrasIntent.NavigateToSutra(DAI_BI))
            viewModel.onIntent(SutrasIntent.NavigateToCategory(CHU.id))
            viewModel.onIntent(SutrasIntent.NavigateBack)
            assertEquals(
                listOf(
                    SutrasEffect.NavigateToSearch,
                    SutrasEffect.NavigateToReader(A_DI_DA),
                    SutrasEffect.NavigateToSutra(DAI_BI),
                    SutrasEffect.NavigateToCategory(CHU.id),
                    SutrasEffect.NavigateBack,
                ),
                effects,
            )
        }
    }
}
