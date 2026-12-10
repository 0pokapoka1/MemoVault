package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ExistingDocumentEditorStateTest {
    @Test
    fun reopeningEditingInternalTabFromBrowserPreservesEditMode() {
        assertEquals(ExistingDocumentEditorState(true, false),
            resolveExistingDocumentEditorState(true, false, false, false, true))
    }

    @Test
    fun reopeningReadOnlyInternalTabKeepsReadMode() {
        assertEquals(ExistingDocumentEditorState(false, false),
            resolveExistingDocumentEditorState(false, false, false, false, true))
    }

    @Test
    fun explicitEditRequestEntersEditModeAndRequestsInputWhenTabWasNotSelected() {
        assertEquals(ExistingDocumentEditorState(true, true),
            resolveExistingDocumentEditorState(false, false, false, true, true))
    }

    @Test
    fun explicitEditRequestDoesNotRestartInputForAlreadySelectedEditingTab() {
        assertEquals(ExistingDocumentEditorState(true, false),
            resolveExistingDocumentEditorState(true, false, true, true, true))
    }

    @Test
    fun pendingExplicitInputRequestSurvivesRepeatedOpenRequest() {
        assertEquals(ExistingDocumentEditorState(true, true),
            resolveExistingDocumentEditorState(true, true, true, false, true))
    }

    @Test
    fun readOnlyExternalDocumentCannotRemainEditableOrRequestInput() {
        assertEquals(ExistingDocumentEditorState(false, false),
            resolveExistingDocumentEditorState(true, true, true, true, false))
    }

    @Test
    fun reopeningWritableExternalEditingTabPreservesEditMode() {
        assertEquals(ExistingDocumentEditorState(true, false),
            resolveExistingDocumentEditorState(true, false, false, false, true))
    }
}
