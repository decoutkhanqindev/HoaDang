package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObservePrayerFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerListItemUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.PrayerCategoryViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_added
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_removed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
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

    @Test
    fun `observe favorites error then toggle success shows isFavorite true immediately and toggle again works`() {
        val fakePrayerRepo = prayerRepository()
        val repository = BrokenObserveFavoritesPrayerRepository(
            prayers = samplePrayers,
            favoriteIds = fakePrayerRepo.favoriteIds,
        )
        val readingStates = FakeReadingStateRepository(fakePrayerRepo.favoriteIds)
        viewModelTest({ prayerCategoryViewModelFromInterface(repository, readingStates) }) { viewModel, effects ->
            runCurrent()
            assertFalse(viewModel.state.value.items.first().isFavorite)

            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            runCurrent()
            assertTrue(viewModel.state.value.items.first().isFavorite)
            assertEquals(listOf<PrayerCategoryEffect>(PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_added)), effects)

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
    fun `toggle error reverts isFavorite to false and shows error message`() {
        val repository = prayerRepository()
        val readingStates = FakeReadingStateRepository(repository.favoriteIds).apply { toggleShouldFail = true }
        viewModelTest({ prayerCategoryViewModel(repository, readingStates) }) { viewModel, effects ->
            viewModel.onIntent(PrayerCategoryIntent.ToggleFavorite("van_khan_mung1"))
            runCurrent()
            assertFalse(viewModel.state.value.items.first().isFavorite)
            assertEquals(listOf<PrayerCategoryEffect>(PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_failed)), effects)
        }
    }
}

internal class BrokenObserveFavoritesPrayerRepository(
    categories: List<ContentCategory> = listOf(MONTHLY, ANNIVERSARY),
    prayers: List<Prayer> = samplePrayers,
    favoriteIds: MutableStateFlow<Set<String>> = MutableStateFlow(emptySet()),
) : PrayerRepository {
    private val delegate = FakePrayerRepository(categories = categories, prayers = prayers, favoriteIds = favoriteIds)

    override suspend fun categories() = delegate.categories()

    override suspend fun byCategory(categoryId: String) = delegate.byCategory(categoryId)

    override suspend fun search(foldedQuery: String) = delegate.search(foldedQuery)

    override suspend fun get(id: String) = delegate.get(id)

    override fun observeFavorites(): Flow<List<Prayer>> = flow { throw RuntimeException("Observe favorites failed") }

    override fun observeRecent(limit: Int) = delegate.observeRecent(limit)
}

internal fun prayerCategoryViewModelFromInterface(
    repository: PrayerRepository,
    readingStates: FakeReadingStateRepository,
    categoryId: String = MONTHLY.id,
) = PrayerCategoryViewModel(
    categoryId = categoryId,
    getPrayerCategoriesUseCase = GetPrayerCategoriesUseCase(repository),
    getPrayersByCategoryUseCase = GetPrayersByCategoryUseCase(repository),
    observePrayerFavoritesUseCase = ObservePrayerFavoritesUseCase(repository),
    toggleFavoriteUseCase = ToggleFavoriteUseCase(readingStates),
)
