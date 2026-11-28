package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import kotlinx.coroutines.flow.Flow

interface DeceasedRepository {
    fun observeAll(): Flow<List<Deceased>>

    suspend fun get(id: Long): Deceased?

    suspend fun save(deceased: Deceased): Long

    suspend fun delete(id: Long)

    suspend fun restore(deceased: Deceased)
}
