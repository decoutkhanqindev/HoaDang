package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings

interface MindfulnessSettingsRepository {
    suspend fun mindfulnessSettings(): MindfulnessSettings
}
