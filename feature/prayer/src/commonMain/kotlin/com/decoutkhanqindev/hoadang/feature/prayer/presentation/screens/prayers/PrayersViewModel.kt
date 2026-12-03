package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObservePrayerFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObserveRecentPrayersUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toCardUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class PrayersViewModel(
    private val getPrayerCategoriesUseCase: GetPrayerCategoriesUseCase,
    private val observePrayerFavoritesUseCase: ObservePrayerFavoritesUseCase,
    private val observeRecentPrayersUseCase: ObserveRecentPrayersUseCase,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<PrayersState, PrayersIntent, PrayersEffect>(PrayersState()) {
    private var loadJob: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: PrayersIntent) {
        when (intent) {
            PrayersIntent.NavigateToSearch -> sendEffect(PrayersEffect.NavigateToSearch)
            is PrayersIntent.NavigateToPrayer -> sendEffect(PrayersEffect.NavigateToPrayer(intent.prayerId, intent.source))
            is PrayersIntent.NavigateToCategory -> sendEffect(PrayersEffect.NavigateToCategory(intent.categoryId))
            PrayersIntent.NavigateToFestivals -> sendEffect(PrayersEffect.NavigateToFestivals)
            PrayersIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val categories = getPrayerCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Prayer categories could not be loaded" } }
                .getOrNull()
                .orEmpty()
            if (categories.isEmpty()) {
                updateState { copy(isLoading = false, hasError = true) }
                return@launch
            }
            val names = categories.associate { it.id to it.name }
            updateState { copy(categories = categories.map { it.toUiModel() }) }
            combine(observePrayerFavoritesUseCase(), observeRecentPrayersUseCase(RECENT_LIMIT)) { favorites, recent ->
                val zone = timeZone()
                val today = clock.now().toLocalDateTime(zone).date
                favorites.map { it.toCardUiModel(names) } to recent.map { it.toUiModel(names, today, zone) }
            }.collectCatching(
                block = { (favorites, recent) ->
                    updateState { copy(isLoading = false, favorites = favorites, recent = recent) }
                },
                catch = { e ->
                    log(tag).w(e) { "Favorite and recent prayers could not be observed" }
                    updateState { copy(isLoading = false) }
                },
            )
        }
    }

    companion object {
        const val RECENT_LIMIT = 3
    }
}
