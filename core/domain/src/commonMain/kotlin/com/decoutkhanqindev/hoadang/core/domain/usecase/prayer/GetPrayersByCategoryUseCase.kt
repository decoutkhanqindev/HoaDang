package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class GetPrayersByCategoryUseCase(private val prayerRepository: PrayerRepository) {
    suspend operator fun invoke(categoryId: String): Result<List<Prayer>> =
        suspendRunCatching { prayerRepository.byCategory(categoryId) }
}
