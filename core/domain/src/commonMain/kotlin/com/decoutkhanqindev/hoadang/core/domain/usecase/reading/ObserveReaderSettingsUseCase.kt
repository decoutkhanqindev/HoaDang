package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveReaderSettingsUseCase(private val readerSettingsRepository: ReaderSettingsRepository) {
    operator fun invoke(): Flow<ReaderSettings> = readerSettingsRepository.observeReaderSettings()
}
