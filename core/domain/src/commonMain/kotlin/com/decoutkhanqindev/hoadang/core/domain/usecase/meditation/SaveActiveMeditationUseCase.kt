package com.decoutkhanqindev.hoadang.core.domain.usecase.meditation

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository

class SaveActiveMeditationUseCase(private val meditationSettingsRepository: MeditationSettingsRepository) {
    suspend operator fun invoke(session: MeditationSession): Result<Unit> =
        suspendRunCatching { meditationSettingsRepository.saveActiveSession(session) }
}
