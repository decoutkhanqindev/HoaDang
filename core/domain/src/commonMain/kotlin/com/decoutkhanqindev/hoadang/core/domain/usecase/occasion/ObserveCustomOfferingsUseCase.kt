package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow

class ObserveCustomOfferingsUseCase(
    private val occasionRepository: OccasionRepository,
) {
    operator fun invoke(key: String): Flow<List<CustomOffering>> {
        return occasionRepository.customOfferings(key)
    }
}
