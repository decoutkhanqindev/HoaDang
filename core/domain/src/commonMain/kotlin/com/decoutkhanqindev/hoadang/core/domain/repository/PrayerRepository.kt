package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.RecentPrayer
import kotlinx.coroutines.flow.Flow

interface PrayerRepository {
    suspend fun categories(): List<ContentCategory>

    suspend fun byCategory(categoryId: String): List<Prayer>

    suspend fun search(foldedQuery: String): List<Prayer>

    suspend fun get(id: String): Prayer?

    fun observeFavorites(): Flow<List<Prayer>>

    fun observeRecent(limit: Int): Flow<List<RecentPrayer>>
}
