package com.decoutkhanqindev.hoadang.feature.sutra.di

import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.SutrasViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.SutraSearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureSutraModule = module {
    viewModel {
        SutrasViewModel(
            getSutraCategoriesUseCase = get(),
            observeSutraFavoritesUseCase = get(),
            observeInProgressUseCase = get(),
        )
    }
    viewModel { (categoryId: String) ->
        SutraListViewModel(
            categoryId = categoryId,
            getSutraCategoriesUseCase = get(),
            getSutrasByCategoryUseCase = get(),
            observeSutraFavoritesUseCase = get(),
            toggleFavoriteUseCase = get(),
        )
    }
    viewModel { (sutraId: String) ->
        SutraViewModel(
            sutraId = sutraId,
            getSutraUseCase = get(),
            getSutraCategoriesUseCase = get(),
            getContentInfoUseCase = get(),
            observeReadingStateUseCase = get(),
            toggleFavoriteUseCase = get(),
        )
    }
    viewModel {
        SutraSearchViewModel(
            searchSutrasUseCase = get(),
            getSutraCategoriesUseCase = get(),
            analytics = get(),
        )
    }
}
