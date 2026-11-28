package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import kotlinx.coroutines.flow.Flow

interface SutraRepository {
    suspend fun categories(): List<ContentCategory>

    suspend fun byCategory(categoryId: String): List<Sutra>

    suspend fun search(foldedQuery: String): List<Sutra>

    suspend fun get(id: String): Sutra?

    fun observeFavorites(): Flow<List<Sutra>>
}
