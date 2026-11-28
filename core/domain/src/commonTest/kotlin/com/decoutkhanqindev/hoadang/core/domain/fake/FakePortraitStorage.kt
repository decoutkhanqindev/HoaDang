package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage

class FakePortraitStorage : PortraitStorage {
    var moveToTrashCount = 0
        private set
    var restoreCount = 0
        private set

    override suspend fun moveToTrash(path: String): String? {
        moveToTrashCount++
        val fileName = path.substringAfterLast("/")
        return "trash/$fileName"
    }

    override suspend fun restoreFromTrash(trashPath: String): String? {
        restoreCount++
        val fileName = trashPath.substringAfterLast("/")
        return "portraits/$fileName"
    }

    fun reset() {
        moveToTrashCount = 0
        restoreCount = 0
    }
}
