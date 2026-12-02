package com.decoutkhanqindev.hoadang.core.platform

import android.net.Uri

interface BackupFileRequester {
    suspend fun create(suggestedName: String): Uri?

    suspend fun open(): Uri?

    companion object {
        const val MIME_TYPE = "application/zip"

        fun openMimeTypes(): Array<String> = arrayOf(MIME_TYPE, "application/x-zip-compressed", "application/octet-stream")
    }
}
