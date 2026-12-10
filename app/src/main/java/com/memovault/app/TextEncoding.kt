package com.memovault.app

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

data class TextEncoding(val charset: Charset, val bom: ByteArray)

internal fun isSameTextEncoding(first: TextEncoding, second: TextEncoding): Boolean =
    first.charset.name().equals(second.charset.name(), ignoreCase = true) && first.bom.contentEquals(second.bom)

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
    val decoder = encoding.charset.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
    val text = try {
        decoder.decode(ByteBuffer.wrap(bytes, encoding.bom.size, bytes.size - encoding.bom.size)).toString()
    } catch (error: java.nio.charset.CharacterCodingException) {
        throw IllegalArgumentException("Tệp chứa dữ liệu không hợp lệ với ${encoding.charset.name()}; nội dung gốc được giữ nguyên.", error)
    }
    return text to encoding
}

/** Writes to a sibling temporary file, syncs it, then atomically replaces the original. */
private fun encodeTextStrictly(text: String, encoding: TextEncoding): ByteArray {
    val encoded = try {
        encoding.charset.newEncoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .encode(CharBuffer.wrap(text))
    } catch (error: CharacterCodingException) {
        throw IllegalArgumentException("Nội dung chứa ký tự không thể mã hóa bằng ${encoding.charset.name()}; tệp gốc được giữ nguyên.", error)
    }
    val contentBytes = ByteArray(encoded.remaining())
    encoded.get(contentBytes)
    return encoding.bom + contentBytes
}

internal fun sha256Bytes(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
    .digest(bytes).joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }

internal fun sha256File(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().buffered().use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
}

fun saveTextSafely(
    file: File,
    text: String,
    encoding: TextEncoding,
    expectedExistingSha256: String? = null
) {
    if (runCatching { java.nio.file.Files.isSymbolicLink(file.toPath()) }.getOrDefault(true)) {
        throw IOException("Refusing to replace a symbolic link")
    }
    val parent = file.parentFile ?: error("Missing parent directory")
    if (runCatching { java.nio.file.Files.isSymbolicLink(parent.toPath()) }.getOrDefault(true)) {
        throw IOException("Refusing to write through a symbolic-link parent")
    }
    if (!parent.exists() && !parent.mkdirs()) error("Cannot create parent directory")
    val bytes = encodeTextStrictly(text, encoding)
    val temp = File.createTempFile("mv_", ".tmp", parent)
    try {
        FileOutputStream(temp).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        if (expectedExistingSha256 != null &&
            (!file.isFile || sha256File(file) != expectedExistingSha256)
        ) throw IOException("Tệp đã thay đổi bên ngoài MemoVault. Nội dung gốc được giữ nguyên; hãy mở lại tệp trước khi lưu.")
        java.nio.file.Files.move(
            temp.toPath(), file.toPath(),
            java.nio.file.StandardCopyOption.ATOMIC_MOVE,
            java.nio.file.StandardCopyOption.REPLACE_EXISTING
        )
    } catch (error: Throwable) {
        temp.delete()
        throw error
    }
}
