package com.decoutkhanqindev.hoadang.core.platform.share

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.topViewController
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import kotlinx.coroutines.Dispatchers
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage

class IosShareManager : ShareManager, Tag {
    override fun shareText(text: String) {
        present(listOf(text))
    }

    override suspend fun shareImage(png: ByteArray, text: String) = withContextCatching(
        context = Dispatchers.Main,
        block = {
            val image = UIImage.imageWithData(png.toNSData()) ?: error("PNG decode failed")
            present(listOf(image, text))
        },
        catch = { throwable -> log(tag).e(throwable) { "Image share failed" } },
    )

    override suspend fun saveImage(png: ByteArray): Boolean {
        // TODO: save to Photos once Info.plist declares NSPhotoLibraryAddUsageDescription (build-plan M-iOS)
        log(tag).w { "Image save is not available on iOS yet" }
        return false
    }

    private fun present(items: List<Any>) {
        val top = topViewController() ?: run {
            log(tag).w { "No view controller to present the share sheet" }
            return
        }
        val sheet = UIActivityViewController(activityItems = items, applicationActivities = null)
        top.presentViewController(sheet, animated = true, completion = null)
    }
}
