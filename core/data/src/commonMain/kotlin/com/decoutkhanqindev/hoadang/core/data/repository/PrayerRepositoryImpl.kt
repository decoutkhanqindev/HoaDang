package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toStoredId
import com.decoutkhanqindev.hoadang.core.data.search.ContentIndexer
import com.decoutkhanqindev.hoadang.core.database.dao.ReadingStateDao
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

internal class PrayerRepositoryImpl(
    private val contentPackLoader: ContentPackLoader,
    private val readingStateDao: ReadingStateDao,
    private val contentIndexer: ContentIndexer,
) : PrayerRepository, Tag {
    private val type = ContentType.PRAYER.toStoredId()

    override suspend fun categories(): List<ContentCategory> = readPack(contentPackLoader, emptyList()) { pack ->
        val counts = pack.prayers.groupingBy { it.categoryId }.eachCount()
        pack.prayerCategories.map { it.toDomain(count = counts[it.id] ?: 0) }
    }

    override suspend fun byCategory(categoryId: String): List<Prayer> = readPack(contentPackLoader, emptyList()) { pack ->
        pack.prayers.filter { it.categoryId == categoryId }.map { it.toDomain() }
    }

    override suspend fun search(foldedQuery: String): List<Prayer> =
        readOrFallback(fallback = emptyList(), context = Dispatchers.Default) {
            prayersOf(contentIndexer.search(foldedQuery, ContentType.PRAYER))
        }

    override suspend fun get(id: String): Prayer? = readPack(contentPackLoader, null) { pack ->
        pack.prayers.firstOrNull { it.id == id }?.toDomain()
    }

    override fun observeFavorites(): Flow<List<Prayer>> =
        readingStateDao.observeFavorites(type)
            .map { states -> prayersOf(states.map(ReadingStateEntity::contentId)) }
            .orFallback(this, emptyList())

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> =
        readingStateDao.observeRecent(type, limit + RECENT_LOOKAHEAD)
            .map { states ->
                val byId = prayersOf(states.map(ReadingStateEntity::contentId)).associateBy { it.id }
                states.mapNotNull { state ->
                    val prayer = byId[state.contentId] ?: return@mapNotNull null
                    val openedAt = state.lastOpenedAtMillis ?: return@mapNotNull null
                    RecentPrayer(prayer, Instant.fromEpochMilliseconds(openedAt))
                }.take(limit)
            }
            .orFallback(this, emptyList())

    private suspend fun prayersOf(ids: List<String>): List<Prayer> = readPack(contentPackLoader, emptyList()) { pack ->
        val byId = pack.prayers.associateBy { it.id }
        ids.mapNotNull { byId[it]?.toDomain() }
    }

    private companion object {
        const val RECENT_LOOKAHEAD = 10
    }
}
