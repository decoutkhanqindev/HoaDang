package com.decoutkhanqindev.hoadang.feature.sutra

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraDetailUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraIntent
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_added
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_removed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SutraViewModelTest {
    @Test
    fun `the page shows the category parts translator reviewer and content version`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraViewModel(repository, states) }) { viewModel, _ ->
            assertEquals(
                SutraDetailUiModel(
                    sutraId = A_DI_DA,
                    categoryName = "Kinh nhật tụng",
                    title = "Kinh A Di Đà",
                    minutes = 25,
                    intro = "Giới thiệu mẫu",
                    translator = "Người dịch mẫu",
                    reviewer = "Người duyệt mẫu",
                    contentVersion = CONTENT_VERSION,
                    contentDate = LocalDate(2026, 12, 1),
                    parts = List(7) { "Phần mẫu ${it + 1}" },
                ),
                viewModel.state.value.detail,
            )
        }
    }

    @Test
    fun `F10-4 an unread sutra offers Doc and a sutra read halfway offers Doc tiep`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraViewModel(repository, states) }) { viewModel, effects ->
            assertFalse(viewModel.state.value.hasProgress)
            states.put(A_DI_DA, partIndex = 0, offset = 0, isFavorite = true)
            runCurrent()
            assertFalse(viewModel.state.value.hasProgress)
            states.put(A_DI_DA, partIndex = 4, offset = 0)
            runCurrent()
            assertTrue(viewModel.state.value.hasProgress)
            viewModel.onIntent(SutraIntent.NavigateToReader)
            assertEquals(listOf<SutraEffect>(SutraEffect.NavigateToReader(A_DI_DA)), effects)
        }
    }

    @Test
    fun `the heart flips at once with a message and goes back when saving fails`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraViewModel(repository, states) }) { viewModel, effects ->
            viewModel.onIntent(SutraIntent.ToggleFavorite)
            runCurrent()
            assertTrue(viewModel.state.value.isFavorite)
            viewModel.onIntent(SutraIntent.ToggleFavorite)
            runCurrent()
            assertFalse(viewModel.state.value.isFavorite)
            states.isBroken = true
            viewModel.onIntent(SutraIntent.ToggleFavorite)
            runCurrent()
            assertFalse(viewModel.state.value.isFavorite)
            assertEquals(
                listOf<SutraEffect>(
                    SutraEffect.ShowMessage(Res.string.sutra_favorite_added),
                    SutraEffect.ShowMessage(Res.string.sutra_favorite_removed),
                    SutraEffect.ShowMessage(Res.string.sutra_favorite_failed),
                ),
                effects,
            )
        }
    }

    @Test
    fun `sharing sends the title intro and translator only`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraViewModel(repository, states) }) { viewModel, effects ->
            viewModel.onIntent(SutraIntent.ShareSutra)
            assertEquals(
                listOf<SutraEffect>(SutraEffect.ShareSutra("Kinh A Di Đà", "Giới thiệu mẫu", "Người dịch mẫu")),
                effects,
            )
        }
    }

    @Test
    fun `a sutra missing from the pack goes back and says so`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states)
        viewModelTest({ sutraViewModel(repository, states, sutraId = "khong_co") }) { _, effects ->
            assertEquals(listOf<SutraEffect>(SutraEffect.NavigateBack(isMissing = true)), effects)
        }
    }

    @Test
    fun `a failed load shows the error and ignores reading and sharing`() {
        val states = FakeReadingStateRepository()
        val repository = FakeSutraRepository(readingStates = states).apply { isBroken = true }
        viewModelTest({ sutraViewModel(repository, states) }) { viewModel, effects ->
            assertTrue(viewModel.state.value.hasError)
            viewModel.onIntent(SutraIntent.NavigateToReader)
            viewModel.onIntent(SutraIntent.ShareSutra)
            assertTrue(effects.isEmpty())
        }
    }
}
