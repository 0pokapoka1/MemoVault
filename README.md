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
- Device storage access uses Android's optional `MANAGE_EXTERNAL_STORAGE` permission. MemoVault's device browser is deliberately scoped to `Documents` and `Download`; it does not browse the entire shared-storage tree. Search recursively checks the current allowed folder, or both supported roots when at the device-storage root. File results are TXT-only; folder results support navigation. Android restrictions on other apps' private `Android/data` and `Android/obb` directories remain in force.
- GitHub Actions runs unit tests and builds an APK for pull requests targeting `main`, pushes to `main`, and manual workflow dispatches. When release-signing secrets are configured it builds and uploads a signed release APK; otherwise it builds and uploads a debug APK.

## Current limitations / next engineering milestones

This is still an evolving implementation, not a finished 1.0 release.

- The editor uses the Sora code editor with an in-memory document buffer. Very large TXT files still need dedicated performance testing.
- BOM-aware UTF-8 and UTF-16 decoding plus atomic writes are implemented. BOM-less UTF-16 detection and comprehensive LF/CRLF preservation still need validation.
- In-file search/count and Replace All are implemented; previous/next result navigation and whole-library content search are not yet complete.
- The external browser is intentionally limited to TXT files and folder navigation; it is not a general-purpose external file manager. SAF providers may expose different read/write capabilities.
- Drag-and-drop file ordering, bulk operations on external-provider files, and richer saved-theme management remain future work.
- The app needs broader automated tests and device-level interaction testing before a release build.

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

The app stores its own documents and imported theme images in app-private storage. Device storage browsing requires the optional `MANAGE_EXTERNAL_STORAGE` permission. If permission is not granted, the device browser remains unavailable; there is no SAF folder-picker fallback in the current implementation. When permission is granted, the browser and its search are restricted by MemoVault to `Documents` and `Download`, not arbitrary shared-storage folders or other apps' private `Android/data` and `Android/obb` areas. Private app storage remains available without a storage permission. MemoVault does not require an account or network access for its core workflow.

## Product rules

- Saving is explicit; there is no autosave.
- No old-version backup/history system.
- Tabs are not restored after the app is fully closed.
- Unsaved buffers must be protected during file operations.
- External TXT editing and saving depend on the read/write permission granted by Android or the SAF provider; export creates a separate TXT copy without leaving the MemoVault interface.
