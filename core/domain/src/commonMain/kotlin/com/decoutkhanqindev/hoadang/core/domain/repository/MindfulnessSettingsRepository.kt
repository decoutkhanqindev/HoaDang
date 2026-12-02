package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import kotlinx.datetime.LocalDate

interface MindfulnessSettingsRepository {
    suspend fun mindfulnessSettings(): MindfulnessSettings

    suspend fun skipMindfulnessUntil(date: LocalDate)
}
