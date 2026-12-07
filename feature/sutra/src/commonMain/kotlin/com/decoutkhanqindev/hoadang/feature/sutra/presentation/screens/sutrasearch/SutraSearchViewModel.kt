package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.SearchSutrasUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toSearchResultUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state.SutraSearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SutraSearchViewModel(
    private val searchSutrasUseCase: SearchSutrasUseCase,
    private val getSutraCategoriesUseCase: GetSutraCategoriesUseCase,
    private val analytics: Analytics,
) : BaseViewModel<SutraSearchState, SutraSearchIntent, SutraSearchEffect>(SutraSearchState()) {
    private val categories = viewModelScope.async {
        getSutraCategoriesUseCase()
            .onFailure { e -> log(tag).w(e) { "Sutra categories could not be loaded" } }
            .getOrDefault(emptyList())
            .map { it.toUiModel() }
    }
    private val trackedQueries = mutableSetOf<String>()
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = categories.await()
            updateState { copy(categories = loaded) }
        }
    }

    override fun onIntent(intent: SutraSearchIntent) {
        when (intent) {
            is SutraSearchIntent.ChangeQuery -> changeQuery(intent.text)
            SutraSearchIntent.ClearQuery -> clearQuery()
            is SutraSearchIntent.NavigateToSutra -> sendEffect(SutraSearchEffect.NavigateToSutra(intent.sutraId))
            is SutraSearchIntent.NavigateToCategory -> sendEffect(SutraSearchEffect.NavigateToCategory(intent.categoryId))
            SutraSearchIntent.NavigateBack -> sendEffect(SutraSearchEffect.NavigateBack)
        }
    }

    private fun changeQuery(text: String) {
        if (text.isBlank()) {
            clearQuery(text)
            return
        }
        updateState { copy(query = text) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DELAY_MILLIS)
            val byId = categories.await().associateBy { it.categoryId }
            val results = searchSutrasUseCase(text)
                .onFailure { e -> log(tag).w(e) { "Sutra search failed" } }
                .getOrDefault(emptyList())
                .map { it.toSearchResultUiModel(byId, text) }
            updateState { copy(results = results, hasSearched = true) }
            delay(TRACK_DELAY_MILLIS)
            trackSearch(text.trim(), results.size)
        }
    }

    private fun clearQuery(text: String = "") {
        searchJob?.cancel()
        updateState { copy(query = text, results = emptyList(), hasSearched = false) }
    }

    private fun trackSearch(query: String, resultCount: Int) {
        if (query.length < MIN_TRACKED_LENGTH || !trackedQueries.add(query)) return
        analytics.track(
            EVENT_SEARCH,
            mapOf("screen" to SCREEN_SUTRAS, "query_length" to query.length, "result_count" to resultCount),
        )
    }

    companion object {
        const val SEARCH_DELAY_MILLIS = 200L
        const val TRACK_DELAY_MILLIS = 1_000L
        const val MIN_TRACKED_LENGTH = 2
        const val EVENT_SEARCH = "search"
        const val SCREEN_SUTRAS = "sutras"
    }
}
