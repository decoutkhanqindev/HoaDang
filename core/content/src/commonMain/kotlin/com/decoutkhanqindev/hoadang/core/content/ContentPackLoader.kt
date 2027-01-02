package com.decoutkhanqindev.hoadang.core.content

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ContentPackLoader(
    private val bundled: ContentFiles = BundledContentFiles(),
    private val downloaded: ContentFiles? = null
) : Tag {
    val hasUpdateSource: Boolean = downloaded != null

    private val mutex = Mutex()
    private var cached: ContentPack? = null

    suspend fun pack(): ContentPack = mutex.withLock {
        cached ?: load().also { cached = it }
    }

    private suspend fun load(): ContentPack {
        val bundledPack = when (val check = ContentPackParser.parse(bundled.readAll())) {
            is ContentPackCheck.Valid -> check.pack
            is ContentPackCheck.Invalid -> error("Bundled content pack is invalid: ${check.problem}")
        }

        downloaded ?: return bundledPack

        return when (val check = ContentPackParser.validateUpdate(downloaded.readAll(), bundledPack)) {
            is ContentPackCheck.Valid -> {
                check.pack.takeIf { it.manifest.packVersion > bundledPack.manifest.packVersion } ?: bundledPack
            }
            is ContentPackCheck.Invalid -> {
                log(tag).w { "Downloaded content pack rejected: ${check.problem}" }
                bundledPack
            }
        }
    }

    private suspend fun ContentFiles.readAll(): Map<String, ByteArray> =
        (listOf(ContentPackParser.MANIFEST_FILE) + ContentPackParser.DATA_FILES + ContentPackParser.OPTIONAL_FILES)
            .mapNotNull { name -> read(name)?.let { name to it } }
            .toMap()

    // TODO: download the update pack once its host is chosen (tech-design 18, item 8)
    suspend fun checkForUpdate(): Boolean = false
}
