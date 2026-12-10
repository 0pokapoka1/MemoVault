package com.memovault.app

import android.net.Uri
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExternalDocumentFilesTest {
    @Test
    fun fileUriUsesTheOriginalDeviceFileWithoutCreatingACopy() {
        val root = Files.createTempDirectory("memo-uri-").toFile()
        try {
            val original = File(root, "memo.txt").apply { writeText("original") }
            val result = externalDocumentBackingFile(Uri.fromFile(original), File(root, "cache"), "ignored".toByteArray())
            assertEquals(original.canonicalFile, result)
            assertEquals("original", original.readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun contentUriGetsAnIsolatedTemporaryBackingFile() {
        val root = Files.createTempDirectory("memo-uri-").toFile()
        try {
            val cache = File(root, "cache")
            val uri = Uri.parse("content://provider/document/123")
            val first = externalDocumentBackingFile(uri, cache, "first".toByteArray())
            val second = externalDocumentBackingFile(uri, cache, "second".toByteArray())
            assertTrue(first.parentFile == cache)
            assertNotEquals(first, second)
            assertEquals("first", first.readText())
            assertEquals("second", second.readText())
        } finally {
            root.deleteRecursively()
        }
    }
}
