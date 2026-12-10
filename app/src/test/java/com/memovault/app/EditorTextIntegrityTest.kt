package com.memovault.app

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.inputmethod.EditorInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EditorTextIntegrityTest {
    private fun createEditor(): Pair<Activity, MemoVaultCodeEditor> {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val editor = MemoVaultCodeEditor(activity)
        editor.setText("HEADER\nalpha beta gamma\nFOOTER")
        editor.setEditable(true)
        editor.isEnabled = true
        editor.isFocusable = true
        editor.isFocusableInTouchMode = true
        activity.setContentView(editor)
        editor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(800, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1200, android.view.View.MeasureSpec.EXACTLY)
        )
        editor.layout(0, 0, 800, 1200)
        editor.setLayoutBusy(false)
        return activity to editor
    }

    @Test
    fun insertCutAndDeleteOnlyChangeTheIntendedRange() {
        val (activity, editor) = createEditor()

        editor.setSelection(1, 6)
        editor.commitText("X", false, false)
        assertEquals("HEADER\nalpha Xbeta gamma\nFOOTER", editor.text.toString())

        editor.setSelectionRegion(1, 7, 1, 8, false)
        editor.cutText()
        assertEquals("HEADER\nalpha Xeta gamma\nFOOTER", editor.text.toString())

        editor.setSelection(1, 7)
        editor.deleteText()
        assertEquals("HEADER\nalpha eta gamma\nFOOTER", editor.text.toString())
        assertEquals("HEADER", editor.text.getLineString(0))
        assertEquals("FOOTER", editor.text.getLineString(2))
        assertTrue(editor.canUndo())

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }


    @Test
    fun footerStylePasteWorksWithoutAnImeInputConnectionAndPreservesUnicode() {
        val (activity, editor) = createEditor()
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("empty", ""))
        assertFalse(pasteClipboardText(editor, clipboard))
        clipboard.setPrimaryClip(ClipData.newPlainText("paste", "P🙂"))

        editor.setSelection(1, 6)
        assertTrue(pasteClipboardText(editor, clipboard))
        assertEquals("HEADER\nalpha P🙂beta gamma\nFOOTER", editor.text.toString())

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }

    @Test
    fun imeCompositionUpdatesReplaceTheComposingRangeInsteadOfAppendingDuplicates() {
        val (activity, editor) = createEditor()
        editor.setSelection(1, 6)
        val connection = editor.onCreateInputConnection(EditorInfo())
        assertTrue(connection != null)

        assertTrue(connection!!.setComposingText("Tie", 1))
        assertTrue(connection.setComposingText("Tiếng", 1))
        assertTrue(connection.commitText("Tiếng", 1))
        assertEquals("HEADER\nalpha Tiếngbeta gamma\nFOOTER", editor.text.toString())

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }

    @Test
    fun imeDeleteSurroundingTextOnlyRemovesTheRequestedAdjacentCharacters() {
        val (activity, editor) = createEditor()
        editor.setSelection(1, 6)
        val connection = editor.onCreateInputConnection(EditorInfo())
        assertTrue(connection != null)

        assertTrue(connection!!.deleteSurroundingText(1, 1))
        assertEquals("HEADER\nalphaeta gamma\nFOOTER", editor.text.toString())
        assertEquals("HEADER", editor.text.getLineString(0))
        assertEquals("FOOTER", editor.text.getLineString(2))

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }

    // Reproduce an IME resending its shortened composing word after backspace.
    @Test
    fun imeBackspaceDuringCompositionKeepsTheComposingRangeAligned() {
        val (activity, editor) = createEditor()
        // Start with an empty insertion point: setComposingText inserts the
        // composing word here; it does not implicitly select the next word.
        editor.setText("HEADER\nalpha beta \nFOOTER")
        editor.setSelection(1, 11)
        val connection = editor.onCreateInputConnection(EditorInfo())
        assertTrue(connection != null)

        assertTrue(connection!!.setComposingText("gamma", 1))
        assertEquals("HEADER\nalpha beta gamma\nFOOTER", editor.text.toString())

        assertTrue(connection.deleteSurroundingText(1, 0))
        assertEquals("HEADER\nalpha beta gamm\nFOOTER", editor.text.toString())

        assertTrue(connection.setComposingText("gamm", 1))
        assertEquals("HEADER\nalpha beta gamm\nFOOTER", editor.text.toString())

        assertTrue(connection.commitText("gamm", 1))
        assertEquals("HEADER\nalpha beta gamm\nFOOTER", editor.text.toString())

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }

    @Test
    fun movingCursorAwayFromImeCompositionResetsTheOldComposingRange() {
        val (activity, editor) = createEditor()
        editor.setText("HEADER\nalpha beta \nFOOTER")
        editor.setSelection(1, 11)
        val connection = editor.onCreateInputConnection(EditorInfo())
        assertTrue(connection != null)

        assertTrue(connection!!.setComposingText("gamma", 1))
        assertEquals("HEADER\nalpha beta gamma\nFOOTER", editor.text.toString())
        assertTrue(editor.hasComposingText())

        // Simulate the user tapping into an earlier part of the sentence.
        editor.setSelection(1, 6)
        shadowOf(android.os.Looper.getMainLooper()).idle()
        assertFalse(editor.hasComposingText())

        assertTrue(connection.deleteSurroundingText(1, 0))
        assertEquals("HEADER\nalphabeta gamma\nFOOTER", editor.text.toString())

        assertTrue(connection.setComposingText("X", 1))
        assertEquals("HEADER\nalphaXbeta gamma\nFOOTER", editor.text.toString())

        editor.prepareForDetach()
        editor.release()
        activity.finish()
    }
}
