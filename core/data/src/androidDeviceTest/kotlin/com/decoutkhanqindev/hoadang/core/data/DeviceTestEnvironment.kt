package com.decoutkhanqindev.hoadang.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.database.AppDatabase
import com.decoutkhanqindev.hoadang.core.database.createAppDatabase
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

class DeviceTestEnvironment {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val databases = mutableListOf<AppDatabase>()

    val fileSystem: FileSystem = FileSystem.SYSTEM
    val root: Path = context.cacheDir.absolutePath.toPath() / "data-test-${System.nanoTime()}"

    init {
        fileSystem.createDirectories(root)
    }

    fun database(): AppDatabase =
        createAppDatabase(Room.inMemoryDatabaseBuilder<AppDatabase>(context)).also(databases::add)

    fun dataStoreManager(name: String): DataStoreManager = DataStoreManager(
        dataStore = PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { root / "$name.preferences_pb" }),
        scope = scope,
    )

    fun close() {
        databases.forEach(AppDatabase::close)
        scope.cancel()
        fileSystem.deleteRecursively(root)
    }
}
