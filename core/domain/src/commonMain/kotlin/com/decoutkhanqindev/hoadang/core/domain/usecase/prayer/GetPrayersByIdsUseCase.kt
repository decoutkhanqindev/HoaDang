package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class GetPrayersByIdsUseCase(private val prayerRepository: PrayerRepository) {
    suspend operator fun invoke(ids: List<String>): Result<List<Prayer>> =
        suspendRunCatching { ids.mapNotNull { prayerRepository.get(it) } }
}
