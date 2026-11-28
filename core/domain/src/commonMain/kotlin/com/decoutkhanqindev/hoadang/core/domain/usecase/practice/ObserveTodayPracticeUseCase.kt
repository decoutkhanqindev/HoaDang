package com.decoutkhanqindev.hoadang.core.domain.usecase.practice

import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class ObserveTodayPracticeUseCase(private val practiceRepository: PracticeRepository) {
    operator fun invoke(today: LocalDate): Flow<PracticeStats> = practiceRepository.observeToday(today)
}
