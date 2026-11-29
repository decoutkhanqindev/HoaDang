package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.data.backup.StoredZip
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StoredZipTest {
    private val entries = mapOf(
        "backup.json" to """{"schemaVersion":1,"name":"Bà nội"}""".encodeToByteArray(),
        "portraits/12.jpg" to ByteArray(2000) { (it * 31).toByte() },
        "portraits/empty.jpg" to ByteArray(0),
    )

    @Test
    fun `crc32 matches the standard check value`() {
        assertEquals(0xCBF43926.toInt(), StoredZip.crc32("123456789".encodeToByteArray()))
    }

    @Test
    fun `written entries read back the same`() {
        val zip = StoredZip.write(entries, LocalDate(2026, 12, 1))
        val read = StoredZip.read(zip)

        assertEquals(entries.keys.toList(), read.keys.toList())
        entries.forEach { (name, bytes) -> assertContentEquals(bytes, read.getValue(name)) }
    }

    @Test
    fun `the archive starts with a local header and ends with the end record`() {
        val zip = StoredZip.write(entries, LocalDate(2026, 12, 1))

        assertContentEquals(byteArrayOf(0x50, 0x4b, 0x03, 0x04), zip.copyOfRange(0, 4))
        assertContentEquals(byteArrayOf(0x50, 0x4b, 0x05, 0x06), zip.copyOfRange(zip.size - 22, zip.size - 18))
    }

    @Test
    fun `bytes that are not a zip are rejected`() {
        assertFailsWith<IllegalArgumentException> { StoredZip.read("not a zip".encodeToByteArray()) }
        assertFailsWith<IllegalArgumentException> { StoredZip.read(ByteArray(0)) }
    }

    @Test
    fun `a changed byte fails the crc check`() {
        val zip = StoredZip.write(mapOf("backup.json" to "{}".encodeToByteArray()), LocalDate(2026, 12, 1))
        val dataIndex = 30 + "backup.json".length
        zip[dataIndex] = '['.code.toByte()

        assertFailsWith<IllegalArgumentException> { StoredZip.read(zip) }
    }
}
