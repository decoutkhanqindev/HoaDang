package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByCategoryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.ObservePrayerFavoritesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toListItemUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state.PrayerCategoryState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_added
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_removed
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PrayerCategoryViewModel(
    private val categoryId: String,
    private val getPrayerCategoriesUseCase: GetPrayerCategoriesUseCase,
    private val getPrayersByCategoryUseCase: GetPrayersByCategoryUseCase,
    private val observePrayerFavoritesUseCase: ObservePrayerFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
) : BaseViewModel<PrayerCategoryState, PrayerCategoryIntent, PrayerCategoryEffect>(PrayerCategoryState()) {
    private var loadJob: Job? = null
    private val pendingToggles = mutableMapOf<String, Boolean>()

    init {
        load()
    }

    override fun onIntent(intent: PrayerCategoryIntent) {
        when (intent) {
            is PrayerCategoryIntent.NavigateToPrayer ->
                sendEffect(PrayerCategoryEffect.NavigateToPrayer(intent.prayerId, SOURCE_CATEGORY))
            is PrayerCategoryIntent.ToggleFavorite -> toggleFavorite(intent.prayerId)
            PrayerCategoryIntent.NavigateBack -> sendEffect(PrayerCategoryEffect.NavigateBack)
            PrayerCategoryIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val title = getPrayerCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Prayer categories could not be loaded" } }
                .getOrNull()
                ?.firstOrNull { it.id == categoryId }
                ?.name
                .orEmpty()
            val prayers = getPrayersByCategoryUseCase(categoryId)
                .onFailure { e -> log(tag).w(e) { "Prayers of $categoryId could not be loaded" } }
                .getOrNull()
            if (prayers == null) {
                updateState { copy(isLoading = false, hasError = true, title = title) }
                return@launch
            }
            updateState { copy(title = title) }
            observePrayerFavoritesUseCase()
                .map { favorites -> favorites.mapTo(HashSet(), Prayer::id) }
                .collectCatching(
                    block = { favoriteIds -> showItems(prayers, favoriteIds) },
                    catch = { e ->
                        log(tag).w(e) { "Favorite prayers could not be observed" }
                        showItems(prayers, emptySet())
                    },
                )
        }
    }

    private fun showItems(prayers: List<Prayer>, favoriteIds: Set<String>) {
        pendingToggles.entries.removeAll { (id, isFavorite) -> (id in favoriteIds) == isFavorite }
        updateState { copy(isLoading = false, items = prayers.map { it.toListItemUiModel(it.id in favoriteIds) }) }
    }

    private fun toggleFavorite(prayerId: String) {
        if (prayerId in pendingToggles) return
        val item = state.value.items.firstOrNull { it.prayerId == prayerId } ?: return
        val newFavorite = !item.isFavorite
        pendingToggles[prayerId] = newFavorite
        updateState { copy(items = items.map { if (it.prayerId == prayerId) it.copy(isFavorite = newFavorite) else it }) }
        viewModelScope.launch {
            toggleFavoriteUseCase(ContentType.PRAYER, prayerId)
                .onSuccess {
                    pendingToggles -= prayerId
                    val message = if (newFavorite) Res.string.prayer_favorite_added else Res.string.prayer_favorite_removed
                    sendEffect(PrayerCategoryEffect.ShowMessage(message))
                }
                .onFailure { e ->
                    log(tag).w(e) { "Favorite of $prayerId could not be toggled" }
                    pendingToggles -= prayerId
                    updateState { copy(items = items.map { if (it.prayerId == prayerId) it.copy(isFavorite = !newFavorite) else it }) }
                    sendEffect(PrayerCategoryEffect.ShowMessage(Res.string.prayer_favorite_failed))
                }
        }
    }

    companion object {
        const val SOURCE_CATEGORY = "category"
    }
}
