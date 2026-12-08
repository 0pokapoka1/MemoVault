package com.memovault.app

import io.github.rosemoe.sora.text.Content
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Regression tests for the text model used by Sora Editor 0.24.6.
 * These tests exercise the exact CharSequence representation that MemoVault
 * reads from editor.text before saving.
 */
class EditorTextIntegrityTest {

    @Test
    fun loadingAndSerializingPreservesMixedLineEndingsAndUnicode() {
        val source = "Đầu\r\nDòng hai\nEmoji 😀\rDòng bốn\r\nKết thúc"
        val content = Content(source)

        assertEquals(source, content.toString())
    }

    @Test
    fun insertionAtBeginningMiddleAndEndPreservesUntouchedText() {
        val content = Content("alpha\r\nbeta\ngamma")
        content.insert(0, 0, "đầu ")
        content.insert(1, 2, "X")
        content.insert(2, 5, " cuối")

        assertEquals("đầu alpha\r\nbXeta\ngamma cuối", content.toString())
    }

    @Test
    fun deletionAcrossLineBoundaryPreservesRemainingText() {
        val content = Content("alpha\r\nbeta\ngamma")
        content.delete(0, 3, 1, 2)

        assertEquals("alpeta\ngamma", content.toString())
    }

    @Test
    fun repeatedEditsAndSerializationRemainStable() {
        val source = (1..250).joinToString("\r\n") { "Dòng $it — tiếng Việt 😀" }
        val content = Content(source)

        repeat(20) { index ->
            content.insert(index, 0, "X")
            content.insert(index, 1, "Y")
        }

        val expected = buildString {
            val lines = source.split("\r\n").toMutableList()
            repeat(20) { index ->
                lines[index] = "XY" + lines[index]
            }
            append(lines.joinToString("\r\n"))
        }
        assertEquals(expected, content.toString())
        assertEquals(expected, content.toString())
    }
}
