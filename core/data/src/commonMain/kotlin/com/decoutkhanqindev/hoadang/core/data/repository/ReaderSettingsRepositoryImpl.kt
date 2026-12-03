package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.data.mapper.toEnumOrNull
import com.decoutkhanqindev.hoadang.core.data.mapper.toStoredId
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.datastore.model.DisplayPrefs
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReaderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

internal class ReaderSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : ReaderSettingsRepository {
    override fun observeReaderSettings(): Flow<ReaderSettings> =
        dataStoreManager.display
            .filterNotNull()
            .map { it.toReaderSettings() }
            .distinctUntilChanged()

    override suspend fun saveReaderSettings(settings: ReaderSettings) {
        dataStoreManager.updateDisplay {
            it.copy(
                readerFontStep = settings.fontStep,
                readerBackground = settings.background.toStoredId(),
                readerLineSpacing = settings.lineSpacing.toStoredId(),
                isKeepScreenOnWhileReading = settings.isKeepScreenOn,
            )
        }.join()
    }
}

private fun DisplayPrefs.toReaderSettings() = ReaderSettings(
    fontStep = readerFontStep.coerceIn(0, ReaderSettings.MAX_FONT_STEP),
    background = readerBackground.toEnumOrNull<ReaderBackground>() ?: ReaderBackground.LIGHT,
    lineSpacing = readerLineSpacing.toEnumOrNull<ReaderLineSpacing>() ?: ReaderLineSpacing.WIDE,
    isKeepScreenOn = isKeepScreenOnWhileReading,
)
