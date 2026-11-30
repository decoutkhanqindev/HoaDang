package com.decoutkhanqindev.hoadang.core.designsystem.image

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import kotlinx.coroutines.Dispatchers

expect fun ImageBitmap.toPngBytes(): ByteArray

suspend fun GraphicsLayer.toPngBytes(): Result<ByteArray> {
    val bitmap = suspendRunCatching { toImageBitmap() }.getOrElse { return Result.failure(it) }
    return withContextCatching(
        context = Dispatchers.Default,
        block = { Result.success(bitmap.toPngBytes()) },
        catch = { e -> Result.failure(e) },
    )
}
