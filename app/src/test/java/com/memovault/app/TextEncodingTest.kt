package com.memovault.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import android.app.Activity
import android.view.inputmethod.EditorInfo
import io.github.rosemoe.sora.text.Content
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.nio.charset.Charset
import java.nio.file.Files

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


@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SoraEditorLifecycleTest {
    @Test
    fun undoRedoAndSelectionSurviveEditorRecreationWhenTheSameContentIsRetained() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        // Create the undo action through Sora's actual IME path, then retain the exact Content instance.
        val initialContent = Content("one two")
        val first = MemoVaultCodeEditor(activity)
        first.setText(initialContent, true, null)
        first.setEditable(true)
        val width = 800
        val height = 1200
        first.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(width, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(height, android.view.View.MeasureSpec.EXACTLY)
        )
        first.layout(0, 0, width, height)
        first.setLayoutBusy(false)
        first.setSelection(0, 7)
        val inputConnection = requireNotNull(first.onCreateInputConnection(EditorInfo()))
        assertTrue(inputConnection.commitText(" three", 1))
        assertEquals("one two three", first.text.toString())
        first.setSelectionRegion(0, 4, 0, 7, false)
        first.restoreSelectionAnchor(0, 4)

        val expectedLeft = first.cursor.left()
        val expectedRight = first.cursor.right()
        val expectedAnchor = first.captureSelectionAnchor()
        assertTrue(first.canUndo())
        first.prepareForDetach()
        val firstContent = first.text
        first.release()

        val second = MemoVaultCodeEditor(activity)
        second.setText(firstContent, true, null)
        second.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(width, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(height, android.view.View.MeasureSpec.EXACTLY)
        )
        second.layout(0, 0, width, height)
        second.setSelectionRegion(expectedLeft.line, expectedLeft.column, expectedRight.line, expectedRight.column, false)
        expectedAnchor?.let { second.restoreSelectionAnchor(it.first, it.second) }
        assertSame(firstContent, second.text)
        assertTrue(second.canUndo())
        assertEquals(expectedLeft, second.cursor.left())
        assertEquals(expectedRight, second.cursor.right())
        assertEquals(expectedAnchor, second.captureSelectionAnchor())

        second.undo()
        assertEquals("one two", second.text.toString())
        assertTrue(second.canRedo())
        second.redo()
        assertEquals("one two three", second.text.toString())

        second.prepareForDetach()
        second.release()
        firstContent.release()
        activity.finish()
    }

    @Test
    fun oldInputConnectionCannotMutateDocumentAfterDetach() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val retainedContent = Content("start")
        val first = MemoVaultCodeEditor(activity)
        first.setText(retainedContent, true, null)
        first.setEditable(true)
        first.isEnabled = true
        first.isFocusable = true
        first.isFocusableInTouchMode = true
        activity.setContentView(first)
        first.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(800, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1200, android.view.View.MeasureSpec.EXACTLY)
        )
        first.layout(0, 0, 800, 1200)
        first.setLayoutBusy(false)
        assertTrue(first.isEditable)
        assertTrue(first.isEnabled)
        val inputConnection = first.onCreateInputConnection(EditorInfo())
        assertNotNull(inputConnection)
        assertTrue(inputConnection!!.setComposingText("Tiếng", 1))
        assertTrue(first.hasComposingText())
        val textAtDetach = retainedContent.toString()

        first.prepareForDetach()
        assertFalse(first.isEditable)
        assertFalse(first.hasComposingText())
        assertEquals(textAtDetach, retainedContent.toString())
        assertFalse(inputConnection.commitText("late IME input", 1))
        first.release()

        val second = MemoVaultCodeEditor(activity)
        second.setText(retainedContent, true, null)
        assertEquals(textAtDetach, second.text.toString())
        second.prepareForDetach()
        second.release()
        retainedContent.release()
        activity.finish()
    }
}


class TextEncodingEqualityTest {
    @Test
    fun encodingComparisonIncludesBomBytes() {
        assertTrue(isSameTextEncoding(TextEncoding(Charsets.UTF_8, byteArrayOf()), TextEncoding(Charsets.UTF_8, byteArrayOf())))
        assertFalse(isSameTextEncoding(TextEncoding(Charsets.UTF_8, byteArrayOf()), TextEncoding(Charsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))))
        assertFalse(isSameTextEncoding(TextEncoding(Charsets.UTF_8, byteArrayOf()), TextEncoding(Charset.forName("UTF-16LE"), byteArrayOf())))
    }
}


@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SafeTextWriterTest {
    @Test
    fun savePreservesCrLfAndBomExactly() {
        val root = Files.createTempDirectory("memo-writer-").toFile()
        try {
            val file = File(root, "memo.txt")
            val text = "first\r\nsecond\r\n"
            val encoding = TextEncoding(Charsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            saveTextSafely(file, text, encoding)
            assertArrayEquals(encoding.bom + text.toByteArray(Charsets.UTF_8), file.readBytes())
            assertEquals(text, decodeTextBytes(file.readBytes()).first)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun malformedSurrogateDoesNotReplaceOriginalFile() {
        val root = Files.createTempDirectory("memo-writer-").toFile()
        try {
            val file = File(root, "memo.txt").apply { writeText("original") }
            val original = file.readBytes()
            try {
                saveTextSafely(file, "broken\uD800", TextEncoding(Charsets.UTF_8, byteArrayOf()))
                fail("Expected strict encoding to reject an unpaired surrogate")
            } catch (_: IllegalArgumentException) {
                // Expected: the original file must remain byte-for-byte intact.
            }
            assertArrayEquals(original, file.readBytes())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun saveRefusesToReplaceSymbolicLink() {
        val root = Files.createTempDirectory("memo-writer-").toFile()
        val outside = Files.createTempDirectory("memo-outside-").toFile()
        try {
            val target = File(outside, "target.txt").apply { writeText("original") }
            val link = File(root, "link.txt")
            Files.createSymbolicLink(link.toPath(), target.toPath())
            try {
                saveTextSafely(link, "replacement", TextEncoding(Charsets.UTF_8, byteArrayOf()))
                fail("Expected symbolic-link write to be rejected")
            } catch (_: IOException) {
                // Expected: neither the link nor its target may be changed.
            }
            assertEquals("original", target.readText())
            assertTrue(Files.isSymbolicLink(link.toPath()))
        } finally {
            root.deleteRecursively()
            outside.deleteRecursively()
        }
    }
}


class ExternalFileConflictTest {
    @Test
    fun changedExternalFileIsNeverSilentlyOverwritten() {
        val root = Files.createTempDirectory("memo-conflict-").toFile()
        try {
            val file = File(root, "memo.txt").apply { writeText("original") }
            val originalHash = sha256File(file)
            file.writeText("changed elsewhere")
            try {
                saveTextSafely(
                    file,
                    "memo vault edit",
                    TextEncoding(Charsets.UTF_8, byteArrayOf()),
                    expectedExistingSha256 = originalHash
                )
                fail("Expected external modification conflict")
            } catch (_: IOException) {
                // The externally changed bytes must remain intact.
            }
            assertEquals("changed elsewhere", file.readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun sha256IsStableAcrossByteAndFileHelpers() {
        val root = Files.createTempDirectory("memo-hash-").toFile()
        try {
            val bytes = "Tiếng Việt 😀".toByteArray(Charsets.UTF_8)
            val file = File(root, "memo.txt").apply { writeBytes(bytes) }
            assertEquals(sha256Bytes(bytes), sha256File(file))
        } finally {
            root.deleteRecursively()
        }
    }
}
