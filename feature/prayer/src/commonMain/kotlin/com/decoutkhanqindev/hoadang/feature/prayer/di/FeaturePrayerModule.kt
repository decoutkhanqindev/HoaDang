package com.decoutkhanqindev.hoadang.feature.prayer.di

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.PrayerCategoryViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.PrayersViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.PrayerSearchViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featurePrayerModule = module {
    viewModel {
        PrayersViewModel(
            getPrayerCategoriesUseCase = get(),
            observePrayerFavoritesUseCase = get(),
            observeRecentPrayersUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        PrayerSearchViewModel(
            searchPrayersUseCase = get(),
            getPrayerCategoriesUseCase = get(),
            analytics = get(),
        )
    }
    viewModel { (categoryId: String) ->
        PrayerCategoryViewModel(
            categoryId = categoryId,
            getPrayerCategoriesUseCase = get(),
            getPrayersByCategoryUseCase = get(),
            observePrayerFavoritesUseCase = get(),
            toggleFavoriteUseCase = get(),
        )
    }
    viewModel { (contentType: String, contentId: String) ->
        ReaderViewModel(
            contentType = contentType,
            contentId = contentId,
            getReadableUseCase = get(),
            observeReadingStateUseCase = get(),
            saveReadingPositionUseCase = get(),
            observeReaderSettingsUseCase = get(),
            saveReaderSettingsUseCase = get(),
            analytics = get(),
        )
    }
    viewModel { (args: PrayerArgs) ->
        PrayerViewModel(
            args = args,
            getPrayersByIdsUseCase = get(),
            getPrayerUseCase = get(),
            getPrayerCategoriesUseCase = get(),
            getContentInfoUseCase = get(),
            observeDevoteeInfoUseCase = get(),
            observeReadingStateUseCase = get(),
            saveReadingPositionUseCase = get(),
            toggleFavoriteUseCase = get(),
            observeReaderSettingsUseCase = get(),
            saveReaderSettingsUseCase = get(),
            observeMonthGridUseCase = get(),
            getLunarMonthGridUseCase = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
