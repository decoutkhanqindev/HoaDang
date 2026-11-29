package com.decoutkhanqindev.hoadang.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import java.io.File

fun createPreferencesDataStore(context: Context): DataStore<Preferences> =
    DataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        storage = FileStorage(
            serializer = PreferencesFileSerializer,
            produceFile = { File(context.filesDir, DataStoreManager.FILE_NAME) }
        )
    )
