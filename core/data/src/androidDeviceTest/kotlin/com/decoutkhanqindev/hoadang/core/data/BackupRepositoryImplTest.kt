package com.decoutkhanqindev.hoadang.core.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.data.backup.StoredZip
import com.decoutkhanqindev.hoadang.core.data.repository.BackupRepositoryImpl
import com.decoutkhanqindev.hoadang.core.database.AppDatabase
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import okio.Path
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Clock

@RunWith(AndroidJUnit4::class)
class BackupRepositoryImplTest {
    private lateinit var env: DeviceTestEnvironment
    private val photo = ByteArray(4096) { (it * 7).toByte() }

    private class Device(val database: AppDatabase, val prefs: DataStoreManager, val filesDir: Path, val backup: BackupRepositoryImpl)

    @Before
    fun setup() {
        env = DeviceTestEnvironment()
    }

    @After
    fun teardown() {
        env.close()
    }

    private fun device(name: String): Device {
        val database = env.database()
        val prefs = env.dataStoreManager(name)
        val filesDir = env.root / name
        env.fileSystem.createDirectories(filesDir)
        return Device(database, prefs, filesDir, BackupRepositoryImpl(database, prefs, env.fileSystem, filesDir))
    }

    private fun deceased(id: Long, photoPath: String?, isLeap: Boolean) = DeceasedEntity(
        id = id,
        fullName = "Người mẫu $id",
        relation = "paternal_grandmother",
        customRelation = null,
        deathDay = 15,
        deathMonth = 4,
        deathYear = 2020,
        isDeathLeap = isLeap,
        photoPath = photoPath,
        note = "Ghi chú $id",
        remindDaysBefore = 7,
        remindMinuteOfDay = 540,
        isEveningBeforeEnabled = true,
        eveningMinuteOfDay = 1080,
        createdAtMillis = 1_000L * id,
        updatedAtMillis = 2_000L * id,
    )

    private suspend fun seed(device: Device) {
        env.fileSystem.createDirectories(device.filesDir / "portraits")
        env.fileSystem.write(device.filesDir / "portraits/abc.jpg") { write(photo) }
        device.database.deceasedDao().insertAll(listOf(deceased(1, "portraits/abc.jpg", false), deceased(2, null, true)))
        device.database.personalEventDao().insertAll(
            listOf(
                PersonalEventEntity(1, "Sinh nhật", "solar", 28, 2, 1970, false, true, 1, 540, 10),
                PersonalEventEntity(2, "Ngày cưới", "lunar", 10, 3, 2023, true, false, 2, 480, 20),
            )
        )
        device.database.offeringCheckDao().insertAll(
            listOf(OfferingCheckEntity("deceased:1", "2026-12-16", 0, 5), OfferingCheckEntity("tet", "2027-02-06", 2, 6))
        )
        device.database.readingStateDao().insertAll(
            listOf(ReadingStateEntity("sutra", "chu_dai_bi", 4, 120, true, 99), ReadingStateEntity("prayer", "p1", 0, 0, true, null))
        )
        device.database.practiceSessionDao().insertAll(
            listOf(PracticeSessionEntity(1, "mo", 100, 60, 54), PracticeSessionEntity(2, "mala", 200, 840, 258))
        )
        device.database.customOfferingDao().insertAll(
            listOf(
                com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity(1, "tet", "Hoa mai", 1000),
                com.decoutkhanqindev.hoadang.core.database.entity.CustomOfferingEntity(2, "deceased:1", "Nhang trầm", 2000),
            )
        )
        device.prefs.updateAppShell { it.copy(isOnboardingDone = true, lastOpenedVersion = "1.2.0") }.join()
        device.prefs.updateDevotee { it.copy(fullName = "Tín chủ mẫu", address = "Địa chỉ mẫu") }.join()
        device.prefs.updatePractice { it.copy(goal = 216) }.join()
        device.prefs.practice.first { it?.goal == 216 }
        device.prefs.devotee.first { it?.fullName == "Tín chủ mẫu" }
        device.prefs.appShell.first { it?.lastOpenedVersion == "1.2.0" }
    }

