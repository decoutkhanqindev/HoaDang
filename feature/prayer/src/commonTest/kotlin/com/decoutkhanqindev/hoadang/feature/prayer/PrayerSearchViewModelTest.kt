package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerSearchViewModelTest {
    @Test
    fun `F07-6 typing three letters searches once after 200 ms and tracks one search event`() {
        val repository = prayerRepository()
        val analytics = FakeAnalytics()
        viewModelTest({ prayerSearchViewModel(repository, analytics) }) { viewModel, _ ->
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("v"))
            advanceTimeBy(100)
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("va"))
            advanceTimeBy(100)
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("van"))
            advanceTimeBy(199)
            runCurrent()
            assertTrue(repository.searches.isEmpty())
            advanceTimeBy(2)
            assertEquals(listOf("van"), repository.searches)
            assertEquals(4, viewModel.state.value.results.size)
            advanceTimeBy(1_000)
            advanceUntilIdle()
            assertEquals(
                listOf("search" to mapOf<String, Any?>("screen" to "prayers", "query_length" to 3, "result_count" to 4)),
                analytics.events,
            )
        }
    }

    @Test
    fun `a query is tracked once and a single letter never and a change within a second cancels the event`() {
        val repository = prayerRepository()
        val analytics = FakeAnalytics()
        viewModelTest({ prayerSearchViewModel(repository, analytics) }) { viewModel, _ ->
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("v"))
            advanceUntilIdle()
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("ram"))
            advanceTimeBy(700)
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("ra"))
            advanceUntilIdle()
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("ram"))
            advanceUntilIdle()
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("ra"))
            advanceUntilIdle()
            assertEquals(listOf(2, 3), analytics.events.map { it.second["query_length"] })
        }
    }

    @Test
    fun `an unaccented query finds the prayer and marks the matched words on the title`() {
        val repository = prayerRepository()
        viewModelTest({ prayerSearchViewModel(repository, FakeAnalytics()) }) { viewModel, _ ->
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("van khan ram"))
            advanceUntilIdle()
            val result = viewModel.state.value.results.single()
            assertEquals("van_khan_ram", result.prayerId)
            assertEquals("Mùng 1 và rằm", result.subtitle)
            assertEquals(listOf(0..11), result.matchRanges)
            assertTrue(viewModel.state.value.hasSearched)
        }
    }

    @Test
    fun `no match keeps the categories for the empty state and clearing goes back to a blank box`() {
        val repository = prayerRepository()
        viewModelTest({ prayerSearchViewModel(repository, FakeAnalytics()) }) { viewModel, _ ->
            assertEquals(listOf("hang_thang", "gio"), viewModel.state.value.categories.map { it.categoryId })
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("xyz"))
            advanceUntilIdle()
            assertTrue(viewModel.state.value.hasSearched)
            assertTrue(viewModel.state.value.results.isEmpty())
            viewModel.onIntent(PrayerSearchIntent.ChangeQuery("ram"))
            viewModel.onIntent(PrayerSearchIntent.ClearQuery)
            advanceUntilIdle()
            val state = viewModel.state.value
            assertEquals("", state.query)
            assertFalse(state.hasSearched)
            assertTrue(state.results.isEmpty())
            assertEquals(listOf("xyz"), repository.searches)
        }
    }

    @Test
    fun `a result opens the prayer from search and a chip opens its category`() {
        viewModelTest({ prayerSearchViewModel(prayerRepository(), FakeAnalytics()) }) { viewModel, effects ->
            viewModel.onIntent(PrayerSearchIntent.NavigateToPrayer("van_khan_ram"))
            viewModel.onIntent(PrayerSearchIntent.NavigateToCategory("gio"))
            viewModel.onIntent(PrayerSearchIntent.NavigateBack)
            assertEquals(
                listOf(
                    PrayerSearchEffect.NavigateToPrayer("van_khan_ram", "search"),
                    PrayerSearchEffect.NavigateToCategory("gio"),
                    PrayerSearchEffect.NavigateBack,
                ),
                effects,
            )
        }
    }
}
