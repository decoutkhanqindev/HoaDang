package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import kotlinx.coroutines.flow.Flow

interface MeditationSettingsRepository {
    fun observeHasActiveSession(): Flow<Boolean>

    fun observeMeditationSettings(): Flow<MeditationSettings>

    suspend fun saveMeditationSettings(settings: MeditationSettings)

    suspend fun activeSession(): MeditationSession?

    suspend fun saveActiveSession(session: MeditationSession?)
}
