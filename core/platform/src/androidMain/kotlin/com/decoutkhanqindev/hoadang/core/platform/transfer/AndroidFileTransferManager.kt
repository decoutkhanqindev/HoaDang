package com.decoutkhanqindev.hoadang.core.platform.transfer

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.copyAtMost
import kotlinx.coroutines.Dispatchers
import java.io.ByteArrayOutputStream

class AndroidFileTransferManager(
    private val context: Context,
    private val bridge: AndroidActivityBridge,
    private val maxBackupBytes: Int = MAX_BACKUP_BYTES,
) : FileTransferManager, Tag {
    override suspend fun saveBackup(bytes: ByteArray, suggestedName: String): FileSaveResult {
        val uri = chooseFile { it.create(suggestedName) } ?: return FileSaveResult.CANCELLED
        return withContextCatching(
            Dispatchers.IO,
            block = {
                val stream = context.contentResolver.openOutputStream(uri, "wt") ?: return@withContextCatching FileSaveResult.FAILED
                stream.use { it.write(bytes) }
                FileSaveResult.SAVED
            },
            catch = { throwable ->
                log(tag).w(throwable) { "Write backup $suggestedName failed" }
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) }
                FileSaveResult.FAILED
            },
        )
    }

    override suspend fun pickBackup(): ByteArray? {
        val uri = chooseFile { it.open() } ?: return null
        return withContextCatching(
            Dispatchers.IO,
            block = {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    if (input.copyAtMost(output, maxBackupBytes.toLong())) {
                        output.toByteArray()
                    } else {
                        log(tag).w { "Backup larger than $maxBackupBytes bytes, not read" }
                        null
                    }
                }
            },
            catch = { throwable ->
                log(tag).w(throwable) { "Read backup failed" }
                null
            },
        )
    }

    private suspend fun chooseFile(choose: suspend (BackupFileRequester) -> Uri?): Uri? {
        val requester = bridge.backupFiles ?: run {
            log(tag).w { "No activity attached, backup file picker not shown" }
            return null
        }
        return withContextCatching(
            Dispatchers.Main.immediate,
            block = { choose(requester) },
            catch = { throwable ->
                log(tag).w(throwable) { "Backup file picker failed" }
                null
            },
        )
    }

    companion object {
        private const val MAX_BACKUP_BYTES = 64 * 1024 * 1024
    }
}
