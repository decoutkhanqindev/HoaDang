package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import com.decoutkhanqindev.hoadang.core.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Instant

class FakePrayerRepository(private val prayers: List<Prayer> = emptyList()) : PrayerRepository {
    var searchCount = 0
        private set

    override suspend fun categories(): List<ContentCategory> =
        prayers.groupBy { it.categoryId }.map { (id, items) -> ContentCategory(id, id, items.size, id) }

    override suspend fun byCategory(categoryId: String): List<Prayer> = prayers.filter { it.categoryId == categoryId }

    override suspend fun search(foldedQuery: String): List<Prayer> {
        searchCount++
        return prayers.filter { foldedQuery in it.title.foldVietnamese() }
    }

    override suspend fun get(id: String): Prayer? = prayers.find { it.id == id }

    override fun observeFavorites(): Flow<List<Prayer>> = flowOf(emptyList())

    override fun observeRecent(limit: Int): Flow<List<RecentPrayer>> = flowOf(prayers.take(limit).map { RecentPrayer(it, Instant.fromEpochMilliseconds(0)) })
}
