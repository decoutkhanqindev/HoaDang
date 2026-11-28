package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.coroutines.flow.Flow

interface PersonalEventRepository {
    fun observeAll(): Flow<List<PersonalEvent>>

    suspend fun get(id: Long): PersonalEvent?

    suspend fun save(event: PersonalEvent): Long

    suspend fun delete(id: Long)

    suspend fun restore(event: PersonalEvent)
}
