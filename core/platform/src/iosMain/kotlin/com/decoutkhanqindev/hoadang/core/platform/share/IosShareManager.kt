package com.decoutkhanqindev.hoadang.core.platform.share

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.platform.topViewController
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetCreationRequest
import platform.Photos.PHAssetResourceTypePhoto
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage
import kotlin.coroutines.resume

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

    override suspend fun saveImage(png: ByteArray): Boolean = withContextCatching(
        context = Dispatchers.Default,
        block = {
            val data = png.toNSData()
            val status = suspendCancellableCoroutine { continuation ->
                PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelAddOnly) { continuation.resume(it) }
            }
            if (status != PHAuthorizationStatusAuthorized && status != PHAuthorizationStatusLimited) {
                log(tag).w { "Photo library add access denied: $status" }
                return@withContextCatching false
            }
            suspendCancellableCoroutine { continuation ->
                PHPhotoLibrary.sharedPhotoLibrary().performChanges(
                    changeBlock = {
                        PHAssetCreationRequest.creationRequestForAsset()
                            .addResourceWithType(PHAssetResourceTypePhoto, data = data, options = null)
                    },
                    completionHandler = { isSaved, error ->
                        if (!isSaved) log(tag).w { "Image save failed: ${error?.localizedDescription}" }
                        continuation.resume(isSaved)
                    },
                )
            }
        },
        catch = { throwable ->
            log(tag).e(throwable) { "Image save failed" }
            false
        },
    )

    private fun present(items: List<Any>) {
        val top = topViewController() ?: run {
            log(tag).w { "No view controller to present the share sheet" }
            return
        }
        val sheet = UIActivityViewController(activityItems = items, applicationActivities = null)
        top.presentViewController(sheet, animated = true, completion = null)
    }
}
