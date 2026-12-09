package com.memovault.app

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files

/**
 * Copies a stream to a new sibling file and publishes it only after the complete
 * stream has been written and synced. Existing destinations are never overwritten.
 */
internal fun copyStreamToNewFileSafely(target: File, openSource: () -> InputStream): Boolean {
    val parent = target.parentFile ?: return false
    if (!parent.isDirectory || target.exists()) return false
    if (runCatching { Files.isSymbolicLink(target.toPath()) || Files.isSymbolicLink(parent.toPath()) }.getOrDefault(true)) {
        return false
    }

    val temporary = try {
        File.createTempFile(".memovault_tmp_", ".part", parent)
    } catch (_: IOException) {
        return false
    }

    return try {
        openSource().use { input ->
            FileOutputStream(temporary).use { output ->
                val copiedBytes = input.copyTo(output)
                output.fd.sync()
                if (temporary.length() != copiedBytes) throw IOException("Incomplete file copy")
            }
        }
        if (target.exists() || Files.isSymbolicLink(target.toPath())) return false
        Files.move(temporary.toPath(), target.toPath())
        true
    } catch (_: Exception) {
        false
    } finally {
        temporary.delete()
    }
}
