package com.decoutkhanqindev.hoadang.core.platform.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import kotlinx.coroutines.Dispatchers
import java.io.File

class AndroidShareManager(private val context: Context) : ShareManager, Tag {
    override fun shareText(text: String) {
        start(Intent(Intent.ACTION_SEND).setType(MIME_TEXT).putExtra(Intent.EXTRA_TEXT, text))
    }

    override suspend fun shareImage(png: ByteArray, text: String) = withContextCatching(
        context = Dispatchers.IO,
        block = {
            val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
            File(dir, SHARE_FILE).writeBytes(png)
            val uri = Uri.parse("content://${context.packageName}$AUTHORITY_SUFFIX/$SHARE_DIR/$SHARE_FILE")
            start(
                Intent(Intent.ACTION_SEND)
                    .setType(MIME_PNG)
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .putExtra(Intent.EXTRA_TEXT, text)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    .apply { clipData = ClipData.newRawUri(null, uri) }
            )
        },
        catch = { throwable -> log(tag).e(throwable) { "Image share failed" } },
    )

    override suspend fun saveImage(png: ByteArray): Boolean = withContextCatching(
        context = Dispatchers.IO,
        block = {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$FILE_PREFIX${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, MIME_PNG)
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContextCatching false
            resolver.openOutputStream(uri)?.use { it.write(png) } ?: run {
                resolver.delete(uri, null, null)
                return@withContextCatching false
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        },
        catch = { throwable ->
            log(tag).e(throwable) { "Image save failed" }
            false
        },
    )

    private fun start(send: Intent) {
        try {
            context.startActivity(
                Intent.createChooser(send, null)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            )
        } catch (e: ActivityNotFoundException) {
            log(tag).w(e) { "No app can share" }
        }
    }

    companion object {
        private const val MIME_TEXT = "text/plain"
        private const val MIME_PNG = "image/png"
        private const val SHARE_DIR = "shared"
        private const val SHARE_FILE = "share.png"
        private const val AUTHORITY_SUFFIX = ".fileprovider"
        private const val FILE_PREFIX = "hoadang-"
        private const val ALBUM = "Hoa Đăng"
    }
}
