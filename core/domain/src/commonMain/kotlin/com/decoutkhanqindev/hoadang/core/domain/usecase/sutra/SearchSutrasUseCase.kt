package com.decoutkhanqindev.hoadang.core.domain.usecase.sutra

import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository

class SearchSutrasUseCase(private val sutraRepository: SutraRepository) {
    suspend operator fun invoke(query: String): Result<List<Sutra>> = suspendRunCatching {
        val folded = query.foldVietnamese()
        if (folded.isEmpty()) emptyList() else sutraRepository.search(folded)
    }
}
