package com.decoutkhanqindev.hoadang.core.platform

import java.io.InputStream
import java.io.OutputStream

internal fun InputStream.copyAtMost(output: OutputStream, limitBytes: Long): Boolean {
    val buffer = ByteArray(BUFFER_BYTES)
    var total = 0L
    while (true) {
        val count = read(buffer)
        if (count < 0) return true
        total += count
        if (total > limitBytes) return false
        output.write(buffer, 0, count)
    }
}

private const val BUFFER_BYTES = 64 * 1024
