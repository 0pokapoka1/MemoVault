package com.memovault.app

/**
 * The session state for a document that is already open in a tab.
 *
 * A normal reopen must not silently switch an existing editing session to READ.
 * Explicit EDIT requests may enter edit mode and request the IME when needed.
 */
internal data class ExistingDocumentEditorState(
    val isEditing: Boolean,
    val requestInputOnNextEdit: Boolean
)

internal fun resolveExistingDocumentEditorState(
    isEditing: Boolean,
    requestInputOnNextEdit: Boolean,
    isSelected: Boolean,
    editImmediately: Boolean,
    canWrite: Boolean
): ExistingDocumentEditorState {
    if (!canWrite) return ExistingDocumentEditorState(false, false)
    if (!editImmediately) return ExistingDocumentEditorState(isEditing, requestInputOnNextEdit)

    return ExistingDocumentEditorState(
        isEditing = true,
        requestInputOnNextEdit = requestInputOnNextEdit || !isSelected || !isEditing
    )
}


/**
 * Creates a fresh text/indexer/cursor container while preserving Sora's undo history.
 * The old Content object must no longer be used after the editor is released.
 */
internal fun snapshotContentForEditorReuse(source: io.github.rosemoe.sora.text.Content): io.github.rosemoe.sora.text.Content {
    return io.github.rosemoe.sora.text.Content(source.toString()).apply {
        setUndoManager(source.undoManager)
    }
}
