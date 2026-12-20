package com.memovault.app

import android.content.ClipboardManager
import io.github.rosemoe.sora.util.ClipDataUtils
import io.github.rosemoe.sora.widget.CodeEditor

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
 * Pastes plain clipboard text through the editor's Content API.
 * Unlike CodeEditor.pasteText(), this does not require an active IME InputConnection.
 */
internal fun pasteClipboardText(editor: CodeEditor, clipboardManager: ClipboardManager): Boolean {
    if (!editor.isEditable) return false
    val clip = clipboardManager.primaryClip ?: return false
    val text = ClipDataUtils.clipDataToString(clip)
    if (text.isEmpty()) return false
    editor.commitText(text, false, false)
    // The insertion happened outside the IME InputConnection. Synchronize the
    // new selection/extracted text so the IME does not keep a stale cursor range.
    editor.notifyIMEExternalCursorChange()
    return true
}
