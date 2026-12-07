package com.decoutkhanqindev.hoadang.feature.sutra

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SutraSearchViewModelTest {
    @Test
    fun `F10-5 typing three letters quickly searches once and tracks one search without the text`() {
        val repository = FakeSutraRepository()
        val analytics = FakeAnalytics()
        viewModelTest({ sutraSearchViewModel(repository, analytics) }) { viewModel, _ ->
            viewModel.onIntent(SutraSearchIntent.ChangeQuery("c"))
            advanceTimeBy(100)
            viewModel.onIntent(SutraSearchIntent.ChangeQuery("ch"))
            advanceTimeBy(100)
            viewModel.onIntent(SutraSearchIntent.ChangeQuery("chu"))
            advanceTimeBy(199)
            runCurrent()
            assertTrue(repository.searches.isEmpty())
            advanceTimeBy(2)
            assertEquals(listOf("chu"), repository.searches)
            advanceUntilIdle()
            assertEquals(
                listOf("search" to mapOf<String, Any?>("screen" to "sutras", "query_length" to 3, "result_count" to 3)),
                analytics.events,
            )
            assertFalse(analytics.events.single().second.values.contains("chu"))
        }
    }

    @Test
    fun `chu dai bi without accents puts Chu Dai Bi first with its category and marked words`() {
        val repository = FakeSutraRepository()
        viewModelTest({ sutraSearchViewModel(repository, FakeAnalytics()) }) { viewModel, effects ->
            viewModel.onIntent(SutraSearchIntent.ChangeQuery("chu dai bi"))
            advanceUntilIdle()
            val results = viewModel.state.value.results
            assertEquals(listOf(DAI_BI, "nghi_thuc_dai_bi"), results.map { it.sutraId })
            assertEquals("Chú", results.first().categoryName)
            assertEquals("lotus", results.first().iconKey)
            assertEquals(6, results.first().minutes)
            assertEquals(listOf(0..9), results.first().matchRanges)
            assertEquals(listOf(14..23), results.last().matchRanges)
            viewModel.onIntent(SutraSearchIntent.NavigateToSutra(DAI_BI))
            assertEquals(listOf<SutraSearchEffect>(SutraSearchEffect.NavigateToSutra(DAI_BI)), effects)
        }
    }

    @Test
    fun `no match keeps the categories for the empty state and clearing goes back to a blank box`() {
        val repository = FakeSutraRepository()
        viewModelTest({ sutraSearchViewModel(repository, FakeAnalytics()) }) { viewModel, _ ->
            assertEquals(listOf(KINH.id, CHU.id), viewModel.state.value.categories.map { it.categoryId })
            viewModel.onIntent(SutraSearchIntent.ChangeQuery("xyz"))
            advanceUntilIdle()
            assertTrue(viewModel.state.value.hasSearched)
            assertTrue(viewModel.state.value.results.isEmpty())
            viewModel.onIntent(SutraSearchIntent.ClearQuery)
            val state = viewModel.state.value
            assertEquals("", state.query)
            assertFalse(state.hasSearched)
        }
    }
}
