package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.toDetailUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraEffect
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraState
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_added
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_failed
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_favorite_removed
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SutraViewModel(
    private val sutraId: String,
    private val getSutraUseCase: GetSutraUseCase,
    private val getSutraCategoriesUseCase: GetSutraCategoriesUseCase,
    private val getContentInfoUseCase: GetContentInfoUseCase,
    private val observeReadingStateUseCase: ObserveReadingStateUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
) : BaseViewModel<SutraState, SutraIntent, SutraEffect>(SutraState()) {
    private var loadJob: Job? = null
    private var isTogglingFavorite = false

    init {
        load()
    }

    override fun onIntent(intent: SutraIntent) {
        when (intent) {
            SutraIntent.NavigateToReader -> navigateToReader()
            SutraIntent.ToggleFavorite -> toggleFavorite()
            SutraIntent.ShareSutra -> shareSutra()
            SutraIntent.NavigateBack -> sendEffect(SutraEffect.NavigateBack(isMissing = false))
            SutraIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val sutra = getSutraUseCase(sutraId)
                .onFailure { e -> log(tag).w(e) { "Sutra $sutraId could not be loaded" } }
                .getOrElse {
                    updateState { copy(isLoading = false, hasError = true) }
                    return@launch
                }
            if (sutra == null) {
                sendEffect(SutraEffect.NavigateBack(isMissing = true))
                return@launch
            }
            val categoryName = getSutraCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Sutra categories could not be loaded" } }
                .getOrNull()
                ?.firstOrNull { it.id == sutra.categoryId }
                ?.name
                .orEmpty()
            val contentInfo = getContentInfoUseCase()
                .onFailure { e -> log(tag).w(e) { "Content info could not be loaded" } }
                .getOrNull()
            updateState { copy(isLoading = false, detail = sutra.toDetailUiModel(categoryName, contentInfo)) }
            observeReadingStateUseCase(ContentType.SUTRA, sutraId).collectCatching(
                block = { reading ->
                    updateState {
                        copy(
                            isFavorite = if (isTogglingFavorite) isFavorite else reading?.isFavorite == true,
                            hasProgress = reading.hasProgress(),
                        )
                    }
                },
                catch = { e -> log(tag).w(e) { "Reading state of $sutraId could not be observed" } },
            )
        }
    }

    private fun navigateToReader() {
        if (state.value.detail == null) return
        sendEffect(SutraEffect.NavigateToReader(sutraId))
    }

    private fun toggleFavorite() {
        if (isTogglingFavorite || state.value.detail == null) return
        val wasFavorite = state.value.isFavorite
        isTogglingFavorite = true
        updateState { copy(isFavorite = !wasFavorite) }
        viewModelScope.launch {
            toggleFavoriteUseCase(ContentType.SUTRA, sutraId)
                .onSuccess {
                    sendEffect(
                        SutraEffect.ShowMessage(if (wasFavorite) Res.string.sutra_favorite_removed else Res.string.sutra_favorite_added),
                    )
                }
                .onFailure { e ->
                    log(tag).w(e) { "Favorite of $sutraId could not be toggled" }
                    updateState { copy(isFavorite = wasFavorite) }
                    sendEffect(SutraEffect.ShowMessage(Res.string.sutra_favorite_failed))
                }
            isTogglingFavorite = false
        }
    }

    private fun shareSutra() {
        val detail = state.value.detail ?: return
        sendEffect(SutraEffect.ShareSutra(title = detail.title, intro = detail.intro, translator = detail.translator))
    }

    private fun ReadingState?.hasProgress(): Boolean = this != null && (partIndex > 0 || offset > 0)
}
