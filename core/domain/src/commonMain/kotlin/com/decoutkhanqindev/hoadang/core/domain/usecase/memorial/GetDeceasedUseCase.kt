package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository

class GetDeceasedUseCase(
    private val deceasedRepository: DeceasedRepository,
) {
    suspend operator fun invoke(id: Long): Result<Deceased?> = suspendRunCatching {
        deceasedRepository.get(id)
    }
}
