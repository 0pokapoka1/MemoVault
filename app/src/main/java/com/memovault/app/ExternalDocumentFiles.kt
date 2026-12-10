package com.memovault.app

import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

internal fun externalDocumentBackingFile(uri: Uri, cacheDir: File, bytes: ByteArray): File {
    return when (uri.scheme) {
        "file" -> File(uri.path ?: throw IOException("Missing file path")).canonicalFile
        "content" -> {
            if (!cacheDir.exists() && !cacheDir.mkdirs()) throw IOException("Cannot create external document cache")
            val cacheFile = File.createTempFile("memovault_external_", ".txt", cacheDir)
            try {
                FileOutputStream(cacheFile).use { output ->
                    output.write(bytes)
                    output.fd.sync()
                }
                cacheFile
            } catch (error: Throwable) {
                cacheFile.delete()
                throw error
            }
        }
        else -> throw IOException("Unsupported document URI scheme")
    }
}
