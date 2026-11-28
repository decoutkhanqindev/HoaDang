package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class ObserveOfferingChecklistUseCase(
    private val occasionRepository: OccasionRepository,
) {
    operator fun invoke(key: String, instanceDate: LocalDate): Flow<Set<Int>> {
        return occasionRepository.offeringChecks(key, instanceDate)
    }
}
