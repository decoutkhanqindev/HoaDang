package com.decoutkhanqindev.hoadang.core.data.backup

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import okio.Buffer

internal object StoredZip {
    private const val LOCAL_SIGNATURE = 0x04034b50
    private const val CENTRAL_SIGNATURE = 0x02014b50
    private const val END_SIGNATURE = 0x06054b50
    private const val VERSION = 20
    private const val UTF8_NAMES_FLAG = 0x0800
    private const val METHOD_STORED = 0
    private const val LOCAL_HEADER_SIZE = 30
    private const val CENTRAL_HEADER_SIZE = 46
    private const val END_RECORD_SIZE = 22
    private const val MAX_COMMENT_SIZE = 0xFFFF
    private const val CRC_POLYNOMIAL = 0xEDB88320.toInt()

    private val crcTable = IntArray(256) { index ->
        var crc = index
        repeat(8) { crc = if (crc and 1 != 0) (crc ushr 1) xor CRC_POLYNOMIAL else crc ushr 1 }
        crc
    }

    fun crc32(bytes: ByteArray): Int {
        var crc = -1
        for (byte in bytes) crc = crcTable[(crc xor byte.toInt()) and 0xFF] xor (crc ushr 8)
        return crc.inv()
    }

    fun write(entries: Map<String, ByteArray>, date: LocalDate): ByteArray {
        val dosDate = ((date.year - 1980) shl 9) or (date.month.number shl 5) or date.day
        val body = Buffer()
        val central = Buffer()
        for ((name, data) in entries) {
            val nameBytes = name.encodeToByteArray()
            val crc = crc32(data)
            val offset = body.size.toInt()
            body.writeIntLe(LOCAL_SIGNATURE)
            body.writeShortLe(VERSION)
            body.writeEntryFields(dosDate, crc, data.size, nameBytes.size)
            body.writeShortLe(0)
            body.write(nameBytes)
            body.write(data)

            central.writeIntLe(CENTRAL_SIGNATURE)
            central.writeShortLe(VERSION)
            central.writeShortLe(VERSION)
            central.writeEntryFields(dosDate, crc, data.size, nameBytes.size)
            central.writeShortLe(0)
            central.writeShortLe(0)
            central.writeShortLe(0)
            central.writeShortLe(0)
            central.writeIntLe(0)
            central.writeIntLe(offset)
            central.write(nameBytes)
        }
        val centralOffset = body.size.toInt()
        val centralSize = central.size.toInt()
        body.writeAll(central)
        body.writeIntLe(END_SIGNATURE)
        body.writeShortLe(0)
        body.writeShortLe(0)
        body.writeShortLe(entries.size)
        body.writeShortLe(entries.size)
        body.writeIntLe(centralSize)
        body.writeIntLe(centralOffset)
        body.writeShortLe(0)
        return body.readByteArray()
    }

    fun read(bytes: ByteArray): Map<String, ByteArray> {
        val lowest = maxOf(0, bytes.size - END_RECORD_SIZE - MAX_COMMENT_SIZE)
        val end = (bytes.size - END_RECORD_SIZE downTo lowest).firstOrNull { bytes.intAt(it) == END_SIGNATURE }
        requireNotNull(end) { "No end of central directory" }
        val count = bytes.shortAt(end + 10)
        var cursor = bytes.intAt(end + 16)
        val entries = LinkedHashMap<String, ByteArray>()
        repeat(count) {
            require(cursor in 0..bytes.size - CENTRAL_HEADER_SIZE && bytes.intAt(cursor) == CENTRAL_SIGNATURE) {
                "Bad central directory entry"
            }
            require(bytes.shortAt(cursor + 10) == METHOD_STORED) { "Compressed entries are not supported" }
            val crc = bytes.intAt(cursor + 16)
            val size = bytes.intAt(cursor + 20)
            val nameLength = bytes.shortAt(cursor + 28)
            val extraLength = bytes.shortAt(cursor + 30)
            val commentLength = bytes.shortAt(cursor + 32)
            val localOffset = bytes.intAt(cursor + 42)
            val nameStart = cursor + CENTRAL_HEADER_SIZE
            require(nameStart + nameLength <= bytes.size) { "Bad entry name" }
            val name = bytes.decodeToString(nameStart, nameStart + nameLength)
            require(localOffset in 0..bytes.size - LOCAL_HEADER_SIZE && bytes.intAt(localOffset) == LOCAL_SIGNATURE) {
                "Bad local header for $name"
            }
            val dataStart = localOffset + LOCAL_HEADER_SIZE + bytes.shortAt(localOffset + 26) + bytes.shortAt(localOffset + 28)
            require(size >= 0 && dataStart <= bytes.size - size) { "Entry $name is out of bounds" }
            val data = bytes.copyOfRange(dataStart, dataStart + size)
            require(crc32(data) == crc) { "CRC mismatch for $name" }
            entries[name] = data
            cursor = nameStart + nameLength + extraLength + commentLength
        }
        return entries
    }

    private fun Buffer.writeEntryFields(dosDate: Int, crc: Int, size: Int, nameLength: Int) {
        writeShortLe(UTF8_NAMES_FLAG)
        writeShortLe(METHOD_STORED)
        writeShortLe(0)
        writeShortLe(dosDate)
        writeIntLe(crc)
        writeIntLe(size)
        writeIntLe(size)
        writeShortLe(nameLength)
    }

    private fun ByteArray.shortAt(index: Int): Int = (this[index].toInt() and 0xFF) or ((this[index + 1].toInt() and 0xFF) shl 8)

    private fun ByteArray.intAt(index: Int): Int = shortAt(index) or (shortAt(index + 2) shl 16)
}
