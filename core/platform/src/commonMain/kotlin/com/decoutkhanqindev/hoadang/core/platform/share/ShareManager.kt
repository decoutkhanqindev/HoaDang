package com.decoutkhanqindev.hoadang.core.platform.share

interface ShareManager {
    fun shareText(text: String)

    suspend fun shareImage(png: ByteArray, text: String)

    suspend fun saveImage(png: ByteArray): Boolean
}
