package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository

class FakeMindfulnessSettingsRepository(private val settings: MindfulnessSettings) : MindfulnessSettingsRepository {
    override suspend fun mindfulnessSettings(): MindfulnessSettings = settings
}