    @Test
    fun `export then import with photos restores every table prefs and photos`() = runTest {
        val source = device("source")
        val target = device("target")
        seed(source)

        val file = source.backup.export(includePhotos = true).getOrThrow()
        val summary = target.backup.import(file.bytes).getOrThrow()

        assertEquals("hoadang-${LocalDate.Formats.ISO_BASIC.format(Clock.System.todayIn(TimeZone.currentSystemDefault()))}.zip", file.fileName)
        assertEquals(2, summary.deceasedCount)
        assertEquals(2, summary.eventCount)
        assertEquals(BackupRepositoryImpl.SCHEMA_VERSION, summary.schemaVersion)
        assertEquals(
            source.database.deceasedDao().getAll().map { it.copy(photoPath = if (it.id == 1L) "portraits/1.jpg" else null) },
            target.database.deceasedDao().getAll(),
        )
        assertEquals(source.database.personalEventDao().getAll(), target.database.personalEventDao().getAll())
        assertEquals(source.database.offeringCheckDao().getAll().toSet(), target.database.offeringCheckDao().getAll().toSet())
        assertEquals(source.database.readingStateDao().getAll().toSet(), target.database.readingStateDao().getAll().toSet())
        assertEquals(source.database.practiceSessionDao().getAll(), target.database.practiceSessionDao().getAll())
        assertContentEquals(photo, env.fileSystem.read(target.filesDir / "portraits/1.jpg") { readByteArray() })
        assertEquals(216, target.prefs.practice.first { it?.goal == 216 }?.goal)
        assertEquals("Địa chỉ mẫu", target.prefs.devotee.first { it?.fullName == "Tín chủ mẫu" }?.address)
        val appShell = target.prefs.appShell.first { it?.lastOpenedVersion == "1.2.0" }
        assertFalse(appShell!!.isOnboardingDone)
    }

    @Test
    fun `export without photos leaves the photo paths empty`() = runTest {
        val source = device("source")
        val target = device("target")
        seed(source)

        val file = source.backup.export(includePhotos = false).getOrThrow()
        target.backup.import(file.bytes).getOrThrow()

        assertEquals(listOf("backup.json"), StoredZip.read(file.bytes).keys.toList())
        assertTrue(target.database.deceasedDao().getAll().all { it.photoPath == null })
        assertFalse(env.fileSystem.exists(target.filesDir / "portraits/1.jpg"))
    }

    @Test
    fun `import replaces the data and photos already on the device`() = runTest {
        val source = device("source")
        val target = device("target")
        seed(source)
        target.database.deceasedDao().insertAll(listOf(deceased(5, "portraits/5.jpg", false)))
        target.database.practiceSessionDao().insertAll(listOf(PracticeSessionEntity(9, "bell", 1, 1, 1)))
        env.fileSystem.createDirectories(target.filesDir / "portraits/tmp")
        env.fileSystem.write(target.filesDir / "portraits/5.jpg") { write(photo) }
        env.fileSystem.write(target.filesDir / "portraits/tmp/8.jpg") { write(photo) }

        target.backup.import(source.backup.export(includePhotos = true).getOrThrow().bytes).getOrThrow()

        assertEquals(listOf(1L, 2L), target.database.deceasedDao().getAll().map { it.id })
        assertEquals(listOf(1L, 2L), target.database.practiceSessionDao().getAll().map { it.id })
        assertFalse(env.fileSystem.exists(target.filesDir / "portraits/5.jpg"))
        assertTrue(env.fileSystem.exists(target.filesDir / "portraits/tmp/8.jpg"))
    }

