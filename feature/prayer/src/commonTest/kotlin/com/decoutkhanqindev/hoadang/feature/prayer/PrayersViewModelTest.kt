package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCardUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class PrayersViewModelTest {
    private fun recent(id: String, at: String) = RecentPrayer(samplePrayers.first { it.id == id }, Instant.parse(at))

    @Test
    fun `F07-5 nothing read and no favorites hides both sections and keeps the categories`() {
        val repository = prayerRepository()
        viewModelTest({ prayersViewModel(repository) }) { viewModel, _ ->
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertFalse(state.hasError)
            assertTrue(state.favorites.isEmpty())
            assertTrue(state.recent.isEmpty())
            assertEquals(listOf("hang_thang", "gio"), state.categories.map { it.categoryId })
            assertEquals(3, state.categories.first().count)
        }
    }

    @Test
    fun `F07-5 recent prayers show at most three rows newest first with their read day`() {
        val repository = prayerRepository().apply {
            recent.value = listOf(
                recent("van_khan_gio_thuong", "2026-12-07T18:00:00Z"),
                recent("van_khan_ram", "2026-12-07T15:00:00Z"),
                recent("van_khan_mung1", "2026-12-03T02:00:00Z"),
                recent("van_khan_than_tai_ram", "2026-11-20T02:00:00Z"),
            )
        }
        viewModelTest({ prayersViewModel(repository) }) { viewModel, _ ->
            val rows = viewModel.state.value.recent
            assertEquals(listOf("van_khan_gio_thuong", "van_khan_ram", "van_khan_mung1"), rows.map { it.prayerId })
            assertEquals(listOf(0, 1, 5), rows.map { it.readDaysAgo })
            assertEquals(LocalDate(2026, 12, 7), rows[1].readDate)
            assertEquals("Giỗ", rows[0].categoryName)
        }
    }

    @Test
    fun `favorites follow the stored list with their category names`() {
        val repository = prayerRepository()
        viewModelTest({ prayersViewModel(repository) }) { viewModel, _ ->
            repository.favoriteIds.value = setOf("van_khan_gio_thuong")
            runCurrent()
            assertEquals(
                listOf(PrayerCardUiModel("van_khan_gio_thuong", "Văn khấn giỗ thường", "Giỗ")),
                viewModel.state.value.favorites,
            )
        }
    }

    @Test
    fun `categories that cannot load show an error until a retry succeeds`() {
        val repository = prayerRepository().apply { isBroken = true }
        viewModelTest({ prayersViewModel(repository) }) { viewModel, _ ->
            assertTrue(viewModel.state.value.hasError)
            repository.isBroken = false
            viewModel.onIntent(PrayersIntent.Retry)
            runCurrent()
            assertFalse(viewModel.state.value.hasError)
            assertEquals(2, viewModel.state.value.categories.size)
        }
    }

    @Test
    fun `taps open search and a prayer with its source and a category and the festivals tab`() {
        val repository = prayerRepository()
        viewModelTest({ prayersViewModel(repository) }) { viewModel, effects ->
            viewModel.onIntent(PrayersIntent.NavigateToSearch)
            viewModel.onIntent(PrayersIntent.NavigateToPrayer("van_khan_ram", PrayersIntent.NavigateToPrayer.SOURCE_RECENT))
            viewModel.onIntent(PrayersIntent.NavigateToCategory("gio"))
            viewModel.onIntent(PrayersIntent.NavigateToFestivals)
            assertEquals(
                listOf(
                    PrayersEffect.NavigateToSearch,
                    PrayersEffect.NavigateToPrayer("van_khan_ram", "recent"),
                    PrayersEffect.NavigateToCategory("gio"),
                    PrayersEffect.NavigateToFestivals,
                ),
                effects,
            )
        }
    }
}
