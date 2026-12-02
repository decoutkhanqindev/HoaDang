package com.decoutkhanqindev.hoadang.core.platform.portrait

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.copyAtMost
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class AndroidPortraitManager(
    private val context: Context,
    private val bridge: AndroidActivityBridge,
    private val maxSourceBytes: Long = MAX_SOURCE_BYTES,
) : PortraitManager, Tag {
    private val root = File(context.filesDir, DIR_PORTRAITS)
    private val tmp = File(root, DIR_TMP)

    override suspend fun pickImage(): String? {
        val uri = pickUri() ?: return null
        return withContextCatching(
            Dispatchers.IO,
            block = {
                tmp.mkdirs()
                val target = File(tmp, "$PREFIX_SOURCE${UUID.randomUUID()}")
                val isCopied = context.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyAtMost(output, maxSourceBytes) }
                } ?: false
                if (isCopied) {
                    relativeOf(target)
                } else {
                    target.delete()
                    log(tag).w { "Picked image not copied (missing or larger than $maxSourceBytes bytes)" }
                    null
                }
            },
            catch = { throwable ->
                log(tag).w(throwable) { "Copy picked image failed" }
                null
            },
        )
    }

    override suspend fun loadForCrop(path: String, maxEdgePx: Int): ImageBitmap? = loadImage(path, maxEdgePx)

    override suspend fun load(relativePath: String, maxEdgePx: Int): ImageBitmap? = loadImage(relativePath, maxEdgePx)

    override suspend fun saveCropped(sourcePath: String, crop: CropSpec): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val source = resolve(sourcePath) ?: return@withContextCatching null
            val image = decode(source, SAVE_MAX_EDGE_PX)
            val transform = portraitCropTransform(image.width, image.height, crop)
            val output = Bitmap.createBitmap(transform.outputWidth, transform.outputHeight, Bitmap.Config.ARGB_8888)
            val matrix = Matrix().apply {
                postTranslate(-image.width / 2f, -image.height / 2f)
                postRotate(transform.rotationDegrees)
                postScale(transform.scale, transform.scale)
                postTranslate(transform.centerX, transform.centerY)
            }
            Canvas(output).drawBitmap(image, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
            image.recycle()
            tmp.mkdirs()
            val target = File(tmp, "${UUID.randomUUID()}$EXTENSION")
            target.outputStream().use { output.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            output.recycle()
            relativeOf(target)
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Save cropped portrait failed" }
            null
        },
    )

    override suspend fun commit(tmpPath: String, deceasedId: Long): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(tmpPath)?.takeIf { it.isFile } ?: return@withContextCatching null
            relativeOf(move(from, File(root, "$deceasedId$EXTENSION")))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Commit portrait $tmpPath failed" }
            null
        },
    )

    override suspend fun moveToTrash(path: String): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(path)?.takeIf { it.isFile && it.parentFile == root.canonicalFile } ?: return@withContextCatching null
            tmp.mkdirs()
            relativeOf(move(from, File(tmp, "$PREFIX_TRASH${from.name}")))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Move portrait $path to trash failed" }
            null
        },
    )

    override suspend fun restoreFromTrash(trashPath: String): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(trashPath)?.takeIf { it.isFile && it.name.startsWith(PREFIX_TRASH) }
                ?: return@withContextCatching null
            relativeOf(move(from, File(root, from.name.removePrefix(PREFIX_TRASH))))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Restore portrait $trashPath failed" }
            null
        },
    )

    override suspend fun delete(relativePath: String) = withContextCatching(
        Dispatchers.IO,
        block = {
            resolve(relativePath)?.delete()
            Unit
        },
        catch = { throwable -> log(tag).w(throwable) { "Delete portrait $relativePath failed" } },
    )

    override suspend fun cleanTemp() = withContextCatching(
        Dispatchers.IO,
        block = {
            tmp.listFiles()?.forEach(File::delete)
            Unit
        },
        catch = { throwable -> log(tag).w(throwable) { "Clean portrait temp failed" } },
    )

    private suspend fun pickUri(): Uri? {
        val requester = bridge.imagePicker ?: run {
            log(tag).w { "No activity attached, photo picker not shown" }
            return null
        }
        return withContextCatching(
            Dispatchers.Main.immediate,
            block = { requester.pickImage() },
            catch = { throwable ->
                log(tag).w(throwable) { "Photo picker failed" }
                null
            },
        )
    }

    private suspend fun loadImage(path: String, maxEdgePx: Int): ImageBitmap? = withContextCatching(
        Dispatchers.IO,
        block = { resolve(path)?.takeIf { it.isFile }?.let { decode(it, maxEdgePx).asImageBitmap() } },
        catch = { throwable ->
            log(tag).w(throwable) { "Load portrait $path failed" }
            null
        },
    )

    private fun decode(file: File, maxEdgePx: Int): Bitmap =
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longEdge = max(info.size.width, info.size.height)
            if (longEdge > maxEdgePx) {
                val ratio = maxEdgePx.toFloat() / longEdge
                decoder.setTargetSize(
                    (info.size.width * ratio).roundToInt().coerceAtLeast(1),
                    (info.size.height * ratio).roundToInt().coerceAtLeast(1),
                )
            }
        }

    private fun move(from: File, to: File): File {
        if (!from.renameTo(to)) {
            from.copyTo(to, overwrite = true)
            from.delete()
        }
        return to
    }

    private fun resolve(relativePath: String): File? {
        val file = File(context.filesDir, relativePath).canonicalFile
        val isInside = file.path.startsWith(root.canonicalPath + File.separator)
        if (!isInside) log(tag).w { "Portrait path outside $DIR_PORTRAITS refused: $relativePath" }
        return file.takeIf { isInside }
    }

    private fun relativeOf(file: File): String = file.canonicalFile.relativeTo(context.filesDir.canonicalFile).invariantSeparatorsPath

    companion object {
        private const val DIR_PORTRAITS = "portraits"
        private const val DIR_TMP = "tmp"
        private const val PREFIX_SOURCE = "source-"
        private const val PREFIX_TRASH = "trash-"
        private const val EXTENSION = ".jpg"
        private const val JPEG_QUALITY = 85
        private const val SAVE_MAX_EDGE_PX = 2048
        private const val MAX_SOURCE_BYTES = 64L * 1024 * 1024
    }
}
