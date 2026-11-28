package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.repository.SutraRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeSutraRepository(private val sutras: List<Sutra> = emptyList()) : SutraRepository {
    override suspend fun categories(): List<ContentCategory> =
        sutras.groupBy { it.categoryId }.map { (id, items) -> ContentCategory(id, id, items.size, id) }

    override suspend fun byCategory(categoryId: String): List<Sutra> = sutras.filter { it.categoryId == categoryId }

    override suspend fun search(foldedQuery: String): List<Sutra> =
        sutras.filter { foldedQuery in it.title.foldVietnamese() }

    override suspend fun get(id: String): Sutra? = sutras.find { it.id == id }

    override fun observeFavorites(): Flow<List<Sutra>> = flowOf(emptyList())
}
