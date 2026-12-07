package com.decoutkhanqindev.hoadang.core.domain.usecase.meditation

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import kotlin.time.Instant

class FinishMeditationUseCase(
    private val meditationSettingsRepository: MeditationSettingsRepository,
    private val practiceRepository: PracticeRepository,
) {
    suspend operator fun invoke(startedAt: Instant, durationSeconds: Int): Result<Unit> = suspendRunCatching {
        meditationSettingsRepository.saveActiveSession(null)
        if (durationSeconds > 0) {
            practiceRepository.record(
                PracticeSession(id = 0, type = PracticeType.MEDITATION, startedAt = startedAt, durationSeconds = durationSeconds, count = 0),
            )
        }
    }
}
