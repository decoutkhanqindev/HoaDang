package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository

class GetPersonalEventUseCase(
    private val personalEventRepository: PersonalEventRepository,
) {
    suspend operator fun invoke(id: Long): Result<PersonalEvent?> = suspendRunCatching {
        personalEventRepository.get(id)
    }
}
