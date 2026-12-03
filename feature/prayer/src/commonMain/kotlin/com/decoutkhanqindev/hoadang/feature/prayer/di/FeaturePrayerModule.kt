package com.decoutkhanqindev.hoadang.feature.prayer.di

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featurePrayerModule = module {
    viewModel { (contentType: String, contentId: String) ->
        ReaderViewModel(
            contentType = contentType,
            contentId = contentId,
            getReadableUseCase = get(),
            observeReadingStateUseCase = get(),
            saveReadingPositionUseCase = get(),
            observeReaderSettingsUseCase = get(),
            saveReaderSettingsUseCase = get(),
        )
    }
}
