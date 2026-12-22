package com.decoutkhanqindev.hoadang.core.data.search

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.content.ContentPack
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.mapper.prayerPlainText
import com.decoutkhanqindev.hoadang.core.data.mapper.toStoredId
import com.decoutkhanqindev.hoadang.core.database.dao.ContentFtsDao
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.ftsMatchQuery
import com.decoutkhanqindev.hoadang.core.database.ftsTitleMatchQuery
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class ContentIndexer(
    private val contentPackLoader: ContentPackLoader,
    private val contentFtsDao: ContentFtsDao,
) : Tag {
    private val mutex = Mutex()
    private var indexedVersion: String? = null

    suspend fun search(foldedQuery: String, type: ContentType): List<String> {
        val match = ftsMatchQuery(foldedQuery) ?: return emptyList()
        val titleMatch = ftsTitleMatchQuery(foldedQuery) ?: return emptyList()
        ensureIndexed()
        val storedType = type.toStoredId()
        val titleIds = contentFtsDao.search(titleMatch, storedType).map { it.contentId }.toSet()
        val bodyIds = contentFtsDao.search(match, storedType).map { it.contentId }.filterNot { it in titleIds }
        return libraryOrder(type).filter { it in titleIds } + bodyIds
    }

    private suspend fun libraryOrder(type: ContentType): List<String> {
        val pack = contentPackLoader.pack()
        return when (type) {
            ContentType.PRAYER -> pack.prayers.map { it.id }
            ContentType.SUTRA -> pack.sutras.map { it.id }
        }
    }

    suspend fun ensureIndexed() = mutex.withLock {
        val pack = contentPackLoader.pack()
        val version = pack.manifest.contentVersion
        if (indexedVersion == version) return@withLock
        if (contentFtsDao.indexedVersion() != version) {
            contentFtsDao.replaceAll(rows(pack), version)
            log(tag).i { "Search index rebuilt for content $version" }
        }
        indexedVersion = version
    }

    private fun rows(pack: ContentPack): List<ContentFtsEntity> {
        val prayerType = ContentType.PRAYER.toStoredId()
        val sutraType = ContentType.SUTRA.toStoredId()
        return pack.prayers.map { prayer ->
            ContentFtsEntity(
                contentType = prayerType,
                contentId = prayer.id,
                titleFolded = prayer.title.foldVietnamese(),
                bodyFolded = prayerPlainText(prayer.body).foldVietnamese(),
            )
        } + pack.sutras.map { sutra ->
            ContentFtsEntity(
                contentType = sutraType,
                contentId = sutra.id,
                titleFolded = sutra.title.foldVietnamese(),
                bodyFolded = (listOf(sutra.intro) + sutra.parts.map { it.text }).joinToString(" ").foldVietnamese(),
            )
        }
    }
}
