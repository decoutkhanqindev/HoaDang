package com.decoutkhanqindev.hoadang.core.platform.transfer

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.toByteArray
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import com.decoutkhanqindev.hoadang.core.platform.topViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.URLByAppendingPathComponent
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.writeToURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeData
import platform.darwin.NSObject
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class IosFileTransferManager(
    private val maxBackupBytes: Long = MAX_BACKUP_BYTES,
) : FileTransferManager, Tag {
    private var activeDelegate: PickerDelegate? = null

    override suspend fun saveBackup(bytes: ByteArray, suggestedName: String): FileSaveResult {
        val tempUrl = NSURL.fileURLWithPath(NSTemporaryDirectory()).URLByAppendingPathComponent(suggestedName) ?: return FileSaveResult.FAILED
        val isWritten = withContextCatching(
            context = Dispatchers.IO,
            block = { bytes.toNSData().writeToURL(tempUrl, atomically = true) },
            catch = { throwable ->
                log(tag).w(throwable) { "Write backup $suggestedName failed" }
                false
            },
        )
        if (!isWritten) return FileSaveResult.FAILED
        val urls = pick { UIDocumentPickerViewController(forExportingURLs = listOf(tempUrl), asCopy = true) }
        remove(tempUrl)
        return if (urls != null) FileSaveResult.SAVED else FileSaveResult.CANCELLED
    }

    override suspend fun pickBackup(): ByteArray? {
        val url = pick { UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeData), asCopy = true) }
            ?.firstOrNull() ?: return null
        return withContextCatching(
            context = Dispatchers.IO,
            block = {
                val path = url.path
                val size = path?.let { NSFileManager.defaultManager.attributesOfItemAtPath(it, null)?.get(NSFileSize) as? NSNumber }
                if (size == null || size.longLongValue > maxBackupBytes) {
                    log(tag).w { "Backup missing or larger than $maxBackupBytes bytes, not read" }
                    null
                } else {
                    NSData.dataWithContentsOfURL(url)?.toByteArray()
                }
            },
            catch = { throwable ->
                log(tag).w(throwable) { "Read backup failed" }
                null
            },
        ).also { remove(url) }
    }

    private suspend fun pick(create: () -> UIDocumentPickerViewController): List<NSURL>? = withContextCatching(
        context = Dispatchers.Main,
        block = {
            val top = topViewController()
            if (top == null) {
                log(tag).w { "No view controller to present the document picker" }
                null
            } else {
                suspendCancellableCoroutine { continuation ->
                    val delegate = PickerDelegate(continuation) { activeDelegate = null }
                    activeDelegate = delegate
                    val picker = create()
                    picker.delegate = delegate
                    top.presentViewController(picker, animated = true, completion = null)
                    continuation.invokeOnCancellation { activeDelegate = null }
                }
            }
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Document picker failed" }
            null
        },
    )

    private fun remove(url: NSURL) {
        val path = url.path ?: return
        if (NSFileManager.defaultManager.fileExistsAtPath(path)) NSFileManager.defaultManager.removeItemAtURL(url, null)
    }

    private class PickerDelegate(
        private val continuation: CancellableContinuation<List<NSURL>?>,
        private val onFinished: () -> Unit,
    ) : NSObject(), UIDocumentPickerDelegateProtocol {
        override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
            finish(didPickDocumentsAtURLs.filterIsInstance<NSURL>())
        }

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
            finish(null)
        }

        private fun finish(urls: List<NSURL>?) {
            onFinished()
            if (continuation.isActive) continuation.resume(urls)
        }
    }

    companion object {
        private const val MAX_BACKUP_BYTES = 64L * 1024 * 1024
    }
}
