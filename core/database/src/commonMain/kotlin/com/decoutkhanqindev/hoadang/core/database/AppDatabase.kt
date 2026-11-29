package com.decoutkhanqindev.hoadang.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.Migration
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.decoutkhanqindev.hoadang.core.database.dao.ContentFtsDao
import com.decoutkhanqindev.hoadang.core.database.dao.DeceasedDao
import com.decoutkhanqindev.hoadang.core.database.dao.OfferingCheckDao
import com.decoutkhanqindev.hoadang.core.database.dao.PersonalEventDao
import com.decoutkhanqindev.hoadang.core.database.dao.PracticeSessionDao
import com.decoutkhanqindev.hoadang.core.database.dao.ReadingStateDao
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        DeceasedEntity::class,
        PersonalEventEntity::class,
        OfferingCheckEntity::class,
        ReadingStateEntity::class,
        PracticeSessionEntity::class,
        ContentFtsEntity::class,
    ],
    version = 1,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deceasedDao(): DeceasedDao
    abstract fun personalEventDao(): PersonalEventDao
    abstract fun offeringCheckDao(): OfferingCheckDao
    abstract fun readingStateDao(): ReadingStateDao
    abstract fun practiceSessionDao(): PracticeSessionDao
    abstract fun contentFtsDao(): ContentFtsDao

    companion object {
        const val FILE_NAME = "hoadang.db"
        val MIGRATIONS: Array<Migration> = emptyArray()
    }
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun createAppDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder.setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addMigrations(*AppDatabase.MIGRATIONS)
        .build()
