package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.datetime.LocalDate

class ToggleOfferingItemUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(key: String, instanceDate: LocalDate, index: Int): Result<Unit> =
        suspendRunCatching {
            occasionRepository.toggleOffering(key, instanceDate, index)
        }
}
