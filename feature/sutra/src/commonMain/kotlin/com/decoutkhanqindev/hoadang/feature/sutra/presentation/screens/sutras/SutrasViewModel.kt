package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveInProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.ObserveSutraFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toChipUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state.SutrasState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SutrasViewModel(
    private val getSutraCategoriesUseCase: GetSutraCategoriesUseCase,
    private val observeSutraFavoritesUseCase: ObserveSutraFavoritesUseCase,
    private val observeInProgressUseCase: ObserveInProgressUseCase,
) : BaseViewModel<SutrasState, SutrasIntent, SutrasEffect>(SutrasState()) {
    private var loadJob: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: SutrasIntent) {
        when (intent) {
            SutrasIntent.NavigateToSearch -> sendEffect(SutrasEffect.NavigateToSearch)
            is SutrasIntent.NavigateToSutra -> sendEffect(SutrasEffect.NavigateToSutra(intent.sutraId))
            is SutrasIntent.NavigateToCategory -> sendEffect(SutrasEffect.NavigateToCategory(intent.categoryId))
            is SutrasIntent.NavigateToReader -> sendEffect(SutrasEffect.NavigateToReader(intent.sutraId))
            SutrasIntent.NavigateBack -> sendEffect(SutrasEffect.NavigateBack)
            SutrasIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val categories = getSutraCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Sutra categories could not be loaded" } }
                .getOrElse {
                    updateState { copy(isLoading = false, hasError = true) }
                    return@launch
                }
            updateState { copy(categories = categories.map { it.toUiModel() }) }
            combine(observeSutraFavoritesUseCase(), observeInProgressUseCase()) { favorites, inProgress ->
                favorites.map { it.toChipUiModel() } to inProgress?.toUiModel()
            }.collectCatching(
                block = { (favorites, inProgress) ->
                    updateState { copy(isLoading = false, favorites = favorites, inProgress = inProgress) }
                },
                catch = { e ->
                    log(tag).w(e) { "Favorite and in-progress sutras could not be observed" }
                    updateState { copy(isLoading = false) }
                },
            )
        }
    }
}
