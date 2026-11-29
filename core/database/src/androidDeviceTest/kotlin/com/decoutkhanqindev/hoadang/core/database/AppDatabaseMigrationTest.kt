package com.decoutkhanqindev.hoadang.core.database

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {
    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext

    companion object {
        private const val TEST_DB = "migration_test.db"
    }

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = InstrumentationRegistry.getInstrumentation(),
        databaseClass = AppDatabase::class,
        driver = BundledSQLiteDriver(),
        file = targetContext.getDatabasePath(TEST_DB),
    )

    @Test
    fun `every migration opens on the latest schema`() = runTest {
        helper.createDatabase(1).close()
        val db = Room.databaseBuilder<AppDatabase>(
            context = targetContext,
            name = targetContext.getDatabasePath(TEST_DB).absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .addMigrations(*AppDatabase.MIGRATIONS)
            .build()
        db.deceasedDao().getAll()
        db.close()
    }
}
