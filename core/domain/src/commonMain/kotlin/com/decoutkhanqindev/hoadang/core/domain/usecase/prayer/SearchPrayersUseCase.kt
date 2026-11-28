package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class SearchPrayersUseCase(private val prayerRepository: PrayerRepository) {
    suspend operator fun invoke(query: String): Result<List<Prayer>> = suspendRunCatching {
        val folded = query.foldVietnamese()
        if (folded.isEmpty()) emptyList() else prayerRepository.search(folded)
    }
}
