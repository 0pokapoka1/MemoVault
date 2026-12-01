# MemoVault architecture notes

## Application layers

- **UI:** Jetpack Compose screens and touch interactions.
- **Domain:** file operations, document sessions, search use cases.
- **Data:** app-private filesystem plus Storage Access Framework document access.
- **Editor engine:** isolated from UI so large-document handling and edit history can evolve without rewriting screens.

## Non-negotiable behavior

1. Saving is always explicit and user-triggered.
2. No automatic draft persistence and no old-version backup system.
3. A tab owns its own unsaved text, selection/caret, scroll anchor, and undo/redo history while the app process is alive.
4. Switching tabs must not reset another tab's view/editor state.
5. Closing a dirty tab requires an explicit decision.
6. File rename must not silently save editor contents.
7. File operations must not discard unsaved editor buffers.
8. Text encoding and line-ending conversions must never happen silently.

## Large text files

A regular Compose text field backed by one giant String is not an acceptable final architecture for very large documents. The production editor milestone must evaluate a chunked/virtualized text model, bounded memory use, incremental search, and edit-history storage. The current UI shell is only a bootstrap implementation and must not be represented as large-file-ready.

## Storage

The initial prototype uses app-private storage under `filesDir/MemoVault/Notes`. External files will be handled with Storage Access Framework URIs and persisted URI permissions where available. Never request broad storage access when a scoped picker is sufficient.

## Testing priorities

- Vietnamese text and Unicode edge cases.
- UTF-8/UTF-16 and BOM detection.
- LF and CRLF preservation.
- Large files and low-memory behavior.
- Switching tabs with unsaved changes and non-zero scroll/caret positions.
- Rename collisions and interrupted writes.
- Multi-file operations and drag/drop target validation.
