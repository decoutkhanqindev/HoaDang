package com.decoutkhanqindev.hoadang.core.domain.fake

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.datetime.LocalDate

class FakeMindfulnessSettingsRepository(private var settings: MindfulnessSettings) : MindfulnessSettingsRepository {
    override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = flow { emit(mindfulnessSettings()) }

    override suspend fun mindfulnessSettings(): MindfulnessSettings = settings

    override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) {
        this.settings = settings
    }

    override suspend fun skipMindfulnessUntil(date: LocalDate) {
        settings = settings.copy(skipUntil = date)
    }
}
