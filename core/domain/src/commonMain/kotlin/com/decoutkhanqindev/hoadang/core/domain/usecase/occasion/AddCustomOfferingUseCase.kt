package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository

class AddCustomOfferingUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(key: String, text: String): Result<Unit> = suspendRunCatching {
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Custom offering text is blank" }
        occasionRepository.addCustomOffering(key, trimmed.take(MAX_LENGTH))
    }

    companion object {
        const val MAX_LENGTH = 60
    }
}
