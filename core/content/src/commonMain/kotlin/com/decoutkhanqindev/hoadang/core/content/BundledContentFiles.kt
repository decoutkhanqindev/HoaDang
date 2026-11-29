package com.decoutkhanqindev.hoadang.core.content

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.content.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.jetbrains.compose.resources.ExperimentalResourceApi

internal class BundledContentFiles : ContentFiles, Tag {
    @OptIn(ExperimentalResourceApi::class)
    override suspend fun read(name: String): ByteArray? =
        withContextCatching(
            context = Dispatchers.IO,
            block = { Res.readBytes("files/content/$name") },
            catch = { log(tag).w(it) { "Failed to read bundled file: $name" }; null }
        )
}
