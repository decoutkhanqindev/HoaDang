package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface MindfulnessSettingsRepository {
    suspend fun mindfulnessSettings(): MindfulnessSettings

    fun observeMindfulnessSettings(): Flow<MindfulnessSettings>

    suspend fun saveMindfulnessSettings(settings: MindfulnessSettings)

    suspend fun skipMindfulnessUntil(date: LocalDate)
}
