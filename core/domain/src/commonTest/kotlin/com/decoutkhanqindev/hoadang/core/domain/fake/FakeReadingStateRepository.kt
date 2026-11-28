package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeReadingStateRepository : ReadingStateRepository {
    val inProgress = MutableStateFlow<ReadingState?>(null)

    override fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?> =
        inProgress.map { state -> state?.takeIf { it.contentType == contentType && it.contentId == contentId } }

    override suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int) {
        val isFavorite = inProgress.value?.takeIf { it.contentId == contentId }?.isFavorite ?: false
        inProgress.value = ReadingState(contentType, contentId, partIndex, offset, isFavorite, null)
    }

    override suspend fun toggleFavorite(contentType: ContentType, contentId: String) {
        val current = inProgress.value?.takeIf { it.contentType == contentType && it.contentId == contentId }
            ?: ReadingState(contentType, contentId, 0, 0, false, null)
        inProgress.value = current.copy(isFavorite = !current.isFavorite)
    }

    override fun observeInProgress(): Flow<ReadingState?> = inProgress
}
