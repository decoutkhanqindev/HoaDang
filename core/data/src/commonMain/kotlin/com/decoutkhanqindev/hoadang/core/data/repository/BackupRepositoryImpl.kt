package com.decoutkhanqindev.hoadang.core.data.repository

import androidx.room3.withReadTransaction
import androidx.room3.withWriteTransaction
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.data.backup.BackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.PrefsBackupDto
import com.decoutkhanqindev.hoadang.core.data.backup.StoredZip
import com.decoutkhanqindev.hoadang.core.data.mapper.toBackupDto
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.AppDatabase
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import com.decoutkhanqindev.hoadang.core.domain.repository.BackupRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.joinAll
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okio.FileSystem
import okio.Path
import kotlin.time.Clock

internal class BackupRepositoryImpl(
    private val database: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val fileSystem: FileSystem,
    private val filesDir: Path,
    private val clock: Clock = Clock.System,
) : BackupRepository, Tag {
    private sealed interface OpenedBackup {
        class Valid(val backup: BackupDto, val entries: Map<String, ByteArray>) : OpenedBackup
        class NewerThanApp(val schemaVersion: Int) : OpenedBackup
        data object NotBackup : OpenedBackup
    }

    override suspend fun export(includePhotos: Boolean): Result<BackupFile> = withContextCatching(
        context = Dispatchers.IO,
        block = {
            val today = clock.todayIn(TimeZone.currentSystemDefault())
            val tables = database.withReadTransaction {
                BackupDto(
                    schemaVersion = SCHEMA_VERSION,
                    exportedAt = today,
                    deceased = database.deceasedDao().getAll().map { it.toBackupDto() },
                    personalEvents = database.personalEventDao().getAll().map { it.toBackupDto() },
                    offeringChecks = database.offeringCheckDao().getAll().map { it.toBackupDto() },
                    readingStates = database.readingStateDao().getAll().map { it.toBackupDto() },
                    practiceSessions = database.practiceSessionDao().getAll().map { it.toBackupDto() },
                    customOfferings = database.customOfferingDao().getAll().map { it.toBackupDto() },
                )
            }
            val photos = if (includePhotos) {
                tables.deceased.mapNotNull { deceased ->
                    deceased.photoPath?.let(::readFile)?.let { portraitPath(deceased.id) to it }
                }.toMap()
            } else {
                emptyMap()
            }
            val prefs = currentPrefs()
            val backup = tables.copy(
                appVersion = prefs.appShell.lastOpenedVersion,
                deceased = tables.deceased.map { it.copy(photoPath = portraitPath(it.id).takeIf(photos::containsKey)) },
                prefs = prefs.copy(appShell = prefs.appShell.copy(isOnboardingDone = AppShellPrefs.DEFAULT.isOnboardingDone)),
            )
            val json = backupJson.encodeToString(BackupDto.serializer(), backup).encodeToByteArray()
            Result.success(
                BackupFile(
                    fileName = "$FILE_PREFIX${LocalDate.Formats.ISO_BASIC.format(today)}$FILE_EXTENSION",
                    bytes = StoredZip.write(mapOf(BACKUP_FILE to json) + photos, today),
                )
            )
        },
        catch = { throwable ->
            log(tag).e(throwable) { "Backup export failed" }
            Result.failure(throwable)
        },
    )

    override suspend fun readSummary(bytes: ByteArray): BackupReadResult = withContextCatching(
        context = Dispatchers.Default,
        block = {
            when (val opened = open(bytes)) {
                is OpenedBackup.Valid -> BackupReadResult.Valid(opened.backup.toSummary())
                is OpenedBackup.NewerThanApp -> BackupReadResult.NewerThanApp(opened.schemaVersion)
                OpenedBackup.NotBackup -> BackupReadResult.NotBackup
            }
        },
        catch = { throwable ->
            log(tag).e(throwable) { "Backup summary failed" }
            BackupReadResult.NotBackup
        },
    )

    override suspend fun import(bytes: ByteArray): Result<BackupSummary> = withContextCatching(
        context = Dispatchers.IO,
        block = {
            when (val opened = open(bytes)) {
                is OpenedBackup.Valid -> {
                    restore(opened)
                    Result.success(opened.backup.toSummary())
                }
                is OpenedBackup.NewerThanApp -> Result.failure(
                    IllegalStateException("Backup schema ${opened.schemaVersion} is newer than $SCHEMA_VERSION")
                )
                OpenedBackup.NotBackup -> Result.failure(IllegalArgumentException("Not a Hoa Dang backup"))
            }
        },
        catch = { throwable ->
            log(tag).e(throwable) { "Backup import failed" }
            Result.failure(throwable)
        },
    )

    private fun open(bytes: ByteArray): OpenedBackup = try {
        val entries = StoredZip.read(bytes)
        val json = entries[BACKUP_FILE]?.decodeToString()
        val schemaVersion = json?.let {
            backupJson.parseToJsonElement(it).jsonObject[KEY_SCHEMA_VERSION]?.jsonPrimitive?.intOrNull
        }
        when {
            json == null || schemaVersion == null || schemaVersion < 1 -> OpenedBackup.NotBackup
            schemaVersion > SCHEMA_VERSION -> OpenedBackup.NewerThanApp(schemaVersion)
            else -> {
                val backup = backupJson.decodeFromString(BackupDto.serializer(), json)
                backup.offeringChecks.forEach { LocalDate.parse(it.instanceDate) }
                OpenedBackup.Valid(backup, entries)
            }
        }
    } catch (e: IllegalArgumentException) {
        log(tag).w(e) { "File is not a backup" }
        OpenedBackup.NotBackup
    }

    private suspend fun restore(opened: OpenedBackup.Valid) {
        val backup = opened.backup
        val photos = backup.deceased.mapNotNull { deceased ->
            deceased.photoPath?.let(opened.entries::get)?.let { deceased.id to it }
        }.toMap()
        database.withWriteTransaction {
            database.deceasedDao().deleteAll()
            database.personalEventDao().deleteAll()
            database.offeringCheckDao().deleteAll()
            database.readingStateDao().deleteAll()
            database.practiceSessionDao().deleteAll()
            database.customOfferingDao().deleteAll()
            database.deceasedDao().insertAll(
                backup.deceased.map { it.copy(photoPath = if (it.id in photos) portraitPath(it.id) else null).toEntity() }
            )
            database.personalEventDao().insertAll(backup.personalEvents.map { it.toEntity() })
            database.offeringCheckDao().insertAll(backup.offeringChecks.map { it.toEntity() })
            database.readingStateDao().insertAll(backup.readingStates.map { it.toEntity() })
            database.practiceSessionDao().insertAll(backup.practiceSessions.map { it.toEntity() })
            database.customOfferingDao().insertAll(backup.customOfferings.map { it.toEntity() })
        }
        withContextCatching(
            block = {
                restorePrefs(backup.prefs)
                replacePortraits(photos)
            },
            catch = { throwable -> log(tag).e(throwable) { "Backup rows restored, prefs or photos failed" } },
        )
    }

    private suspend fun currentPrefs(): PrefsBackupDto = PrefsBackupDto(
        appShell = dataStoreManager.currentAppShell(),
        display = dataStoreManager.currentDisplay(),
        notification = dataStoreManager.currentNotification(),
        devotee = dataStoreManager.currentDevotee(),
        practice = dataStoreManager.currentPractice(),
        meditation = dataStoreManager.currentMeditation(),
        widget = dataStoreManager.currentWidget(),
    )

    private suspend fun restorePrefs(prefs: PrefsBackupDto) {
        listOf(
            dataStoreManager.updateAppShell { prefs.appShell.copy(isOnboardingDone = it.isOnboardingDone) },
            dataStoreManager.updateDisplay { prefs.display },
            dataStoreManager.updateNotification { prefs.notification },
            dataStoreManager.updateDevotee { prefs.devotee },
            dataStoreManager.updatePractice { prefs.practice },
            dataStoreManager.updateMeditation { prefs.meditation },
            dataStoreManager.updateWidget { prefs.widget },
        ).joinAll()
    }

    private fun replacePortraits(photos: Map<Long, ByteArray>) {
        val dir = filesDir / PORTRAITS_DIR
        if (fileSystem.exists(dir)) {
            fileSystem.list(dir).filter { it.name.endsWith(PORTRAIT_EXTENSION) }.forEach(fileSystem::delete)
        }
        fileSystem.createDirectories(dir)
        photos.forEach { (id, bytes) -> fileSystem.write(filesDir / portraitPath(id)) { write(bytes) } }
    }

    private fun readFile(relativePath: String): ByteArray? {
        val file = filesDir / relativePath
        return if (fileSystem.exists(file)) fileSystem.read(file) { readByteArray() } else null
    }

    private fun portraitPath(id: Long): String = "$PORTRAITS_DIR/$id$PORTRAIT_EXTENSION"

    private fun BackupDto.toSummary(): BackupSummary = BackupSummary(
        exportedAt = exportedAt,
        deceasedCount = deceased.size,
        eventCount = personalEvents.size,
        schemaVersion = schemaVersion,
    )

    companion object {
        const val SCHEMA_VERSION = 1
        const val BACKUP_FILE = "backup.json"
        const val PORTRAITS_DIR = "portraits"
        private const val PORTRAIT_EXTENSION = ".jpg"
        private const val FILE_PREFIX = "hoadang-"
        private const val FILE_EXTENSION = ".zip"
        private const val KEY_SCHEMA_VERSION = "schemaVersion"

        private val backupJson = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            coerceInputValues = true
            encodeDefaults = true
        }
    }
}
