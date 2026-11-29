package com.decoutkhanqindev.hoadang.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakePreferencesDataStore(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {
    private val mutex = Mutex()
    private val _data = MutableStateFlow(initial)

    override val data: Flow<Preferences> = _data

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        mutex.withLock {
            val newValue = transform(_data.value)
            _data.value = newValue
            return newValue
        }
    }

    fun raw(key: String): String? {
        val prefs = _data.value
        return prefs[stringPreferencesKey(key)]
    }
}
