package com.memovault.app

import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.SelectionMovement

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

/**
 * Delete the selected range or one preceding grapheme, without Sora's optional
 * fast deletion of an entire blank/indented line.
 */
internal fun deletePreviousEditorCharacter(editor: CodeEditor) {
    val props = editor.props
    val previousDeleteEmptyLineFast = props.deleteEmptyLineFast
    val previousDeleteMultiSpaces = props.deleteMultiSpaces
    try {
        props.deleteEmptyLineFast = false
        props.deleteMultiSpaces = 1
        editor.deleteText()
    } finally {
        props.deleteEmptyLineFast = previousDeleteEmptyLineFast
        props.deleteMultiSpaces = previousDeleteMultiSpaces
    }
}

internal data class EditorTextToolAvailability(
    val canCopy: Boolean,
    val canPaste: Boolean,
    val canCut: Boolean,
    val canDelete: Boolean,
    val canMoveCursor: Boolean,
    val canSelect: Boolean
)

internal fun resolveEditorTextToolAvailability(
    hasEditor: Boolean,
    isEditing: Boolean,
    isWritable: Boolean,
    hasSelection: Boolean
): EditorTextToolAvailability {
    val canModifyText = hasEditor && isEditing && isWritable
    return EditorTextToolAvailability(
        canCopy = hasEditor && hasSelection,
        canPaste = canModifyText,
        canCut = canModifyText && hasSelection,
        canDelete = canModifyText,
        canMoveCursor = hasEditor,
        canSelect = canModifyText
    )
}
