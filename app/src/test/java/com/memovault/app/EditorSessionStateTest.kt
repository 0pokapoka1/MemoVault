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


class EditorSelectionSnapshotTest {
    @Test
    fun eachSelectionChangeReplacesThePreviousTabSnapshot() {
        val first = createEditorSelectionSnapshot(2, 4, 2, 4, 2 to 4)
        val second = createEditorSelectionSnapshot(18, 7, 18, 7, 18 to 7)

        assertEquals(2, first.leftLine)
        assertEquals(4, first.leftColumn)
        assertEquals(18, second.leftLine)
        assertEquals(7, second.leftColumn)
        assertEquals(18, second.anchorLine)
        assertEquals(7, second.anchorColumn)
    }

    @Test
    fun clearingSelectionAnchorDoesNotRetainThePreviousAnchor() {
        val snapshot = createEditorSelectionSnapshot(5, 3, 5, 3, null)

        assertEquals(5, snapshot.leftLine)
        assertEquals(3, snapshot.leftColumn)
        assertEquals(null, snapshot.anchorLine)
        assertEquals(null, snapshot.anchorColumn)
    }

    @Test
    fun selectionEndpointsAreStoredIndependently() {
        val snapshot = createEditorSelectionSnapshot(3, 2, 8, 6, 3 to 2)

        assertEquals(3, snapshot.leftLine)
        assertEquals(2, snapshot.leftColumn)
        assertEquals(8, snapshot.rightLine)
        assertEquals(6, snapshot.rightColumn)
    }
}
