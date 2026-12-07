package com.decoutkhanqindev.hoadang.feature.sutra

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraListItemUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListIntent
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_added
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_removed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SutraListViewModelTest {
    @Test
    fun `the category lists its sutras in pack order with minutes and part count`() {
        val states = FakeReadingStateRepository().apply { put(A_DI_DA, isFavorite = true) }
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraListViewModel(repository, states) }) { viewModel, _ ->
            val state = viewModel.state.value
            assertEquals("Kinh nhật tụng", state.title)
            assertEquals(
                listOf(
                    SutraListItemUiModel(A_DI_DA, "Kinh A Di Đà", 25, 7, isFavorite = true),
                    SutraListItemUiModel("bat_nha_tam_kinh", "Bát Nhã Tâm Kinh", 3, 1, isFavorite = false),
                    SutraListItemUiModel("nghi_thuc_dai_bi", "Nghi thức trì Chú Đại Bi", 15, 1, isFavorite = false),
                ),
                state.items,
            )
        }
    }

    @Test
    fun `toggling the heart flips it with a message and a second tap while saving is ignored`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraListViewModel(repository, states) }) { viewModel, effects ->
            viewModel.onIntent(SutraListIntent.ToggleFavorite(A_DI_DA))
            viewModel.onIntent(SutraListIntent.ToggleFavorite(A_DI_DA))
            runCurrent()
            assertTrue(viewModel.state.value.items.first().isFavorite)
            viewModel.onIntent(SutraListIntent.ToggleFavorite(A_DI_DA))
            runCurrent()
            assertEquals(false, viewModel.state.value.items.first().isFavorite)
            assertEquals(
                listOf<SutraListEffect>(
                    SutraListEffect.ShowMessage(Res.string.sutra_favorite_added),
                    SutraListEffect.ShowMessage(Res.string.sutra_favorite_removed),
                ),
                effects,
            )
        }
    }

    @Test
    fun `a failed toggle keeps the heart and says so`() {
        val states = FakeReadingStateRepository().apply { isBroken = true }
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraListViewModel(repository, states) }) { viewModel, effects ->
            viewModel.onIntent(SutraListIntent.ToggleFavorite(A_DI_DA))
            runCurrent()
            assertEquals(false, viewModel.state.value.items.first().isFavorite)
            assertEquals(listOf<SutraListEffect>(SutraListEffect.ShowMessage(Res.string.sutra_favorite_failed)), effects)
        }
    }

    @Test
    fun `a category that fails to load shows the error`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states).apply { isBroken = true }
        viewModelTest({ sutraListViewModel(repository, states) }) { viewModel, _ ->
            assertTrue(viewModel.state.value.hasError)
        }
    }
}
