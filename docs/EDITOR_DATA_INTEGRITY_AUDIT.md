# MemoVault — Editor and Data Integrity Audit

**Branch:** `audit/editor-data-integrity`  
**Scope:** editor state, text decoding/encoding, internal saves, external TXT saves, Save As, tabs, and regression coverage.  
**Rule:** source inspection is not a device-test pass. Findings below distinguish verified implementation from unresolved risks.

## 1. Current verified protections

### Internal text decoding
- UTF-8, UTF-8 BOM, UTF-16 LE BOM, and UTF-16 BE BOM are recognized.
- BOM-less files default to UTF-8.
- Decoding now uses a strict `CharsetDecoder` with malformed and unmappable input set to `REPORT`. Invalid byte sequences are rejected with an explicit error instead of being silently replaced.
- Encoding output is separated into a deterministic byte-generation function so exact byte round-trip tests can be written.

### Internal file save
- `saveTextSafely` writes to a temporary sibling file, flushes and syncs the file descriptor, then replaces the destination with `Os.rename`. A write/rename exception removes the temporary file and leaves the original destination untouched up to the rename step.
- Each open document has its own `saveMutex`.
- The save snapshot is taken only after acquiring that mutex, avoiding queued save requests writing an older pre-lock snapshot after a newer one.
- The editor content, save revision, and encoding are checked after I/O. The document is marked saved only if no content/revision/encoding change occurred during the save.
- Toolbar save, editor-menu save, and save-before-close all use the same save function.
- A save that finishes while newer edits are made remains marked unsaved and reports that another save is required.

### Editor state tracking
- Sora `ContentChangeEvent` increments both editor and save revisions for content changes other than `ACTION_SET_NEW_TEXT`.
- Undo/redo update the document's cached text and compare it with the last saved snapshot to determine the dirty state.
- `AndroidView.onRelease` copies the final editor text and scroll position back to the document state before releasing the editor.
- Tab close and exit paths check the unsaved state and require an explicit save/discard/stay decision.

## 2. Unresolved data-integrity risks

### High priority: content-provider writes are not atomic
- For `content://` documents, `writeContentUriSafely` opens the destination using `openOutputStream(uri, "wt")`, which may truncate the original before all new bytes have been written.
- A provider or process failure during the write can leave the external document incomplete. The current code reports failure and keeps the editor buffer/cache, but it does not have a durable backup-and-recovery journal for the original provider document.
- Android's generic `ContentResolver` output-stream API does not guarantee atomic replacement. This must be addressed with an explicit recovery design and provider-capability checks; it must not be described as atomic.

### Medium priority: Save As publication
- Internal Save As currently uses a direct file copy to the final destination. A process or storage failure during copy may leave a partial destination file.
- Device-storage Save As creates the final file and copies into it, deleting it on a caught exception. A process interruption or failed cleanup can still leave an incomplete destination.
- These paths need staged writes and safe publication, with explicit no-overwrite behavior and tests for destination conflicts and interrupted writes.

### Medium priority: external-document working copy
- External documents are loaded into a cache file named from `uri.hashCode()`. The in-memory document state is authoritative while editing, but the cache filename is not a collision-proof persistent identity.
- `pendingExternalOpen` is a single URI state rather than a set/request token per URI. Rapid overlapping opens of different external documents need concurrency review.
- The cache copy should be treated as a working snapshot, not as proof that the external provider has been saved.

## 3. Regression gaps

The current automated tests cover browser helpers, metadata/path safety, calculator parsing, and text encoding. Additional tests are needed for:
- Multiple save requests queued while edits continue.
- An edit occurring during disk I/O; saved state must remain dirty.
- A failed internal write/rename; original bytes must remain unchanged.
- Repeated saves of identical content.
- Save-before-close when a newer edit occurs during save.
- Save As to internal and device storage, including name conflicts and interrupted copy.
- Content-provider write failure, read-back mismatch, and recovery behavior.
- Concurrent opens of distinct external URIs.
- Editor lifecycle: tab switch, Read/Edit transition, activity recreation, and editor release with unsaved text.
- Undo/redo after save, then further edits and another save.
- LF/CRLF mixed line endings and Unicode supplementary characters through open/edit/save/reopen.

## 4. CI baseline for this audit branch

The dedicated regression workflow was added at `.github/workflows/editor-integrity.yml`.

Run `48091944838` on commit `78000db61aa7b5f2f8ddccca4ed5987681aa1ed2` completed successfully:
- `:app:testDebugUnitTest`: passed.
- `:app:lintDebug`: passed.
- `:app:assembleDebug`: passed.
- Debug APK artifact uploaded as `MemoVault-editor-integrity-debug`.
- Test and lint reports uploaded as `MemoVault-editor-integrity-reports`.

The build emitted a Gradle 8.11.1 deprecation warning (future Kotlin Gradle Plugin releases will require at least Gradle 8.14.4). This is not a build failure and should be handled separately from editor/data-integrity changes.

## 5. Verification boundary

- CI confirms the current source compiles, unit tests pass, lint passes, and a debug APK is produced.
- CI does not prove keyboard, IME, cursor, selection, clipboard, Sora editor behavior, or real storage-provider behavior on the user's Android device.
- Physical-device regression remains a separate consolidated verification gate.
- Do not mark unresolved risks above as fixed until the implementation and corresponding tests have passed.
