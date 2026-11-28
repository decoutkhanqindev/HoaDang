package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadableContent
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository

class GetReadableUseCase(
    private val prayerRepository: PrayerRepository,
    private val sutraRepository: SutraRepository,
    private val contentRepository: ContentRepository,
) {
    suspend operator fun invoke(type: ContentType, id: String): Result<ReadableContent?> = suspendRunCatching {
        val contentVersion = contentRepository.info().contentVersion
        when (type) {
            ContentType.SUTRA -> sutraRepository.get(id)?.let {
                ReadableContent(type, it.id, it.title, it.code, contentVersion, it.parts)
            }
            ContentType.PRAYER -> prayerRepository.get(id)?.let {
                ReadableContent(type, it.id, it.title, it.code, contentVersion, emptyList())
            }
        }
    }
}
