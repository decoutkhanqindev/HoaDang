package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow

class ObserveRecentPrayersUseCase(private val prayerRepository: PrayerRepository) {
    operator fun invoke(limit: Int): Flow<List<Prayer>> = prayerRepository.observeRecent(limit)
}
