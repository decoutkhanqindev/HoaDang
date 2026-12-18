package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutrasByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.ObserveSutraFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toListItemUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state.SutraListState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_added
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_removed
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SutraListViewModel(
    private val categoryId: String,
    private val getSutraCategoriesUseCase: GetSutraCategoriesUseCase,
    private val getSutrasByCategoryUseCase: GetSutrasByCategoryUseCase,
    private val observeSutraFavoritesUseCase: ObserveSutraFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
) : BaseViewModel<SutraListState, SutraListIntent, SutraListEffect>(SutraListState()) {
    private var loadJob: Job? = null
    private val pendingToggles = mutableMapOf<String, Boolean>()

    init {
        load()
    }

    override fun onIntent(intent: SutraListIntent) {
        when (intent) {
            is SutraListIntent.NavigateToSutra -> sendEffect(SutraListEffect.NavigateToSutra(intent.sutraId))
            is SutraListIntent.ToggleFavorite -> toggleFavorite(intent.sutraId)
            SutraListIntent.NavigateBack -> sendEffect(SutraListEffect.NavigateBack)
            SutraListIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val title = getSutraCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Sutra categories could not be loaded" } }
                .getOrNull()
                ?.firstOrNull { it.id == categoryId }
                ?.name
                .orEmpty()
            val sutras = getSutrasByCategoryUseCase(categoryId)
                .onFailure { e -> log(tag).w(e) { "Sutras of $categoryId could not be loaded" } }
                .getOrNull()
            if (sutras == null) {
                updateState { copy(isLoading = false, hasError = true, title = title) }
                return@launch
            }
            updateState { copy(title = title) }
            observeSutraFavoritesUseCase()
                .map { favorites -> favorites.mapTo(HashSet(), Sutra::id) }
                .collectCatching(
                    block = { favoriteIds -> showItems(sutras, favoriteIds) },
                    catch = { e ->
                        log(tag).w(e) { "Favorite sutras could not be observed" }
                        showItems(sutras, emptySet())
                    },
                )
        }
    }

    private fun showItems(sutras: List<Sutra>, favoriteIds: Set<String>) {
        pendingToggles.entries.removeAll { (id, isFavorite) -> (id in favoriteIds) == isFavorite }
        updateState { copy(isLoading = false, items = sutras.map { it.toListItemUiModel(it.id in favoriteIds) }) }
    }

    private fun toggleFavorite(sutraId: String) {
        if (sutraId in pendingToggles) return
        val item = state.value.items.firstOrNull { it.sutraId == sutraId } ?: return
        val newFavorite = !item.isFavorite
        pendingToggles[sutraId] = newFavorite
        updateState { copy(items = items.map { if (it.sutraId == sutraId) it.copy(isFavorite = newFavorite) else it }) }
        viewModelScope.launch {
            toggleFavoriteUseCase(ContentType.SUTRA, sutraId)
                .onSuccess {
                    pendingToggles -= sutraId
                    val message = if (newFavorite) Res.string.sutra_favorite_added else Res.string.sutra_favorite_removed
                    sendEffect(SutraListEffect.ShowMessage(message))
                }
                .onFailure { e ->
                    log(tag).w(e) { "Favorite of $sutraId could not be toggled" }
                    pendingToggles -= sutraId
                    updateState { copy(items = items.map { if (it.sutraId == sutraId) it.copy(isFavorite = !newFavorite) else it }) }
                    sendEffect(SutraListEffect.ShowMessage(Res.string.sutra_favorite_failed))
                }
        }
    }
}
