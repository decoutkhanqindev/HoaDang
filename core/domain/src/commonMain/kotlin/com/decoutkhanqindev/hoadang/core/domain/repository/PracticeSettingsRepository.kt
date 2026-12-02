package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSettings
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import kotlinx.coroutines.flow.Flow

interface PracticeSettingsRepository {
    fun observePracticeSettings(): Flow<PracticeSettings>

    suspend fun saveInstrumentSettings(settings: InstrumentSettings)

    suspend fun saveStrikeCount(count: StrikeCount)

    suspend fun saveMalaSettings(settings: MalaSettings)

    suspend fun saveMalaProgress(progress: MalaProgress)
}
