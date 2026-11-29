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
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class SutraRepositoryImpl(
    private val contentPackLoader: ContentPackLoader,
    private val readingStateDao: ReadingStateDao,
    private val contentIndexer: ContentIndexer,
) : SutraRepository, Tag {
    override suspend fun categories(): List<ContentCategory> = readPack(contentPackLoader, emptyList()) { pack ->
        val counts = pack.sutras.groupingBy { it.categoryId }.eachCount()
        pack.sutraCategories.map { it.toDomain(count = counts[it.id] ?: 0) }
    }

    override suspend fun byCategory(categoryId: String): List<Sutra> = readPack(contentPackLoader, emptyList()) { pack ->
        pack.sutras.filter { it.categoryId == categoryId }.map { it.toDomain() }
    }

    override suspend fun search(foldedQuery: String): List<Sutra> =
        readOrFallback(fallback = emptyList(), context = Dispatchers.Default) {
            sutrasOf(contentIndexer.search(foldedQuery, ContentType.SUTRA))
        }

    override suspend fun get(id: String): Sutra? = readPack(contentPackLoader, null) { pack ->
        pack.sutras.firstOrNull { it.id == id }?.toDomain()
    }

    override fun observeFavorites(): Flow<List<Sutra>> =
        readingStateDao.observeFavorites(ContentType.SUTRA.toStoredId())
            .map { states -> sutrasOf(states.map(ReadingStateEntity::contentId)) }
            .orFallback(this, emptyList())

    private suspend fun sutrasOf(ids: List<String>): List<Sutra> = readPack(contentPackLoader, emptyList()) { pack ->
        val byId = pack.sutras.associateBy { it.id }
        ids.mapNotNull { byId[it]?.toDomain() }
    }
}
