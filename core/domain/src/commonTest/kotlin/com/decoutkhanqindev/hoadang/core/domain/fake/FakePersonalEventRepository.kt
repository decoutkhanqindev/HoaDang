package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakePersonalEventRepository : PersonalEventRepository {
    private val _events = MutableStateFlow<List<PersonalEvent>>(emptyList())
    val eventsFlow: Flow<List<PersonalEvent>> = _events.asStateFlow()
    
    var saveCount = 0
        private set

    override fun observeAll(): Flow<List<PersonalEvent>> = _events.asStateFlow()

    override suspend fun get(id: Long): PersonalEvent? = _events.value.find { it.id == id }

    override suspend fun save(event: PersonalEvent): Long {
        saveCount++
        val current = _events.value.toMutableList()
        val id = if (event.id == 0L) {
            val maxId = current.maxOfOrNull { it.id } ?: 0L
            maxId + 1
        } else {
            event.id
        }
        val saved = event.copy(id = id)
        val existingIndex = current.indexOfFirst { it.id == id }
        if (existingIndex >= 0) {
            current[existingIndex] = saved
        } else {
            current.add(saved)
        }
        _events.value = current
        return id
    }

    override suspend fun delete(id: Long) {
        _events.value = _events.value.filter { it.id != id }
    }

    override suspend fun restore(event: PersonalEvent) {
        val current = _events.value.toMutableList()
        current.add(event)
        _events.value = current
    }

    fun setEvents(list: List<PersonalEvent>) {
        _events.value = list
    }
}
