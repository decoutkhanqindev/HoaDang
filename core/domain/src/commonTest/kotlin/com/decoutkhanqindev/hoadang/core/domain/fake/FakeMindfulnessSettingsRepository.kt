package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import kotlinx.datetime.LocalDate

class FakeMindfulnessSettingsRepository(private var settings: MindfulnessSettings) : MindfulnessSettingsRepository {
    override suspend fun mindfulnessSettings(): MindfulnessSettings = settings

    override suspend fun skipMindfulnessUntil(date: LocalDate) {
        settings = settings.copy(skipUntil = date)
    }
}
