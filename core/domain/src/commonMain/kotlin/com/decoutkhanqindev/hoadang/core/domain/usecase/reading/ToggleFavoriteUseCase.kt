package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository

class ToggleFavoriteUseCase(private val readingStateRepository: ReadingStateRepository) {
    suspend operator fun invoke(type: ContentType, id: String): Result<Unit> =
        suspendRunCatching { readingStateRepository.toggleFavorite(type, id) }
}
