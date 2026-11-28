package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeDeceasedRepository : DeceasedRepository {
    private val _deceased = MutableStateFlow<List<Deceased>>(emptyList())
    val deceasedFlow: Flow<List<Deceased>> = _deceased.asStateFlow()
    
    var saveCount = 0
        private set

    override fun observeAll(): Flow<List<Deceased>> = _deceased.asStateFlow()

    override suspend fun get(id: Long): Deceased? = _deceased.value.find { it.id == id }

    override suspend fun save(deceased: Deceased): Long {
        saveCount++
        val current = _deceased.value.toMutableList()
        val id = if (deceased.id == 0L) {
            val maxId = current.maxOfOrNull { it.id } ?: 0L
            maxId + 1
        } else {
            deceased.id
        }
        val saved = deceased.copy(id = id)
        val existingIndex = current.indexOfFirst { it.id == id }
        if (existingIndex >= 0) {
            current[existingIndex] = saved
        } else {
            current.add(saved)
        }
        _deceased.value = current
        return id
    }

    override suspend fun delete(id: Long) {
        _deceased.value = _deceased.value.filter { it.id != id }
    }

    override suspend fun restore(deceased: Deceased) {
        val current = _deceased.value.toMutableList()
        current.add(deceased)
        _deceased.value = current
    }

    fun setDeceased(list: List<Deceased>) {
        _deceased.value = list
    }
}
