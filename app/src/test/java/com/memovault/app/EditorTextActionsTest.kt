package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Test

class EditorTextActionsTest {

    @Test
    fun readModeAllowsCursorMovementButDisablesSelectionPasteAndDelete() {
        val availability = resolveEditorTextToolAvailability(
            hasEditor = true,
            isEditing = false,
            isWritable = false
        )
        assertEquals(true, availability.canMoveCursor)
        assertEquals(false, availability.canSelect)
        assertEquals(false, availability.canPaste)
        assertEquals(false, availability.canDelete)
    }

    @Test
    fun editModeEnablesSelectionPasteAndDeleteWhenWritable() {
        val availability = resolveEditorTextToolAvailability(
            hasEditor = true,
            isEditing = true,
            isWritable = true
        )
        assertEquals(true, availability.canMoveCursor)
        assertEquals(true, availability.canSelect)
        assertEquals(true, availability.canPaste)
        assertEquals(true, availability.canDelete)
    }

    @Test
    fun editModeWithoutWritePermissionDisablesTextMutations() {
        val availability = resolveEditorTextToolAvailability(
            hasEditor = true,
            isEditing = true,
            isWritable = false
        )
        assertEquals(true, availability.canMoveCursor)
        assertEquals(false, availability.canSelect)
        assertEquals(false, availability.canPaste)
        assertEquals(false, availability.canDelete)
    }

    @Test
    fun missingEditorDisablesAllToolbarActions() {
        val availability = resolveEditorTextToolAvailability(
            hasEditor = false,
            isEditing = true,
            isWritable = true
        )
        assertEquals(false, availability.canMoveCursor)
        assertEquals(false, availability.canSelect)
        assertEquals(false, availability.canPaste)
        assertEquals(false, availability.canDelete)
    }
}
