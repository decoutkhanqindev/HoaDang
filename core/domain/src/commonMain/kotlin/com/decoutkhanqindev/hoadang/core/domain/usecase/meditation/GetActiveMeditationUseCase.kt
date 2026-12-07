package com.decoutkhanqindev.hoadang.core.domain.usecase.meditation

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository

class GetActiveMeditationUseCase(private val meditationSettingsRepository: MeditationSettingsRepository) {
    suspend operator fun invoke(): Result<MeditationSession?> =
        suspendRunCatching { meditationSettingsRepository.activeSession() }
}
