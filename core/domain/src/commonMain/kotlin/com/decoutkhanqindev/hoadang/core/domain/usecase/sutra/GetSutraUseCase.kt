package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository

class GetSutraUseCase(private val sutraRepository: SutraRepository) {
    suspend operator fun invoke(id: String): Result<Sutra?> = suspendRunCatching { sutraRepository.get(id) }
}
