package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository

class GetReminderOccasionsUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(): Result<List<Occasion>> = suspendRunCatching {
        occasionRepository.occasions().filter { it.rule !is OccasionDateRule.LunarMonthly }
    }
}
