package com.decoutkhanqindev.hoadang.core.platform.transfer

interface FileTransferManager {
    suspend fun saveBackup(bytes: ByteArray, suggestedName: String): Boolean

    suspend fun pickBackup(): ByteArray?
}
