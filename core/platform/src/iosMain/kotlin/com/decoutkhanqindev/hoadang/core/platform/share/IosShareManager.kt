package com.decoutkhanqindev.hoadang.core.platform.share

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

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

    private fun topViewController(): UIViewController? {
        val window = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
            .firstOrNull { it.isKeyWindow() }
        var top = window?.rootViewController
        while (top?.presentedViewController != null) top = top.presentedViewController
        return top
    }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun ByteArray.toNSData(): NSData = if (isEmpty()) NSData() else usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }
}
