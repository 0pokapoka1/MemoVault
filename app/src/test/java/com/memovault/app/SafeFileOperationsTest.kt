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


class SafeMoveWithoutOverwriteTest {
    @Test
    fun existingDestinationIsNeverReplaced() {
        val root = Files.createTempDirectory("memo-move-").toFile()
        try {
            val source = File(root, "source.txt").apply { writeText("source") }
            val target = File(root, "target.txt").apply { writeText("target") }
            assertFalse(movePathWithoutReplacing(source, target))
            assertEquals("source", source.readText())
            assertEquals("target", target.readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun sameFilesystemMovePreservesFileBytesAndRemovesSource() {
        val root = Files.createTempDirectory("memo-move-").toFile()
        try {
            val source = File(root, "source.txt").apply { writeBytes(byteArrayOf(0, 1, 2, 0xFF.toByte())) }
            val target = File(root, "target.txt")
            val expected = source.readBytes()
            assertTrue(movePathWithoutReplacing(source, target))
            assertFalse(source.exists())
            assertArrayEquals(expected, target.readBytes())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun directoryMovePreservesNestedFiles() {
        val root = Files.createTempDirectory("memo-move-").toFile()
        try {
            val source = File(root, "source").apply { mkdir() }
            File(source, "nested").mkdir()
            File(source, "nested/memo.txt").writeText("memo")
            val target = File(root, "target")
            assertTrue(movePathWithoutReplacing(source, target))
            assertFalse(source.exists())
            assertEquals("memo", File(target, "nested/memo.txt").readText())
        } finally {
            root.deleteRecursively()
        }
    }
}
