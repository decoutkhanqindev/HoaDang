package com.decoutkhanqindev.hoadang.core.domain.scheduler

interface PortraitStorage {
    suspend fun moveToTrash(path: String): String?

    suspend fun restoreFromTrash(trashPath: String): String?
}
