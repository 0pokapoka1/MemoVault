package com.memovault.app

import android.system.Os
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

data class TextEncoding(val charset: Charset, val bom: ByteArray)

fun encodeTextBytes(text: String, encoding: TextEncoding): ByteArray =
    encoding.bom + text.toByteArray(encoding.charset)

fun decodeTextBytes(bytes: ByteArray): Pair<String, TextEncoding> {
    val encoding = when {
        bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() ->
            TextEncoding(StandardCharsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() ->
            TextEncoding(Charset.forName("UTF-16LE"), byteArrayOf(0xFF.toByte(), 0xFE.toByte()))
        bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() ->
            TextEncoding(Charset.forName("UTF-16BE"), byteArrayOf(0xFE.toByte(), 0xFF.toByte()))
        else -> TextEncoding(StandardCharsets.UTF_8, byteArrayOf())
    }
    val text = try {
        encoding.charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes, encoding.bom.size, bytes.size - encoding.bom.size))
            .toString()
    } catch (error: java.nio.charset.CharacterCodingException) {
        throw IllegalArgumentException(
            "Tệp chứa dữ liệu không hợp lệ với mã hóa ${encoding.charset.name()}. MemoVault từ chối mở để tránh làm sai nội dung.",
            error
        )
    }
    return text to encoding
}

/** Writes to a sibling temporary file, syncs it, then atomically replaces the original. */
fun saveTextSafely(file: File, text: String, encoding: TextEncoding) {
    val parent = file.parentFile ?: error("Missing parent directory")
    if (!parent.exists() && !parent.mkdirs()) error("Cannot create parent directory")
    val temp = File.createTempFile("mv_", ".tmp", parent)
    try {
        FileOutputStream(temp).use { output ->
            output.write(encodeTextBytes(text, encoding))
            output.fd.sync()
        }
        Os.rename(temp.absolutePath, file.absolutePath)
    } catch (error: Throwable) {
        temp.delete()
        throw error
    }
}
