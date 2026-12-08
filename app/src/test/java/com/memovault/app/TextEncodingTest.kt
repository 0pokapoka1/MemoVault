package com.memovault.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.charset.Charset
import java.nio.charset.CharacterCodingException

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
    fun roundTripsMixedLineEndingsAndUnicodeWithoutBom() {
        val body = "Dòng tiếng Việt: Đặng Thị Ánh\r\nEmoji: 😀\nTab:\tEnd\r\n"
        val encoding = TextEncoding(Charsets.UTF_8, byteArrayOf())
        val encoded = encodeTextBytes(body, encoding)

        assertArrayEquals(body.toByteArray(Charsets.UTF_8), encoded)
        val decoded = decodeTextBytes(encoded)
        assertEquals(body, decoded.first)
        assertEquals(Charsets.UTF_8, decoded.second.charset)
        assertEquals(0, decoded.second.bom.size)
    }

    @Test
    fun roundTripsUtf8BomWithoutChangingText() {
        val body = "Tiếng Việt\r\nDòng hai\nKết thúc 😀"
        val encoding = TextEncoding(
            Charsets.UTF_8,
            byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        )
        val encoded = encodeTextBytes(body, encoding)

        assertArrayEquals(encoding.bom + body.toByteArray(Charsets.UTF_8), encoded)
        assertEquals(body, decodeTextBytes(encoded).first)
    }

    @Test
    fun roundTripsUtf16BothByteOrdersWithoutChangingText() {
        val body = "MemoVault – tiếng Việt\r\nDòng hai 😀"
        val variants = listOf(
            TextEncoding(Charset.forName("UTF-16LE"), byteArrayOf(0xFF.toByte(), 0xFE.toByte())),
            TextEncoding(Charset.forName("UTF-16BE"), byteArrayOf(0xFE.toByte(), 0xFF.toByte()))
        )

        variants.forEach { encoding ->
            val encoded = encodeTextBytes(body, encoding)
            assertArrayEquals(encoding.bom + body.toByteArray(encoding.charset), encoded)
            assertEquals(body, decodeTextBytes(encoded).first)
        }
    }
    @Test(expected = CharacterCodingException::class)
    fun rejectsMalformedBomlessUtf8InsteadOfReplacingBytes() {
        decodeTextBytes(byteArrayOf(0xC3.toByte(), 0x28))
    }

    @Test(expected = CharacterCodingException::class)
    fun rejectsTruncatedUtf16InsteadOfSilentlyDroppingData() {
        val bytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x41.toByte())
        decodeTextBytes(bytes)
    }

}
