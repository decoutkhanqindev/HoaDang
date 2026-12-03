package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerListItemUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_added
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_removed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerCategoryViewModelTest {
    @Test
    fun `the category shows its name and prayers with their favorite marks`() {
        val repository = prayerRepository().apply { favoriteIds.value = setOf("van_khan_ram") }
        viewModelTest({ prayerCategoryViewModel(repository) }) { viewModel, _ ->
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertEquals("Mùng 1 và rằm", state.title)
            assertEquals(
                PrayerListItemUiModel("van_khan_ram", "Văn khấn rằm", "Ngày rằm", 3, isFavorite = true),
                state.items[1],
            )
            assertEquals(listOf(false, true, false), state.items.map { it.isFavorite })
        }
    }

    @Test
    fun `F07-7 toggling a favorite twice turns it on then off with a message each time`() {
        val repository = prayerRepository()
        viewModelTest({ prayerCategoryViewModel(repository) }) { viewModel, effects ->
            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            runCurrent()
            assertTrue(viewModel.state.value.items.first().isFavorite)
            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            runCurrent()
            assertFalse(viewModel.state.value.items.first().isFavorite)
            assertEquals(
                listOf<PrayerCategoryEffect>(
                    PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_added),
                    PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_removed),
                ),
                effects,
            )
        }
    }

    @Test
    fun `a second tap before the favorites update is ignored`() {
        val repository = prayerRepository()
        viewModelTest({ prayerCategoryViewModel(repository) }) { viewModel, effects ->
            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            runCurrent()
            assertTrue(viewModel.state.value.items.first().isFavorite)
            assertEquals(listOf<PrayerCategoryEffect>(PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_added)), effects)
        }
    }

    @Test
    fun `a category that cannot load shows an error and a prayer opens with the category source`() {
        val repository = prayerRepository().apply { isBroken = true }
        viewModelTest({ prayerCategoryViewModel(repository) }) { viewModel, effects ->
            assertTrue(viewModel.state.value.hasError)
            repository.isBroken = false
            viewModel.onIntent(PrayerCategoryIntent.Retry)
            runCurrent()
            assertEquals(3, viewModel.state.value.items.size)
            viewModel.onIntent(PrayerCategoryIntent.NavigateToPrayer("van_khan_ram"))
            viewModel.onIntent(PrayerCategoryIntent.NavigateBack)
            assertEquals(
                listOf(PrayerCategoryEffect.NavigateToPrayer("van_khan_ram", "category"), PrayerCategoryEffect.NavigateBack),
                effects,
            )
        }
    }
}
