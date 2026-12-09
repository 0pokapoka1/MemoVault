package com.memovault.app

import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeFileOperationsTest {
    @Test
    fun publishesOnlyCompleteByteExactCopy() {
        val root = Files.createTempDirectory("memo-copy-").toFile()
        try {
            val target = File(root, "memo.txt")
            val bytes = byteArrayOf(0, 1, 2, 10, 13, 0xFF.toByte())
            assertTrue(copyStreamToNewFileSafely(target) { ByteArrayInputStream(bytes) })
            assertArrayEquals(bytes, target.readBytes())
            assertEquals(1, root.listFiles()?.size)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun neverOverwritesAnExistingDestination() {
        val root = Files.createTempDirectory("memo-copy-").toFile()
        try {
            val target = File(root, "memo.txt").apply { writeText("original") }
            assertFalse(copyStreamToNewFileSafely(target) { ByteArrayInputStream("replacement".toByteArray()) })
            assertEquals("original", target.readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun removesPartialTemporaryFileWhenSourceReadFails() {
        val root = Files.createTempDirectory("memo-copy-").toFile()
        try {
            val target = File(root, "memo.txt")
            val brokenSource = object : InputStream() {
                private var position = 0
                override fun read(): Int {
                    if (position < 3) return position++
                    throw IOException("simulated source failure")
                }
            }
            assertFalse(copyStreamToNewFileSafely(target) { brokenSource })
            assertFalse(target.exists())
            assertEquals(0, root.listFiles()?.size)
        } finally {
            root.deleteRecursively()
        }
    }
}
