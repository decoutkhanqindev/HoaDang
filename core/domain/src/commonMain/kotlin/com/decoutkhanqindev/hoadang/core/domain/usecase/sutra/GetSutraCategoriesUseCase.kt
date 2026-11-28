package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository

class GetSutraCategoriesUseCase(private val sutraRepository: SutraRepository) {
    suspend operator fun invoke(): Result<List<ContentCategory>> = suspendRunCatching { sutraRepository.categories() }
}
