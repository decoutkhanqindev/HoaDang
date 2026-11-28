package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import kotlinx.coroutines.flow.Flow

class ObserveReadingStateUseCase(private val readingStateRepository: ReadingStateRepository) {
    operator fun invoke(type: ContentType, id: String): Flow<ReadingState?> = readingStateRepository.observe(type, id)
}
