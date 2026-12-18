package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.data.repository.PrayerRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.search.ContentIndexer
import com.decoutkhanqindev.hoadang.core.database.dao.ContentFtsDao
import com.decoutkhanqindev.hoadang.core.database.dao.ReadingStateDao
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsMatch
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PrayerRepositoryImplTest {
    @Test
    fun `observeRecent still fills the limit when recent rows point to removed prayers`() = runTest {
        val loader = TestContentPack.loader()
        val dao = FakeReadingStateDaoForRecent()
        val ftsDao = FakeContentFtsDaoForRecent()
        val indexer = ContentIndexer(loader, ftsDao)
        val repository = PrayerRepositoryImpl(loader, dao, indexer)

        val result = repository.observeRecent(limit = 3).first()

        assertEquals(listOf("p3", "p1", "p2"), result.map { it.prayer.id })
    }
}

internal class FakeReadingStateDaoForRecent : ReadingStateDao {
    override fun observe(contentType: String, contentId: String) = flowOf<ReadingStateEntity?>(null)

    override suspend fun get(contentType: String, contentId: String): ReadingStateEntity? = null

    override suspend fun upsert(entity: ReadingStateEntity) {}

    override fun observeFavorites(contentType: String) = flowOf<List<ReadingStateEntity>>(emptyList())

    override fun observeRecent(contentType: String, limit: Int) = flowOf(
        listOf(
            ReadingStateEntity("prayer", "p3", 0, 0, isFavorite = false, lastOpenedAtMillis = 3000),
            ReadingStateEntity("prayer", "missing1", 0, 0, isFavorite = false, lastOpenedAtMillis = 2500),
            ReadingStateEntity("prayer", "p1", 0, 0, isFavorite = false, lastOpenedAtMillis = 2000),
            ReadingStateEntity("prayer", "missing2", 0, 0, isFavorite = false, lastOpenedAtMillis = 1500),
            ReadingStateEntity("prayer", "p2", 0, 0, isFavorite = false, lastOpenedAtMillis = 1000),
        ).take(limit),
    )

    override fun observeLatestOpened(contentType: String) = flowOf<ReadingStateEntity?>(null)

    override suspend fun getAll(): List<ReadingStateEntity> = emptyList()

    override suspend fun insertAll(entities: List<ReadingStateEntity>) {}

    override suspend fun deleteAll() {}
}

internal class FakeContentFtsDaoForRecent : ContentFtsDao() {
    override suspend fun insertAll(rows: List<ContentFtsEntity>) {}
    override suspend fun deleteAll() {}
    override suspend fun indexedVersion(): String? = null
    override suspend fun search(match: String, contentType: String): List<ContentFtsMatch> = emptyList()
    override suspend fun count(): Int = 0
}
