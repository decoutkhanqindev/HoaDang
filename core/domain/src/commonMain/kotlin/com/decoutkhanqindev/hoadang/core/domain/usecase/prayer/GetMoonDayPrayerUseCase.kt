package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.occurrence.moonDayPrayerId
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository

class GetMoonDayPrayerUseCase(
    private val occasionRepository: OccasionRepository,
) {
    suspend operator fun invoke(lunarDay: Int): Result<String?> = suspendRunCatching {
        occasionRepository.occasions().moonDayPrayerId(lunarDay)
    }
}
