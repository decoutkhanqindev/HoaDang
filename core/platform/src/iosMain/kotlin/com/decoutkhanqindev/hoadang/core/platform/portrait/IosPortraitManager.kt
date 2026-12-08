package com.decoutkhanqindev.hoadang.core.platform.portrait

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.toByteArray
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import com.decoutkhanqindev.hoadang.core.platform.topViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.writeToURL
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import kotlin.math.floor
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosPortraitManager(
    private val filesDir: String,
    private val maxSourceBytes: Long = MAX_SOURCE_BYTES,
) : PortraitManager, Tag {
    private val basePath = NSURL.fileURLWithPath(filesDir).URLByStandardizingPath?.path ?: filesDir
    private val root = NSURL.fileURLWithPath(basePath).URLByAppendingPathComponent(DIR_PORTRAITS)
    private val tmp = root?.URLByAppendingPathComponent(DIR_TMP)
    private var activeDelegate: PickerDelegate? = null

    override suspend fun pickImage(): String? = withContextCatching(
        Dispatchers.Main,
        block = {
            val top = topViewController()
            if (top == null) {
                log(tag).w { "No view controller to present the photo picker" }
                null
            } else {
                suspendCancellableCoroutine { continuation ->
                    val delegate = PickerDelegate(this@IosPortraitManager, continuation) { activeDelegate = null }
                    activeDelegate = delegate
                    val config = PHPickerConfiguration()
                    config.filter = platform.PhotosUI.PHPickerFilter.imagesFilter()
                    config.selectionLimit = 1L
                    val picker = PHPickerViewController(configuration = config)
                    picker.delegate = delegate
                    top.presentViewController(picker, animated = true, completion = null)
                    continuation.invokeOnCancellation { activeDelegate = null }
                }
            }
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Photo picker failed" }
            null
        },
    )

    override suspend fun loadForCrop(path: String, maxEdgePx: Int): ImageBitmap? = loadImage(path, maxEdgePx)

    override suspend fun load(relativePath: String, maxEdgePx: Int): ImageBitmap? = loadImage(relativePath, maxEdgePx)

    override suspend fun saveCropped(sourcePath: String, crop: CropSpec): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val image = resolve(sourcePath)?.let { decode(it, SAVE_MAX_EDGE_PX) } ?: return@withContextCatching null
            val transform = portraitCropTransform(image.width, image.height, crop)
            val surface = Surface.makeRasterN32Premul(transform.outputWidth, transform.outputHeight)
            val canvas = surface.canvas
            canvas.translate(transform.centerX, transform.centerY)
            canvas.scale(transform.scale, transform.scale)
            canvas.rotate(transform.rotationDegrees)
            canvas.translate(-image.width / 2f, -image.height / 2f)
            val bounds = Rect.makeWH(image.width.toFloat(), image.height.toFloat())
            canvas.drawImageRect(image, bounds, bounds, SamplingMode.LINEAR, null, true)
            val encoded = surface.makeImageSnapshot().encodeToData(EncodedImageFormat.JPEG, JPEG_QUALITY)
            if (encoded == null) {
                log(tag).w { "Cannot encode cropped portrait to JPEG" }
                return@withContextCatching null
            }
            createTmpDir()
            val targetUrl = tmp?.URLByAppendingPathComponent("${NSUUID().UUIDString}$EXTENSION")
            val encodedBytes = encoded.getBytes(0, encoded.size)
            if (targetUrl == null || !encodedBytes.toNSData().writeToURL(targetUrl, atomically = true)) {
                log(tag).w { "Cannot save cropped portrait" }
                return@withContextCatching null
            }
            relativeOf(targetUrl)
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Save cropped portrait failed" }
            null
        },
    )

    override suspend fun commit(tmpPath: String, deceasedId: Long): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(tmpPath)?.takeIf { exists(it) }
            if (from == null) return@withContextCatching null
            relativeOf(move(from, root?.URLByAppendingPathComponent("$deceasedId$EXTENSION")))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Commit portrait $tmpPath failed" }
            null
        },
    )

    override suspend fun moveToTrash(path: String): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(path)?.takeIf { exists(it) && it.URLByDeletingLastPathComponent?.path == root?.path }
            if (from == null) return@withContextCatching null
            createTmpDir()
            relativeOf(move(from, tmp?.URLByAppendingPathComponent("$PREFIX_TRASH${from.lastPathComponent}")))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Move portrait $path to trash failed" }
            null
        },
    )

    override suspend fun restoreFromTrash(trashPath: String): String? = withContextCatching(
        Dispatchers.IO,
        block = {
            val from = resolve(trashPath)?.takeIf { exists(it) && it.lastPathComponent?.startsWith(PREFIX_TRASH) == true }
            if (from == null) return@withContextCatching null
            val originalName = from.lastPathComponent?.removePrefix(PREFIX_TRASH) ?: return@withContextCatching null
            relativeOf(move(from, root?.URLByAppendingPathComponent(originalName)))
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Restore portrait $trashPath failed" }
            null
        },
    )

    override suspend fun delete(relativePath: String) = withContextCatching(
        Dispatchers.IO,
        block = {
            resolve(relativePath)?.let { NSFileManager.defaultManager.removeItemAtURL(it, null) }
            Unit
        },
        catch = { throwable -> log(tag).w(throwable) { "Delete portrait $relativePath failed" } },
    )

    override suspend fun cleanTemp() = withContextCatching(
        Dispatchers.IO,
        block = {
            tmp?.let { url ->
                NSFileManager.defaultManager.contentsOfDirectoryAtURL(url, includingPropertiesForKeys = null, options = 0u, error = null)
                    ?.filterIsInstance<NSURL>()
                    ?.forEach { NSFileManager.defaultManager.removeItemAtURL(it, null) }
            }
            Unit
        },
        catch = { throwable -> log(tag).w(throwable) { "Clean portrait temp failed" } },
    )

    private suspend fun loadImage(path: String, maxEdgePx: Int): ImageBitmap? = withContextCatching(
        Dispatchers.IO,
        block = {
            resolve(path)?.takeIf(::exists)?.let { decode(it, maxEdgePx) }?.toComposeImageBitmap()
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Load portrait $path failed" }
            null
        },
    )

    private fun decode(url: NSURL, maxEdgePx: Int): Image? {
        val source = url.path?.let { UIImage.imageWithContentsOfFile(it) } ?: return null
        val (width, height) = source.size.useContents { width to height }
        val ratio = minOf(1.0, maxEdgePx / maxOf(width, height))
        val targetWidth = floor(width * ratio).coerceAtLeast(1.0)
        val targetHeight = floor(height * ratio).coerceAtLeast(1.0)
        val thumbnail = source.imageByPreparingThumbnailOfSize(CGSizeMake(targetWidth, targetHeight)) ?: source
        val format = UIGraphicsImageRendererFormat().apply {
            scale = 1.0
            opaque = true
        }
        val upright = UIGraphicsImageRenderer(CGSizeMake(targetWidth, targetHeight), format).imageWithActions {
            thumbnail.drawInRect(CGRectMake(0.0, 0.0, targetWidth, targetHeight))
        }
        val jpeg = UIImageJPEGRepresentation(upright, DECODE_JPEG_QUALITY) ?: return null
        return Image.makeFromEncoded(jpeg.toByteArray())
    }

    private fun move(from: NSURL, to: NSURL?): NSURL? {
        if (to == null) return null
        val manager = NSFileManager.defaultManager
        if (manager.fileExistsAtPath(to.path ?: "")) {
            manager.removeItemAtURL(to, null)
        }
        if (!manager.moveItemAtURL(from, to, null)) {
            val data = NSData.dataWithContentsOfURL(from)
            if (data == null || !data.writeToURL(to, atomically = true)) {
                log(tag).w { "Cannot move portrait from ${from.path} to ${to.path}" }
                return null
            }
            manager.removeItemAtURL(from, null)
        }
        return to
    }

    private fun resolve(relativePath: String): NSURL? {
        val url = NSURL.fileURLWithPath(basePath).URLByAppendingPathComponent(relativePath)?.URLByStandardizingPath
        val isInside = url?.path?.startsWith("${root?.path}/") == true
        if (!isInside) log(tag).w { "Portrait path outside $DIR_PORTRAITS refused: $relativePath" }
        return url?.takeIf { isInside }
    }

    private fun relativeOf(url: NSURL?): String? = url?.path?.removePrefix("$basePath/")

    private fun createTmpDir() {
        tmp?.let { url ->
            if (!NSFileManager.defaultManager.fileExistsAtPath(url.path ?: "")) {
                NSFileManager.defaultManager.createDirectoryAtURL(url, withIntermediateDirectories = true, attributes = null, error = null)
            }
        }
    }

    private fun exists(url: NSURL): Boolean = NSFileManager.defaultManager.fileExistsAtPath(url.path ?: "")

    private class PickerDelegate(
        private val manager: IosPortraitManager,
        private val continuation: CancellableContinuation<String?>,
        private val onFinished: () -> Unit,
    ) : NSObject(), PHPickerViewControllerDelegateProtocol {
        override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
            picker.dismissViewControllerAnimated(true, completion = null)
            val results = didFinishPicking.filterIsInstance<PHPickerResult>()
            if (results.isEmpty()) {
                finish(null)
                return
            }
            val result = results.first()
            val itemProvider = result.itemProvider
            if (!itemProvider.hasItemConformingToTypeIdentifier(UTTypeImage.identifier)) {
                finish(null)
                return
            }
            val tag = manager.tag
            itemProvider.loadFileRepresentationForTypeIdentifier(UTTypeImage.identifier) { url, error ->
                if (url == null || error != null) {
                    log(tag).w { "Cannot load picked image: ${error?.localizedDescription}" }
                    finish(null)
                    return@loadFileRepresentationForTypeIdentifier
                }
                val size = NSFileManager.defaultManager.attributesOfItemAtPath(url.path ?: "", null)
                    ?.get(platform.Foundation.NSFileSize) as? NSNumber
                if (size == null || size.longLongValue > manager.maxSourceBytes) {
                    log(tag).w { "Picked image missing or larger than ${manager.maxSourceBytes} bytes" }
                    finish(null)
                    return@loadFileRepresentationForTypeIdentifier
                }
                manager.createTmpDir()
                val targetUrl = manager.tmp?.URLByAppendingPathComponent("$PREFIX_SOURCE${NSUUID().UUIDString}")
                if (targetUrl == null || !NSFileManager.defaultManager.copyItemAtURL(url, targetUrl, null)) {
                    log(tag).w { "Cannot copy picked image to temp" }
                    finish(null)
                    return@loadFileRepresentationForTypeIdentifier
                }
                val relative = manager.relativeOf(targetUrl)
                finish(relative)
            }
        }

        private fun finish(result: String?) {
            onFinished()
            if (continuation.isActive) continuation.resume(result)
        }
    }

    companion object {
        private const val DIR_PORTRAITS = "portraits"
        private const val DIR_TMP = "tmp"
        private const val PREFIX_SOURCE = "source-"
        private const val PREFIX_TRASH = "trash-"
        private const val EXTENSION = ".jpg"
        private const val JPEG_QUALITY = 85
        private const val DECODE_JPEG_QUALITY = 0.95
        private const val SAVE_MAX_EDGE_PX = 2048
        private const val MAX_SOURCE_BYTES = 64L * 1024 * 1024
    }
}
