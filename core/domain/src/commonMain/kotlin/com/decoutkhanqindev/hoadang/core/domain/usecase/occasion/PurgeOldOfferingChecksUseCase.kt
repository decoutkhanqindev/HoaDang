package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

class PurgeOldOfferingChecksUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(today: LocalDate): Result<Unit> = suspendRunCatching {
        occasionRepository.deleteOfferingChecksBefore(today.minus(KEEP_YEARS, DateTimeUnit.YEAR))
    }

    companion object {
        const val KEEP_YEARS = 1
    }
}
