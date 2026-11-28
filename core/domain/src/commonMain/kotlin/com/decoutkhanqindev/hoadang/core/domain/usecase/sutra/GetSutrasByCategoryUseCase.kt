package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository

class GetSutrasByCategoryUseCase(private val sutraRepository: SutraRepository) {
    suspend operator fun invoke(categoryId: String): Result<List<Sutra>> =
        suspendRunCatching { sutraRepository.byCategory(categoryId) }
}
