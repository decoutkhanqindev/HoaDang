package com.decoutkhanqindev.hoadang.core.content

class FakeContentFiles(
    private val files: Map<String, ByteArray>
) : ContentFiles {
    var readCount = 0
        private set

    override suspend fun read(name: String): ByteArray? {
        readCount++
        return files[name]
    }
}
