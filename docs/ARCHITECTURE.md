# MemoVault architecture notes

These notes describe the current implementation, not a proposed future architecture.

## Application structure

- **UI and interaction:** a Jetpack Compose application, with the main application and browser/editor flows currently coordinated in `MainActivity.kt`.
- **Document editing:** the Sora editor is hosted by the Compose screen. Each open document keeps its own text, encoding, saved state, selection/scroll state, and editor-related state while the app process remains alive.
- **Calculator:** a Compose dialog uses a small recursive-descent expression parser; the four most recent results are held in dialog state only and are not persisted.
- **Storage:** MemoVault's private app-managed filesystem for its own folders and memos; direct device-filesystem access for the supported external TXT area.
- **Preferences and metadata:** SharedPreferences stores app/editor settings, themes, custom icons, pinned items, and device-browser preferences.

## Current storage boundaries

1. **Internal MemoVault storage** is app-private and remains available without external-storage permission.
2. **Device storage browsing** requires the optional Android `MANAGE_EXTERNAL_STORAGE` permission.
3. The MemoVault device browser deliberately permits navigation and file operations only under shared-storage `Documents` and `Download`. It does not expose arbitrary shared-storage folders.
4. Device search recursively searches the current allowed folder; at the device-storage root it searches the supported `Documents` and `Download` roots. External file results are limited to TXT files. Folder results are navigation entries.
5. `.recycle` is excluded from device-storage browsing and recursive search. Existing device-storage folders are navigation-only; creating new folders is supported, but the UI does not offer folder rename, copy, move, or delete actions. Android's own restrictions on `Android/data` and `Android/obb` still apply.
6. Device storage uses direct filesystem paths under `MANAGE_EXTERNAL_STORAGE`. There is no SAF folder picker, `DocumentFile` wrapper, persisted tree URI handling, or active tree-URI preference state. Any legacy grants/preferences from an older installation are not used by the current implementation.
7. URI stream helpers still support both `file://` and `content://` for individual external document intents and provider-backed saves. This does not add SAF folder-tree browsing.

Do not widen these storage boundaries or remove legacy cleanup without a separately scoped design and migration review.

## Non-negotiable behavior

1. Saving is always explicit and user-triggered.
2. No automatic draft persistence and no old-version backup system.
3. A tab owns its unsaved text, selection/caret, scroll anchor, and undo/redo history while the app process is alive.
4. Switching tabs must not reset another tab's view/editor state.
5. Closing a dirty tab requires an explicit decision.
6. File rename must not silently save editor contents.
7. File operations must not discard unsaved editor buffers.
8. Text encoding and line-ending conversions must never happen silently.
9. Copy, move, rename, and delete must preserve or deliberately clean associated theme, icon, and pinned metadata.
10. Failed reads or writes must not be reported as successful operations.

## Large text files

The current editor uses the Sora editor and an in-memory document buffer. Very large TXT files still require dedicated performance and memory testing. Do not describe the current implementation as virtualized or large-file-ready without evidence.

## Testing priorities

- Vietnamese text and Unicode edge cases.
- UTF-8/UTF-16 and BOM detection.
- LF and CRLF preservation.
- Large files and low-memory behavior.
- Switching tabs with unsaved changes and non-zero scroll/caret positions.
- Rename collisions and interrupted writes.
- Multi-file operations and copy/move target validation.
- Device permission grant/revocation and safe behavior when permission is unavailable.
- Recursive search boundaries, including `.recycle` exclusion and the Documents/Download scope.
