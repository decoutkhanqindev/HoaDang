package com.decoutkhanqindev.hoadang.core.platform.portrait

import androidx.compose.ui.graphics.ImageBitmap
import com.decoutkhanqindev.hoadang.core.domain.scheduler.PortraitStorage

interface PortraitManager : PortraitStorage {
    suspend fun pickImage(): String?

    suspend fun loadForCrop(path: String, maxEdgePx: Int = CROP_MAX_EDGE_PX): ImageBitmap?

    suspend fun saveCropped(sourcePath: String, crop: CropSpec): String?

    suspend fun commit(tmpPath: String, deceasedId: Long): String?

    suspend fun delete(relativePath: String)

    suspend fun load(relativePath: String, maxEdgePx: Int = PORTRAIT_HEIGHT_PX): ImageBitmap?

    suspend fun cleanTemp()

    companion object {
        const val CROP_MAX_EDGE_PX = 1600
        const val PORTRAIT_WIDTH_PX = 960
        const val PORTRAIT_HEIGHT_PX = 1200
    }
}
