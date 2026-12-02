package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository

class GetAnniversaryPrayerUseCase(
    private val contentRepository: ContentRepository,
    private val prayerRepository: PrayerRepository,
) {
    suspend operator fun invoke(kind: AnniversaryKind): Result<Prayer?> = suspendRunCatching {
        contentRepository.anniversaryRules().prayerIds[kind]?.let { prayerRepository.get(it) }
    }
}
