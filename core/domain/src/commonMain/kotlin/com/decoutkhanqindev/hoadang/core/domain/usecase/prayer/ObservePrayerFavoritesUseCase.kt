package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow

class ObservePrayerFavoritesUseCase(private val prayerRepository: PrayerRepository) {
    operator fun invoke(): Flow<List<Prayer>> = prayerRepository.observeFavorites()
}
