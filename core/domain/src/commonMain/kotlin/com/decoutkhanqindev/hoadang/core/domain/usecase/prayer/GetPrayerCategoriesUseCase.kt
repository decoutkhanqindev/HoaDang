package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class GetPrayerCategoriesUseCase(private val prayerRepository: PrayerRepository) {
    suspend operator fun invoke(): Result<List<ContentCategory>> = suspendRunCatching { prayerRepository.categories() }
}
