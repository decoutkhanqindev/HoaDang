package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository

class SaveReadingPositionUseCase(private val readingStateRepository: ReadingStateRepository) {
    suspend operator fun invoke(type: ContentType, id: String, partIndex: Int, offset: Int): Result<Unit> =
        suspendRunCatching { readingStateRepository.savePosition(type, id, partIndex, offset) }
}
