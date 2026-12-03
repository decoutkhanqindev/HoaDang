package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.SearchPrayersUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toSearchResultUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PrayerSearchViewModel(
    private val searchPrayersUseCase: SearchPrayersUseCase,
    private val getPrayerCategoriesUseCase: GetPrayerCategoriesUseCase,
    private val analytics: Analytics,
) : BaseViewModel<PrayerSearchState, PrayerSearchIntent, PrayerSearchEffect>(PrayerSearchState()) {
    private val categories = viewModelScope.async {
        getPrayerCategoriesUseCase()
            .onFailure { e -> log(tag).w(e) { "Prayer categories could not be loaded" } }
            .getOrDefault(emptyList())
    }
    private val trackedQueries = mutableSetOf<String>()
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = categories.await()
            updateState { copy(categories = loaded.map { it.toUiModel() }) }
        }
    }

    override fun onIntent(intent: PrayerSearchIntent) {
        when (intent) {
            is PrayerSearchIntent.ChangeQuery -> changeQuery(intent.text)
            PrayerSearchIntent.ClearQuery -> clearQuery()
            is PrayerSearchIntent.NavigateToPrayer ->
                sendEffect(PrayerSearchEffect.NavigateToPrayer(intent.prayerId, SOURCE_SEARCH))
            is PrayerSearchIntent.NavigateToCategory -> sendEffect(PrayerSearchEffect.NavigateToCategory(intent.categoryId))
            PrayerSearchIntent.NavigateBack -> sendEffect(PrayerSearchEffect.NavigateBack)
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
            val names = categories.await().associate { it.id to it.name }
            val results = searchPrayersUseCase(text)
                .onFailure { e -> log(tag).w(e) { "Prayer search failed" } }
                .getOrDefault(emptyList())
                .map { it.toSearchResultUiModel(names, text) }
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
            mapOf("screen" to SCREEN_PRAYERS, "query_length" to query.length, "result_count" to resultCount),
        )
    }

    companion object {
        const val SEARCH_DELAY_MILLIS = 200L
        const val TRACK_DELAY_MILLIS = 1_000L
        const val MIN_TRACKED_LENGTH = 2
        const val EVENT_SEARCH = "search"
        const val SCREEN_PRAYERS = "prayers"
        const val SOURCE_SEARCH = "search"
    }
}
