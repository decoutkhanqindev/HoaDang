package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository

class RecordPracticeSessionUseCase(private val practiceRepository: PracticeRepository) {
    suspend operator fun invoke(session: PracticeSession): Result<Unit> =
        suspendRunCatching { practiceRepository.record(session) }
}