    @Test
    fun `a backup from a newer app is reported and changes nothing`() = runTest {
        val target = device("target")
        seed(target)
        val newer = StoredZip.write(
            mapOf("backup.json" to """{"schemaVersion":2,"exportedAt":"2026-12-01"}""".encodeToByteArray()),
            LocalDate(2026, 12, 1),
        )

        val read = target.backup.readSummary(newer)
        val imported = target.backup.import(newer)

        assertEquals(BackupReadResult.NewerThanApp(2), read)
        assertTrue(imported.isFailure)
        assertEquals(2, target.database.deceasedDao().getAll().size)
        assertTrue(env.fileSystem.exists(target.filesDir / "portraits/abc.jpg"))
    }

    @Test
    fun `a file that is not a backup is reported and changes nothing`() = runTest {
        val target = device("target")
        seed(target)
        val files = listOf(
            "not a zip".encodeToByteArray(),
            StoredZip.write(mapOf("notes.txt" to "x".encodeToByteArray()), LocalDate(2026, 12, 1)),
            StoredZip.write(mapOf("backup.json" to "[1, 2]".encodeToByteArray()), LocalDate(2026, 12, 1)),
            StoredZip.write(mapOf("backup.json" to """{"schemaVersion":1}""".encodeToByteArray()), LocalDate(2026, 12, 1)),
            StoredZip.write(
                mapOf(
                    "backup.json" to """{"schemaVersion":1,"exportedAt":"2026-12-01","offeringChecks":[
                        {"occasionId":"tet","instanceDate":"16/12/2026","itemIndex":0,"checkedAtMillis":1}]}""".encodeToByteArray()
                ),
                LocalDate(2026, 12, 1),
            ),
        )

        files.forEach { bytes ->
            assertIs<BackupReadResult.NotBackup>(target.backup.readSummary(bytes))
            assertTrue(target.backup.import(bytes).isFailure)
        }
        assertEquals(2, target.database.deceasedDao().getAll().size)
        assertEquals(2, target.database.practiceSessionDao().getAll().size)
    }

    @Test
    fun `summary reads the counts without writing`() = runTest {
        val source = device("source")
        val target = device("target")
        seed(source)

        val read = target.backup.readSummary(source.backup.export(includePhotos = true).getOrThrow().bytes)

        val valid = assertIs<BackupReadResult.Valid>(read)
        assertEquals(2, valid.summary.deceasedCount)
        assertEquals(2, valid.summary.eventCount)
        assertTrue(target.database.deceasedDao().getAll().isEmpty())
    }

    @Test
    fun `export then import restores custom offerings with ids preserved`() = runTest {
        val source = device("source")
        val target = device("target")
        seed(source)

        val file = source.backup.export(includePhotos = false).getOrThrow()
        target.backup.import(file.bytes).getOrThrow()

        val sourceCustomOfferings = source.database.customOfferingDao().getAll()
        val targetCustomOfferings = target.database.customOfferingDao().getAll()

        assertEquals(sourceCustomOfferings.size, targetCustomOfferings.size)
        assertEquals(sourceCustomOfferings.map { it.id }, targetCustomOfferings.map { it.id })
        assertEquals(sourceCustomOfferings.map { it.text }, targetCustomOfferings.map { it.text })
        assertEquals(sourceCustomOfferings.map { it.occasionKey }, targetCustomOfferings.map { it.occasionKey })
    }

    @Test
    fun `import from old backup without custom offerings succeeds`() = runTest {
        val target = device("target")
        seed(target)

        val oldBackupJson = """
            {
                "schemaVersion": 1,
                "exportedAt": "2026-12-01",
                "deceased": [],
                "personalEvents": [],
                "offeringChecks": [],
                "readingStates": [],
                "practiceSessions": []
            }
        """.trimIndent()
        val oldBackup = StoredZip.write(
            mapOf("backup.json" to oldBackupJson.encodeToByteArray()),
            LocalDate(2026, 12, 1),
        )

        val result = target.backup.import(oldBackup)

        assertTrue(result.isSuccess)
        assertTrue(target.database.customOfferingDao().getAll().isEmpty())
    }
}
