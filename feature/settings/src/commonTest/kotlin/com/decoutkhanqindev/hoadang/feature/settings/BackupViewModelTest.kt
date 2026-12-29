package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.BackupFile
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ExportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ObserveBackupCountsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ReadBackupSummaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.RecordBackupExportUseCase
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileSaveResult
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.BackupViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock

class BackupViewModelTest {
    private class Subject(
        val viewModel: BackupViewModel,
        val deceased: FakeDeceasedRepository,
        val events: FakePersonalEventRepository,
        val backup: FakeBackupRepository,
        val fileTransfer: FakeFileTransferManager,
        val appShell: FakeAppShellSettingsRepository,
        val analytics: FakeAnalytics,
        val effects: List<BackupEffect>,
    )

    private fun backupTest(
        deceasedCount: Int = 0,
        eventCount: Int = 0,
        exportResult: Result<BackupFile> = Result.success(BackupFile("backup.json", byteArrayOf())),
        readResult: BackupReadResult = BackupReadResult.NotBackup,
        importResult: Result<BackupSummary> = Result.success(BackupSummary(LocalDate(2026, 1, 1), 0, 0, 1)),
        saveResult: FileSaveResult = FileSaveResult.SAVED,
        pickedBytes: ByteArray? = null,
        isIos: Boolean = false,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val deceasedRepo = FakeDeceasedRepository(List(deceasedCount) { deceased(it.toLong()) })
        val eventRepo = FakePersonalEventRepository(List(eventCount) { event(it.toLong()) })
        val backupRepo = FakeBackupRepository(exportResult, readResult, importResult)
        val fileTransfer = FakeFileTransferManager(saveResult, pickedBytes)
        val appShell = FakeAppShellSettingsRepository()
        val reminderScheduler = FakeReminderScheduler()
        val bellScheduler = FakeBellScheduler()
        val widgetUpdater = FakeWidgetUpdater()
        val appInfoManager = FakeAppInfoManager(isIos = isIos)
        val analytics = FakeAnalytics()
        viewModelTest(
            create = {
                BackupViewModel(
                    observeBackupCountsUseCase = ObserveBackupCountsUseCase(deceasedRepo, eventRepo),
                    exportBackupUseCase = ExportBackupUseCase(backupRepo),
                    readBackupSummaryUseCase = ReadBackupSummaryUseCase(backupRepo),
                    importBackupUseCase = ImportBackupUseCase(backupRepo, reminderScheduler, bellScheduler, widgetUpdater),
                    recordBackupExportUseCase = RecordBackupExportUseCase(appShell),
                    fileTransferManager = fileTransfer,
                    appInfoManager = appInfoManager,
                    analytics = analytics,
                    clock = Clock.System,
                    timeZone = { TimeZone.UTC },
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, deceasedRepo, eventRepo, backupRepo, fileTransfer, appShell, analytics, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `deceased and event counts come from two repositories`() = backupTest(
        deceasedCount = 5,
        eventCount = 3,
    ) { subject ->
        assertEquals(5, subject.state.deceasedCount)
        assertEquals(3, subject.state.eventCount)
    }

    @Test
    fun `ExportBackup saves with correct file name and records export date`() = backupTest(
        exportResult = Result.success(BackupFile("hoadang_backup_2026-01-15.json", byteArrayOf(1, 2, 3))),
        saveResult = FileSaveResult.SAVED,
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.ExportBackup)
        runCurrent()

        assertEquals("hoadang_backup_2026-01-15.json", subject.fileTransfer.lastSavedFileName)
        assertNotNull(subject.appShell.state.value.lastExportedAt)
        assertIs<BackupEffect.ShowMessage>(subject.effects.single())
    }

    @Test
    fun `ExportBackup cancelled does not record date and does not emit effect`() = backupTest(
        exportResult = Result.success(BackupFile("backup.json", byteArrayOf())),
        saveResult = FileSaveResult.CANCELLED,
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.ExportBackup)
        runCurrent()

        assertNull(subject.appShell.state.value.lastExportedAt)
        assertTrue(subject.effects.isEmpty())
        assertFalse(subject.state.isExporting)
    }

    @Test
    fun `ExportBackup failed shows error message`() = backupTest(
        exportResult = Result.success(BackupFile("backup.json", byteArrayOf())),
        saveResult = FileSaveResult.FAILED,
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.ExportBackup)
        runCurrent()

        assertNull(subject.appShell.state.value.lastExportedAt)
        assertIs<BackupEffect.ShowMessage>(subject.effects.single())
        assertFalse(subject.state.isExporting)
    }

    @Test
    fun `ExportBackup failure emits ShowMessage`() = backupTest(
        exportResult = Result.failure(Exception("export error")),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.ExportBackup)
        runCurrent()

        assertIs<BackupEffect.ShowMessage>(subject.effects.single())
        assertFalse(subject.state.isExporting)
    }

    @Test
    fun `PickBackupFile with valid file shows summary`() = backupTest(
        readResult = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()

        assertNotNull(subject.state.restoreSummary)
        assertEquals(2, subject.state.restoreSummary?.deceasedCount)
        assertEquals(3, subject.state.restoreSummary?.eventCount)
    }

