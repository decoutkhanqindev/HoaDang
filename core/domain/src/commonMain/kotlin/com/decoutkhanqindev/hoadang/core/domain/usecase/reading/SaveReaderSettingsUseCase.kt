package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository

class SaveReaderSettingsUseCase(private val readerSettingsRepository: ReaderSettingsRepository) {
    suspend operator fun invoke(settings: ReaderSettings): Result<Unit> = suspendRunCatching {
        readerSettingsRepository.saveReaderSettings(
            settings.copy(fontStep = settings.fontStep.coerceIn(0, ReaderSettings.MAX_FONT_STEP)),
        )
    }
}
