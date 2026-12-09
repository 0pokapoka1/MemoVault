package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EditorTextActionsTest {

    @Test
    fun selectedTextPreservesVietnameseEmojiAndLineBreaks() {
        val content = "Đầu dòng\nTiếng Việt 😊\nCuối dòng"
        val start = content.indexOf("Tiếng")
        val end = content.indexOf("\nCuối")
        assertEquals("Tiếng Việt 😊", extractSelectedEditorText(content, start, end))
    }

    @Test
    fun selectedTextPreservesCrLfExactly() {
        val content = "A\r\nB\r\nC"
        assertEquals("A\r\nB", extractSelectedEditorText(content, 0, 4))
    }

    @Test
    fun collapsedOrInvalidSelectionDoesNotCopyText() {
        val content = "MemoVault"
        assertNull(extractSelectedEditorText(content, 3, 3))
        assertNull(extractSelectedEditorText(content, -1, 3))
        assertNull(extractSelectedEditorText(content, 2, content.length + 1))
        assertNull(extractSelectedEditorText(content, 5, 2))
    }

    @Test
    fun readOnlyEditorAllowsCursorMovementButDisablesSelectionAndEditingActions() {
        assertEquals(
            EditorTextToolAvailability(
                canCopy = true,
                canPaste = false,
                canCut = false,
                canDelete = false,
                canMoveCursor = true,
                canSelect = false
            ),
            resolveEditorTextToolAvailability(
                hasEditor = true,
                isEditing = false,
                isWritable = false,
                hasSelection = true
            )
        )
    }

    @Test
    fun readOnlyEditorAllowsCursorMovementWithoutSelection() {
        val availability = resolveEditorTextToolAvailability(
            hasEditor = true,
            isEditing = false,
            isWritable = false,
            hasSelection = false
        )
        assertEquals(true, availability.canMoveCursor)
        assertEquals(false, availability.canPaste)
        assertEquals(false, availability.canDelete)
        assertEquals(false, availability.canSelect)
    }

    @Test
    fun editableWritableEditorAllowsAllActionsWhenSelectionExists() {
        assertEquals(
            EditorTextToolAvailability(canCopy = true, canPaste = true, canCut = true, canDelete = true, canMoveCursor = true, canSelect = true),
            resolveEditorTextToolAvailability(
                hasEditor = true,
                isEditing = true,
                isWritable = true,
                hasSelection = true
            )
        )
    }

    @Test
    fun editableWritableEditorWithoutSelectionCanDeleteAndPasteButNotCopyOrCut() {
        assertEquals(
            EditorTextToolAvailability(
                canCopy = false,
                canPaste = true,
                canCut = false,
                canDelete = true,
                canMoveCursor = true,
                canSelect = true
            ),
            resolveEditorTextToolAvailability(
                hasEditor = true,
                isEditing = true,
                isWritable = true,
                hasSelection = false
            )
        )
    }

    @Test
    fun editableEditorWithoutWritePermissionCannotModifyText() {
        assertEquals(
            EditorTextToolAvailability(canCopy = false, canPaste = false, canCut = false, canDelete = false, canMoveCursor = true, canSelect = false),
            resolveEditorTextToolAvailability(
                hasEditor = true,
                isEditing = true,
                isWritable = false,
                hasSelection = false
            )
        )
    }

    @Test
    fun missingEditorDisablesEveryAction() {
        assertEquals(
            EditorTextToolAvailability(canCopy = false, canPaste = false, canCut = false, canDelete = false, canMoveCursor = false, canSelect = false),
            resolveEditorTextToolAvailability(
                hasEditor = false,
                isEditing = true,
                isWritable = true,
                hasSelection = true
            )
        )
    }
}
