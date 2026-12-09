package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository

class RemoveCustomOfferingUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(key: String, id: Long): Result<Unit> = suspendRunCatching {
        occasionRepository.removeCustomOffering(key, id)
    }
}
