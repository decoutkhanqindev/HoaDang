package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import kotlinx.coroutines.flow.Flow

interface ReadingStateRepository {
    fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?>

    suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int)

    suspend fun toggleFavorite(contentType: ContentType, contentId: String)

    fun observeInProgress(): Flow<ReadingState?>
}