    @Test
    fun `ConfirmRestore calls import clears summary and navigates back with message`() = backupTest(
        readResult = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
        importResult = Result.success(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()
        subject.viewModel.onIntent(BackupIntent.ConfirmRestore)
        runCurrent()

        assertNull(subject.state.restoreSummary)
        val effect = subject.effects.last()
        assertIs<BackupEffect.NavigateBack>(effect)
        assertNotNull(effect.message)
    }

    @Test
    fun `PickBackupFile with NotBackup emits ShowMessage`() = backupTest(
        readResult = BackupReadResult.NotBackup,
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()

        assertIs<BackupEffect.ShowMessage>(subject.effects.single())
        assertNull(subject.state.restoreSummary)
    }

    @Test
    fun `PickBackupFile with NewerThanApp emits ShowMessage`() = backupTest(
        readResult = BackupReadResult.NewerThanApp(schemaVersion = 5),
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()

        assertIs<BackupEffect.ShowMessage>(subject.effects.single())
        assertNull(subject.state.restoreSummary)
    }

    @Test
    fun `PickBackupFile cancelled does nothing`() = backupTest(
        pickedBytes = null,
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()

        assertTrue(subject.effects.isEmpty())
        assertNull(subject.state.restoreSummary)
    }

    @Test
    fun `DismissRestore clears summary and ConfirmRestore after does not call import`() = backupTest(
        readResult = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()
        subject.viewModel.onIntent(BackupIntent.DismissRestore)
        subject.viewModel.onIntent(BackupIntent.ConfirmRestore)
        runCurrent()

        assertNull(subject.state.restoreSummary)
        assertEquals(0, subject.effects.size)
    }

    @Test
    fun `PickBackupFile twice while first is pending only calls once`() = backupTest(
        readResult = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
        pickedBytes = byteArrayOf(1),
    ) { subject ->
        subject.fileTransfer.pickBackupDelay = 1000
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()
        assertEquals(1, subject.fileTransfer.pickBackupCalls)

        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()
        assertEquals(1, subject.fileTransfer.pickBackupCalls)

        advanceTimeBy(1500)
        runCurrent()
        subject.viewModel.onIntent(BackupIntent.DismissRestore)
        subject.viewModel.onIntent(BackupIntent.PickBackupFile)
        runCurrent()
        assertEquals(2, subject.fileTransfer.pickBackupCalls)
    }

    private fun deceased(id: Long) = Deceased(
        id = id,
        fullName = "Name $id",
        relation = Relation.OTHER,
        customRelation = null,
        deathDate = com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate(1, 1, 2026, false),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder(),
    )

    private fun event(id: Long) = PersonalEvent(
        id = id,
        title = "Event $id",
        date = EventDate.Solar(LocalDate(2026, 1, 1)),
        isYearly = false,
        reminder = EventReminder(),
    )

    private fun exported(result: String) = listOf(BackupViewModel.EVENT_BACKUP_EXPORT to mapOf<String, Any?>("result" to result))

    private fun imported(result: String) = listOf(BackupViewModel.EVENT_BACKUP_IMPORT to mapOf<String, Any?>("result" to result))

    @Test
    fun `each export outcome is sent with its result`() {
        val outcomes = mapOf(FileSaveResult.SAVED to "success", FileSaveResult.FAILED to "failed", FileSaveResult.CANCELLED to "cancelled")
        outcomes.forEach { (saveResult, result) ->
            backupTest(saveResult = saveResult) { subject ->
                subject.viewModel.onIntent(BackupIntent.ExportBackup)
                runCurrent()
                assertEquals(exported(result), subject.analytics.events)
            }
        }
        backupTest(exportResult = Result.failure(Exception("export error"))) { subject ->
            subject.viewModel.onIntent(BackupIntent.ExportBackup)
            runCurrent()
            assertEquals(exported("failed"), subject.analytics.events)
        }
    }

    @Test
    fun `a restore is sent once as success or failed`() {
        val valid = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1))
        val outcomes = mapOf(
            Result.success(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)) to "success",
            Result.failure<BackupSummary>(Exception("import error")) to "failed",
        )
        outcomes.forEach { (importResult, result) ->
            backupTest(readResult = valid, importResult = importResult, pickedBytes = byteArrayOf(1)) { subject ->
                subject.viewModel.onIntent(BackupIntent.PickBackupFile)
                runCurrent()
                assertTrue(subject.analytics.events.isEmpty())
                subject.viewModel.onIntent(BackupIntent.ConfirmRestore)
                subject.viewModel.onIntent(BackupIntent.DismissRestore)
                runCurrent()
                assertEquals(imported(result), subject.analytics.events)
            }
        }
    }

    @Test
    fun `a file that cannot be restored says why`() {
        val outcomes = mapOf(BackupReadResult.NotBackup to "not_backup", BackupReadResult.NewerThanApp(schemaVersion = 5) to "newer_version")
        outcomes.forEach { (readResult, result) ->
            backupTest(readResult = readResult, pickedBytes = byteArrayOf(1)) { subject ->
                subject.viewModel.onIntent(BackupIntent.PickBackupFile)
                runCurrent()
                assertEquals(imported(result), subject.analytics.events)
            }
        }
    }

    @Test
    fun `closing the restore question is cancelled once and closing the picker sends nothing`() {
        backupTest(
            readResult = BackupReadResult.Valid(BackupSummary(LocalDate(2026, 1, 10), 2, 3, 1)),
            pickedBytes = byteArrayOf(1),
        ) { subject ->
            subject.viewModel.onIntent(BackupIntent.PickBackupFile)
            runCurrent()
            subject.viewModel.onIntent(BackupIntent.DismissRestore)
            subject.viewModel.onIntent(BackupIntent.DismissRestore)
            assertEquals(imported("cancelled"), subject.analytics.events)
        }
        backupTest(pickedBytes = null) { subject ->
            subject.viewModel.onIntent(BackupIntent.PickBackupFile)
            runCurrent()
            assertTrue(subject.analytics.events.isEmpty())
        }
    }
}
