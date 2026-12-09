package com.memovault.app

import io.github.rosemoe.sora.widget.CodeEditor

/**
 * Clipboard extraction for Sora uses UTF-16 offsets, matching CharSequence indices.
 * Returns null for a collapsed or invalid range instead of copying an unrelated line.
 */
internal fun extractSelectedEditorText(content: CharSequence, start: Int, end: Int): String? {
    if (start < 0 || end <= start || end > content.length) return null
    return content.subSequence(start, end).toString()
}

/**
 * Commit any active IME composing span before toolbar actions move or replace the cursor.
 * This keeps Vietnamese IME composition available during normal typing.
 */
internal fun finalizeEditorComposition(editor: CodeEditor) {
    if (editor.hasComposingText()) editor.restartInput()
}

internal data class EditorTextToolAvailability(
    val canSelectAll: Boolean,
    val canCopy: Boolean,
    val canPaste: Boolean,
    val canCut: Boolean,
    val canMoveCursor: Boolean
)

internal fun resolveEditorTextToolAvailability(
    hasEditor: Boolean,
    isEditing: Boolean,
    isWritable: Boolean,
    hasSelection: Boolean
): EditorTextToolAvailability {
    val canModifyText = hasEditor && isEditing && isWritable
    return EditorTextToolAvailability(
        canSelectAll = hasEditor,
        canCopy = hasEditor && hasSelection,
        canPaste = canModifyText,
        canCut = canModifyText && hasSelection,
        canMoveCursor = hasEditor
    )
}
