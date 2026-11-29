package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toStoredId
import com.decoutkhanqindev.hoadang.core.database.dao.ReadingStateDao
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.repository.ReadingStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

internal class ReadingStateRepositoryImpl(
    private val readingStateDao: ReadingStateDao,
    private val clock: Clock = Clock.System,
) : ReadingStateRepository, Tag {
    private val mutex = Mutex()

    override fun observe(contentType: ContentType, contentId: String): Flow<ReadingState?> =
        readingStateDao.observe(contentType.toStoredId(), contentId)
            .map { it?.toDomain() }
            .orFallback(this, null)

    override suspend fun savePosition(contentType: ContentType, contentId: String, partIndex: Int, offset: Int) =
        update(contentType, contentId) { current ->
            current.copy(partIndex = partIndex, charOffset = offset, lastOpenedAtMillis = clock.now().toEpochMilliseconds())
        }

    override suspend fun toggleFavorite(contentType: ContentType, contentId: String) =
        update(contentType, contentId) { current -> current.copy(isFavorite = !current.isFavorite) }

    override fun observeInProgress(): Flow<ReadingState?> =
        readingStateDao.observeLatestOpened(ContentType.SUTRA.toStoredId())
            .map { it?.toDomain() }
            .orFallback(this, null)

    private suspend fun update(
        contentType: ContentType,
        contentId: String,
        transform: (ReadingStateEntity) -> ReadingStateEntity,
    ) = logOnFailure {
        val type = contentType.toStoredId()
        mutex.withLock {
            val current = readingStateDao.get(type, contentId) ?: ReadingStateEntity(
                contentType = type,
                contentId = contentId,
                partIndex = 0,
                charOffset = 0,
                isFavorite = false,
                lastOpenedAtMillis = null,
            )
            readingStateDao.upsert(transform(current))
        }
    }
}
