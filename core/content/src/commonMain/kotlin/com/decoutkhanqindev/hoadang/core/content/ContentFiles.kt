package com.decoutkhanqindev.hoadang.core.content

fun interface ContentFiles {
    suspend fun read(name: String): ByteArray?
}
