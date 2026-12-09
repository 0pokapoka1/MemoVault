package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.Charset

class TextEncodingTest {
    @Test
    fun decodesUtf8Bom() {
        val body = "Tiếng Việt – MemoVault"
        val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + body.toByteArray(Charsets.UTF_8)
        val decoded = decodeTextBytes(bytes)
        assertEquals(body, decoded.first)
        assertEquals(Charsets.UTF_8, decoded.second.charset)
        assertEquals(3, decoded.second.bom.size)
    }

    @Test
    fun decodesUtf16LittleEndianBom() {
        val body = "Ghi chú tiếng Việt"
        val bytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + body.toByteArray(Charset.forName("UTF-16LE"))
        val decoded = decodeTextBytes(bytes)
        assertEquals(body, decoded.first)
        assertEquals("UTF-16LE", decoded.second.charset.name())
        assertEquals(2, decoded.second.bom.size)
    }

    @Test
    fun decodesUtf16BigEndianBom() {
        val body = "MemoVault – văn bản"
        val bytes = byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + body.toByteArray(Charset.forName("UTF-16BE"))
        val decoded = decodeTextBytes(bytes)
        assertEquals(body, decoded.first)
        assertEquals("UTF-16BE", decoded.second.charset.name())
        assertEquals(2, decoded.second.bom.size)
    }

    @Test
    fun defaultsBomlessTextToUtf8() {
        val body = "Không mất dấu"
        val decoded = decodeTextBytes(body.toByteArray(Charsets.UTF_8))
        assertEquals(body, decoded.first)
        assertEquals(Charsets.UTF_8, decoded.second.charset)
        assertEquals(0, decoded.second.bom.size)
    }
    @Test
    fun rejectsMalformedUtf8InsteadOfSilentlyReplacingBytes() {
        val malformed = byteArrayOf(0x54, 0x69, 0xE1.toByte(), 0x28, 0x6E, 0x67)
        try {
            decodeTextBytes(malformed)
            throw AssertionError("Malformed UTF-8 must be rejected")
        } catch (error: IllegalArgumentException) {
            assertTrue(error.message.orEmpty().contains("dữ liệu không hợp lệ"))
        }
    }

    @Test
    fun rejectsMalformedUtf16InsteadOfSilentlyReplacingCodeUnits() {
        val malformed = byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x00, 0xD8.toByte())
        try {
            decodeTextBytes(malformed)
            throw AssertionError("Malformed UTF-16 must be rejected")
        } catch (error: IllegalArgumentException) {
            assertTrue(error.message.orEmpty().contains("dữ liệu không hợp lệ"))
        }
    }
}
