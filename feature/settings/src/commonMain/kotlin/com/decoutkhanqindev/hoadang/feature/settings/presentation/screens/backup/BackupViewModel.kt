package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.BackupReadResult
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ExportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ObserveBackupCountsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ReadBackupSummaryUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.RecordBackupExportUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileSaveResult
import com.decoutkhanqindev.hoadang.core.platform.transfer.FileTransferManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.backup.toUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.state.BackupState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_chua_khoi_phuc_duoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_chua_xuat_duoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_da_khoi_phuc
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_da_luu_file
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_file_tu_ban_moi_hon
import com.decoutkhanqindev.hoadang.feature.settings.resources.backup_khong_phai_ban_sao_luu
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class BackupViewModel(
    observeBackupCountsUseCase: ObserveBackupCountsUseCase,
    private val exportBackupUseCase: ExportBackupUseCase,
    private val readBackupSummaryUseCase: ReadBackupSummaryUseCase,
    private val importBackupUseCase: ImportBackupUseCase,
    private val recordBackupExportUseCase: RecordBackupExportUseCase,
    private val fileTransferManager: FileTransferManager,
    appInfoManager: AppInfoManager,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<BackupState, BackupIntent, BackupEffect>(BackupState(isIos = appInfoManager.isIos)) {

    private var pendingBytes: ByteArray? = null
    private var isPicking = false

    init {
        viewModelScope.launch {
            observeBackupCountsUseCase().collectCatching(
                block = { counts -> updateState { copy(deceasedCount = counts.deceasedCount, eventCount = counts.eventCount) } },
                catch = { e -> log(tag).w(e) { "Observe backup counts failed" } },
            )
        }
    }

    override fun onIntent(intent: BackupIntent) = when (intent) {
        is BackupIntent.ToggleIncludePhotos -> updateState { copy(isIncludePhotos = intent.isEnabled) }
        BackupIntent.ExportBackup -> exportBackup()
        BackupIntent.PickBackupFile -> pickBackupFile()
        BackupIntent.ConfirmRestore -> confirmRestore()
        BackupIntent.DismissRestore -> dismissRestore()
        BackupIntent.NavigateBack -> if (state.value.isBusy) Unit else sendEffect(BackupEffect.NavigateBack())
    }

    private fun exportBackup() {
        if (state.value.isBusy) return
        updateState { copy(isExporting = true) }
        viewModelScope.launch {
            val file = exportBackupUseCase(state.value.isIncludePhotos).getOrElse { e ->
                log(tag).e(e) { "Export backup failed" }
                trackResult(EVENT_BACKUP_EXPORT, RESULT_FAILED)
                updateState { copy(isExporting = false) }
                sendEffect(BackupEffect.ShowMessage(Res.string.backup_chua_xuat_duoc))
                return@launch
            }
            when (fileTransferManager.saveBackup(file.bytes, file.fileName)) {
                FileSaveResult.SAVED -> {
                    trackResult(EVENT_BACKUP_EXPORT, RESULT_SUCCESS)
                    recordBackupExportUseCase(clock.now().toLocalDateTime(timeZone()).date)
                        .onFailure { e -> log(tag).w(e) { "Record backup export failed" } }
                    sendEffect(BackupEffect.ShowMessage(Res.string.backup_da_luu_file))
                }
                FileSaveResult.FAILED -> {
                    trackResult(EVENT_BACKUP_EXPORT, RESULT_FAILED)
                    sendEffect(BackupEffect.ShowMessage(Res.string.backup_chua_xuat_duoc))
                }
                FileSaveResult.CANCELLED -> trackResult(EVENT_BACKUP_EXPORT, RESULT_CANCELLED)
            }
            updateState { copy(isExporting = false) }
        }
    }

    private fun pickBackupFile() {
        if (state.value.isBusy || isPicking) return
        isPicking = true
        viewModelScope.launch {
            try {
                val bytes = fileTransferManager.pickBackup() ?: return@launch
                readBackupSummaryUseCase(bytes)
                    .onSuccess { result ->
                        when (result) {
                            is BackupReadResult.Valid -> {
                                pendingBytes = bytes
                                updateState { copy(restoreSummary = result.summary.toUiModel()) }
                            }
                            is BackupReadResult.NewerThanApp -> {
                                trackResult(EVENT_BACKUP_IMPORT, RESULT_NEWER_VERSION)
                                sendEffect(BackupEffect.ShowMessage(Res.string.backup_file_tu_ban_moi_hon))
                            }
                            BackupReadResult.NotBackup -> {
                                trackResult(EVENT_BACKUP_IMPORT, RESULT_NOT_BACKUP)
                                sendEffect(BackupEffect.ShowMessage(Res.string.backup_khong_phai_ban_sao_luu))
                            }
                        }
                    }
                    .onFailure { e ->
                        log(tag).w(e) { "Read backup summary failed" }
                        trackResult(EVENT_BACKUP_IMPORT, RESULT_FAILED)
                        sendEffect(BackupEffect.ShowMessage(Res.string.backup_khong_phai_ban_sao_luu))
                    }
            } finally {
                isPicking = false
            }
        }
    }

    private fun confirmRestore() {
        val bytes = pendingBytes ?: return
        if (state.value.isBusy) return
        pendingBytes = null
        updateState { copy(restoreSummary = null, isRestoring = true) }
        viewModelScope.launch {
            importBackupUseCase(bytes)
                .onSuccess {
                    trackResult(EVENT_BACKUP_IMPORT, RESULT_SUCCESS)
                    updateState { copy(isRestoring = false) }
                    sendEffect(BackupEffect.NavigateBack(Res.string.backup_da_khoi_phuc))
                }
                .onFailure { e ->
                    log(tag).e(e) { "Import backup failed" }
                    trackResult(EVENT_BACKUP_IMPORT, RESULT_FAILED)
                    updateState { copy(isRestoring = false) }
                    sendEffect(BackupEffect.ShowMessage(Res.string.backup_chua_khoi_phuc_duoc))
                }
        }
    }

    private fun dismissRestore() {
        if (pendingBytes != null) trackResult(EVENT_BACKUP_IMPORT, RESULT_CANCELLED)
        pendingBytes = null
        updateState { copy(restoreSummary = null) }
    }

    private fun trackResult(event: String, result: String) {
        analytics.track(event, mapOf("result" to result))
    }

    companion object {
        const val EVENT_BACKUP_EXPORT = "backup_export"
        const val EVENT_BACKUP_IMPORT = "backup_import"
        const val RESULT_SUCCESS = "success"
        const val RESULT_FAILED = "failed"
        const val RESULT_CANCELLED = "cancelled"
        const val RESULT_NEWER_VERSION = "newer_version"
        const val RESULT_NOT_BACKUP = "not_backup"
    }
}
