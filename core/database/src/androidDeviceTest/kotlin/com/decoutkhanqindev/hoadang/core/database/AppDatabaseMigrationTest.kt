package com.decoutkhanqindev.hoadang.core.database

import androidx.room3.Room
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity
import androidx.sqlite.execSQL
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Before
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

    @Before
    fun deleteDatabase() {
        targetContext.deleteDatabase(TEST_DB)
    }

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

    @Test
    fun `migration from 1 to 2 keeps marked offerings and adds custom offerings`() = runTest {
        helper.createDatabase(1).apply {
            execSQL(
                "INSERT INTO offering_check (occasion_id, instance_date, item_index, checked_at) " +
                    "VALUES ('tet_ong_tao', '2027-01-30', 2, 1)",
            )
            close()
        }
        helper.runMigrationsAndValidate(2).close()

        val db = Room.databaseBuilder<AppDatabase>(
            context = targetContext,
            name = targetContext.getDatabasePath(TEST_DB).absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .addMigrations(*AppDatabase.MIGRATIONS)
            .build()
        assertEquals(listOf(2), db.offeringCheckDao().observeCheckedIndices("tet_ong_tao", "2027-01-30").first())
        db.customOfferingDao().insert(CustomOfferingEntity(id = 0, occasionKey = "tet_ong_tao", text = "Bánh chưng", createdAtMillis = 1))
        assertEquals(listOf("Bánh chưng"), db.customOfferingDao().getAll().map { it.text })
        db.close()
    }
}
