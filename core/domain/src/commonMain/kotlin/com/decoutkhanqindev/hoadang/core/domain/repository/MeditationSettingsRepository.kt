package com.decoutkhanqindev.hoadang.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface MeditationSettingsRepository {
    fun observeHasActiveSession(): Flow<Boolean>
}
