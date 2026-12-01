# MemoVault

MemoVault is an Android-native TXT manager and editor built with Kotlin and Jetpack Compose. It is designed for touch-first use, private local storage, multi-tab reading/editing, and explicit manual saving.

## Implemented foundation

- Portrait-first Android application and launcher icon.
- Private MemoVault storage with nested folders.
- Create TXT files and folders; browse in grid or list view.
- Sort by name, modified time, or size; choose 2, 3, or 4 grid columns.
- Long-press multi-selection with visible selection state.
- Rename, move, copy, cut, paste, and delete for app-managed files/folders.
- Clipboard supports repeated paste for copy and consumes cut items only after successful moves.
- Guards against overwriting, moving folders into themselves, and deleting unsaved open documents.
- Multiple open tabs; default read-only mode with explicit Edit and manual Save.
- Undo/Redo, font family and size controls.
- Per-file color presets and image-derived themes; image is copied into app storage, sampled for its dominant color, and softened behind the text.
- Saved theme presets can be reused.
- Scoped Android Storage Access Framework folder access; browse and search TXT files within the granted tree, read external files in read-only mode, move them into MemoVault, or delete them where provider permissions allow.
- GitHub Actions builds a debug APK on pushes to main.

## Current limitations / next engineering milestones

This is still an evolving implementation, not a finished 1.0 release.

- The current editor uses a regular Compose text field backed by an in-memory String. It is not yet suitable for arbitrarily large TXT files; a chunked/virtualized editor is still required.
- BOM-aware UTF-8 and UTF-16 decoding plus atomic writes are implemented. BOM-less UTF-16 detection and comprehensive LF/CRLF preservation still need validation.
- In-file search now supports first/previous/next result navigation, selection of the matching range, and red underlined match styling. Replace All remains available; whole-library content search is still a separate milestone.
- Save As exports a readable copy through Android's document picker while preserving the selected encoding and BOM; Move Out exports first, then removes the private source only after the export succeeds. The external browser still focuses on TXT files within the tree the user grants; broad filesystem access and provider-specific write support are constrained by Android's Storage Access Framework.
- Drag-and-drop file ordering, bulk operations on external-provider files, and richer saved-theme management remain future work.
+ The editor still holds the complete document in memory. The read-only view now renders lines lazily and can show line numbers plus a right-edge scroll indicator; the editable text field is still a single in-memory field and needs a chunked/virtualized editor, editor-mode line-number gutter, and device performance work.
- Image themes now expose a live crop preview, horizontal/vertical alignment, zoom and adjustable darkening. Text contrast is selected using the estimated brightness after the dark overlay; a full touch-drag crop editor remains future work.
+ The app needs broader automated tests and device-level interaction testing before a release build.

## Build

GitHub Actions uses JDK 17 and Gradle 8.10.2:

\`\`\`bash
gradle :app:assembleDebug
\`\`\`

The debug APK is generated at:

\`\`\`
app/build/outputs/apk/debug/app-debug.apk
\`\`\`

## Storage and privacy

The app stores its own documents and imported theme images in app-private storage. External files are accessed through Android's Storage Access Framework and only within locations explicitly granted by the user. MemoVault does not require an account or network access for its core workflow.

## Product rules

- Saving is explicit; there is no autosave.
- No old-version backup/history system.
- Tabs are not restored after the app is fully closed.
- Unsaved buffers must be protected during file operations.
- External TXT files are read-only until moved into MemoVault.
