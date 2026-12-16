# MemoVault — Regression Test Plan

**Purpose:** preserve every approved behavior across updates. This register is not a claim that every item has passed.

**Baseline source:** PR #2, branch `audit/theme-system-unified`, updated by the maintenance commits listed in the PR history.
**Execution status:** automated unit tests run in CI; physical-device scenarios remain **pending** until tested on the Android device. A successful APK build is not a UI/device-test pass.

## Status definitions

- **Automated — pass:** covered by an automated test that passed in the latest CI run.
- **Device — pending:** requires interaction on a real Android device.
- **Regression fix included — pending device verification:** code correction is included but still requires confirmation on-device.
- **Not applicable:** intentionally excluded from MemoVault's scope.

## Regression root-cause record

The PR base commit `b5adfb37e34a153e5396cdd709d7eecf6d02c45f` used Android `windowSoftInputMode="adjustResize"`. The regression branch changed this to `adjustNothing`. That disables the window-resize behavior the editor screen previously relied on: the bottom toolbar is anchored to the bottom of the content Box, so it followed the resized window without its own IME padding. The editor also previously used the modifier order `.fillMaxSize().imePadding().padding(...)`.

This update restores the original `adjustResize` manifest setting, original editor modifier order, and original bottom-toolbar anchoring. It removes the later compensating toolbar `imePadding()`, `adjustToSelectionOnResize` override, and `ensureSelectionVisible()` call. This is a restoration of the previously working mechanism, not a new keyboard implementation.

The 2-column tile layout is restored to the agreed icon-left/name-right design. Automatic random memo-icon assignment is removed while the manual icon picker remains. Global defaults are now configurable in General Settings: seven approved single-color TXT/Memo designs (initially NotebookPen) and four approved single-color folder designs (initially Folder). Manually selected memo icons are preserved when defaults change. The photo layer retains its pre-IME content height independently of the editor viewport; the editor and bottom toolbar continue to use the restored Android `adjustResize` mechanism.

## A. Editor, keyboard, cursor, and tabs

| ID | Check | Status |
|---|---|---|
| ED-01 | Open an internal memo in read mode; content, line breaks, and Vietnamese characters render correctly. | Device — pending |
| ED-02 | Enter edit mode; type at the beginning, middle, and end; save; reopen and verify exact text. | Device — pending |
| ED-03 | Open the keyboard: encoding/status + Close/Edit/Save toolbar sits immediately above the keyboard through the original Android window-resize behavior. | Restored known-good implementation — device pending |
| ED-04 | With keyboard open, type enough lines to move the caret near the bottom; the original Sora editor viewport follows the resized window and keeps the caret visible. | Restored known-good implementation — device pending |
| ED-05 | Move caret by tapping earlier text and selecting text; verify no caret/selection is hidden by keyboard. | Device — pending |
| ED-06 | Paste a long multi-line block while keyboard is open; insertion point remains visible. | Device — pending |
| ED-07 | Show/hide keyboard repeatedly; no viewport jump, lost cursor, or clipped final line. | Device — pending |
| ED-08 | Switch between open memo tabs and return; text, cursor/selection, and scroll position are restored. | Device — pending |
| ED-09 | Switch Read/Edit repeatedly; text is not duplicated, lost, or reverted. | Device — pending |
| ED-10 | Undo/Redo, search, replace, and replace-all still work after tab or mode changes. | Device — pending |
| ED-11 | Save/close/reopen; saved and unsaved-change states remain correct. | Device — pending |
| ED-12 | Verify the activity uses `adjustResize`, the editor modifier order matches the known-good baseline, and no extra IME padding or manual caret-scroll workaround is present. | Source audit — restored; device — pending |

| ED-13 | Open the editor footer and verify the approved controls are present in order: cursor-left, cursor-right, Paste, Edit/Save as appropriate, and the file-options menu. No floating toolbar or drag handle is shown. | Restored Build #656 footer — device pending |
| ED-14 | In READ and EDIT modes, tap < and > repeatedly at the beginning, middle, end, and across line breaks. Verify caret movement is stable and does not unexpectedly change text. | Original Sora cursor movement retained — device pending |
| ED-15 | Select text with normal Sora gestures, then use < and > to adjust the selection/caret in both directions. Verify selection anchor behavior and no accidental drag gesture. | Device — pending |
| ED-16 | Paste plain text and multi-line Vietnamese/emoji text with the keyboard visible and hidden; replace a selection; verify exact inserted content, cursor position, saved state, and Undo. | Paste action retained — device pending |
| ED-17 | Save, close, and reopen a memo after typing, pasting, and moving the caret. Verify no text loss, duplication, or unexpected selection. | Device — pending |
| ED-18 | Verify Sora's implicit composing underline is hidden while IME composition and normal text input continue to work. | Transparent composing underline fix retained — device pending |
| ED-19 | Scroll to a distinctive paragraph, switch READ → EDIT with both a valid caret and no explicit caret placement, then switch EDIT → READ. Verify the same text lines remain at the same viewport position, no automatic caret jump occurs, and the keyboard stays hidden until the editor is deliberately tapped. Explicit create/open-in-edit flows must still request the keyboard. | Viewport-preserving mode transition — device pending |

## B. Memo creation, identity, icons, and layout

| ID | Check | Status |
|---|---|---|
| FI-01 | Create a memo; it opens directly in edit mode and receives no automatically assigned random icon. | Random assignment removed — device pending |
| FI-02 | Manually selected memo icon appears in 2-, 3-, and 4-column grids; newly created memos do not receive random icons. | Manual picker retained; random assignment removed — pending device verification |
| FI-03 | Manually selected icon on an external TXT appears in 2-, 3-, and 4-column grids. | Manual picker retained — pending device verification |
| FI-04 | Custom emoji persists after closing/reopening the app and switching grid/list views. | Device — pending |
| FI-05 | “Use default icon” clears only that memo's custom emoji. | Device — pending |
| FI-06 | Folder default icon starts at Folder and can be changed only among Folder, FolderOpen, FolderCheck, and FolderHeart. | New setting and renderer — CI/device verification pending |
| FI-07 | Memo filename uses its memo-theme foreground; folder name retains the folder-label color. | Regression fix included — pending device verification |
| FI-08 | 2-column tiles keep the agreed icon-left/name-right layout; 3- and 4-column layouts keep their approved arrangement; tile heights remain 48/72/96 dp. | Restored 2-column layout — device pending |
| FI-09 | Pin/unpin, pinned-first sorting, rename, copy, and move preserve memo identity, theme, custom icon, and pin state within and across storage locations. | Source fix included — device pending |
| FI-10 | Emoji picker source list contains no duplicate entries. | Automated — pass; device — pending |
| FI-11 | General settings show exactly 7 approved TXT/Memo icon designs and 4 approved folder icon designs; defaults are NotebookPen and Folder. | Automated option-list tests — CI pending; device — pending |
| FI-12 | Changing a default icon updates internal/external TXT and folder entries that use defaults; manually chosen memo icons remain unchanged. | Implementation included — CI/device verification pending |

## C. Memo themes, app themes, and photo backgrounds

| ID | Check | Status |
|---|---|---|
| TH-01 | App theme presets and custom color selection apply consistently to app chrome and file browsing. | Device — pending |
| TH-02 | Dark mode also makes the memo reading/editor surface dark and keeps text readable. | Device — pending |
| TH-03 | Built-in memo themes retain their approved colors and contrast. | Device — pending |
| TH-04 | Custom memo theme dark/light colors apply to the intended elements and persist after reopen. | Device — pending |
| TH-05 | Photo theme opens the image picker at the expected image list and selected image is retained. | Device — pending |
| TH-06 | Photo background retains its original full content height while the keyboard is open; editor viewport and bottom toolbar continue using the original adjustResize behavior. | Source fix separates photo-layer height from IME-resized editor viewport — device pending |
| TH-07 | Photo brightness and blur controls visibly change the background and retain selected values. | Device — pending |
| TH-08 | Text remains readable over bright/dark photos and after brightness/blur changes. | Device — pending |
| TH-09 | App theme palette contains only the 20 approved colors; removed legacy choices normalize to a retained color and custom HEX remains available. | Automated — pass in CI #505 |
| TH-10 | Per-file theme picker retains exactly 18 approved presets; previously saved legacy preset names remain readable and selectable. | Automated — pass in CI #505 |

## D. Internal storage and external TXT storage

| ID | Check | Status |
|---|---|---|
| ST-01 | Internal app-managed folders and memos can be browsed, opened, created, renamed, moved, and deleted as permitted. | Device — pending |
| ST-02 | With all-files access granted, the device browser opens the shared-storage root but permits navigation and file operations only inside Documents and Download. Permission survives app restart; when permission is unavailable or revoked, the device browser remains unavailable and the app handles this safely. | Device — pending |
| ST-03 | With all-files access, recursive search is limited to the current allowed folder, or Documents and Download when at the device root. Matching TXT files and matching folders are shown according to the TXT filter; .recycle is excluded. Android/data and Android/obb remain outside scope. Documents and Download roots are navigation-only; folders beneath them can be selected and operated on. | Search behavior — user-tested pass; folder operations — device pending |
| ST-04 | External TXT opens, edits, saves, and reopens without losing content or writing to the wrong destination. | Device — pending |
| ST-05 | Read-only/permission-denied cases are handled; failed writes never report success. | Device — pending |
| ST-06 | Rename, copy, and move between internal MemoVault storage and supported device storage preserve memo theme, custom icon, and pinned state where applicable. | Device — pending |
| ST-07 | Delete and move failures do not partially delete source data; retry behavior is safe. | Device — pending |
| ST-08 | Selection, select-all/deselect-all, copy, cut, paste, cancel clipboard, rename, delete, and info work for device TXT files and subfolders. Folder copy/move recursively handles contents; Documents and Download roots remain protected. | Source fix included — device pending |
| ST-09 | Individual external files remain limited to supported TXT files; folder operations act on the selected folder tree while excluding/protecting .recycle and rejecting symlinks or paths outside Documents/Download. | Source fix included — device pending |
| ST-10 | Subfolders under Documents and Download can be selected by long-press or selection mode in both grid and list layouts; tapping a folder during selection mode selects it. The two root folders always navigate and cannot be selected or modified. Changing folders, search queries, or the TXT filter clears stale selection. | Source fix included — device pending |
| ST-11 | Create, rename, Save As, copy, and move destinations cannot escape their approved root through path traversal or symbolic links. Copying an internal folder into itself or one of its descendants is rejected without partial output. | Automated — pass in CI #505; device pending |

## E. File browser, sorting, and navigation

| ID | Check | Status |
|---|---|---|
| BR-01 | Grid/list toggle preserves current folder and visible file context. | Device — pending |
| BR-02 | 2-, 3-, and 4-column layouts render correctly in internal and external storage. | Device — pending |
| BR-03 | Sort by name, modified date, and size; direction labels and actual order are correct in both storage contexts. | Source fix included — device pending |
| BR-04 | Search recursively matches TXT filenames and folder names within the permitted search scope without changing or deleting files. Opening a matching folder clears the query so its contents can be browsed. | Device — passed by user test on 2026-12-05 |
| BR-05 | Selection toolbar actions remain available and do not overlap on smaller screens. | Device — pending |
| BR-06 | Empty folder, empty search, permission-denied, and no-TXT states display correctly. | Device — pending |
| BR-07 | Internal list mode scrolls vertically when the current folder contains more entries than fit on screen. | Source fix included — device pending |
| BR-08 | Changing a search query or device TXT filter clears hidden selections; select-all/deselect-all compares the actual selected entries, not only item counts. | Automated — pass in CI #505; device pending |

## F. Text encoding and Android integration

| ID | Check | Status |
|---|---|---|
| EN-01 | UTF-8 without BOM is decoded strictly; malformed byte sequences are rejected without silently replacing characters or opening an overwriteable empty buffer. | Automated — pass; device save/reopen — pending |
| EN-02 | UTF-8 BOM is decoded strictly; malformed byte sequences are rejected without silently replacing characters. | Automated — pass; device save/reopen — pending |
| EN-03 | UTF-16 LE and UTF-16 BE are decoded strictly; malformed code units are rejected without silent replacement. | Automated — pass; device save/reopen — pending |
| EN-04 | LF and CRLF line endings are identified and preserved on save. | Device — pending |
| EN-05 | Open a TXT from Android file manager via View/Edit/Share intent; correct document opens. | Device — pending |
| EN-06 | Export creates a TXT copy in the selected writable destination and refreshes the correct browser list without leaving MemoVault. | Device — pending |
| EN-07 | If an internal TXT cannot be read, opening reports the read error and never presents an empty buffer that could later overwrite the original. | Source fix included — device pending |
| EN-08 | Android share/open intents accept .txt files or text/plain content only; HTML, CSS, and unrelated binary files are rejected. | Automated — pass in CI #505 |

## G. Automated coverage and release gate

The final source/test batch at commit ec01ec7 passed CI run #505: unit tests and the signed Release APK build both succeeded. Physical-device verification remains a separate pending gate.

Current automated test files:
- BrowserInteractionTest.kt: internal/external folder selection behavior, supported shared-file MIME types, sort-direction labels, app-theme normalization, memo tile icon resolution, default icon options, exact 18-preset file-theme list, and emoji-source uniqueness.
- CalculatorExpressionTest.kt: operator precedence, parentheses, unary signs, decimal separators, malformed input, and division by zero.
- BrowserSortingTest.kt: Vietnamese sorting, folders-first ordering, pinned-first behavior, modified/size sorting, foreground contrast, and exact select-all state detection.
- FileMetadataTest.kt: metadata tree traversal, path traversal rejection, canonical path containment, symlink-cycle handling, safe recursive copy, internal/external search boundaries, saved legacy-theme compatibility, reserved .recycle names, parent-delete protection, and symlink-alias exclusion.
- TextEncodingTest.kt: UTF-8, UTF-8 BOM, UTF-16 LE, and UTF-16 BE decoding.

Release gate:
1. Run `:app:testDebugUnitTest` and require all tests to pass.
2. Build Debug and signed Release APKs; verify artifact names and signing configuration.
3. Review the full commit diff against the last accepted baseline; explain every changed or deleted behavior.
4. Complete relevant device checks above. If device testing has not happened, leave those checks pending and do not call the update fully verified.
5. Preserve the full-height photo-theme background while testing keyboard/IME changes.


## H. Changes in the current maintenance batch

- Remove automatic random emoji assignment when creating a memo; retain the manual icon picker and its “Dùng icon mặc định” action. Add global default selectors in General Settings with exactly seven approved TXT/Memo designs and four approved folder designs. Initial defaults are NotebookPen and Folder. Existing saved per-memo icon preferences remain intact, so manually chosen icons are not overwritten.
- Keep the approved photo background at its pre-IME content height by extending only the photo layer by the current IME inset; leave the editor viewport, original adjustResize behavior, and bottom toolbar layout unchanged.
- Reduce the App theme preset palette to the 20 approved colors and migrate retired saved names to retained equivalents. Custom HEX colors remain supported.


## I. Default icon settings added in this update

- General settings include separate default-icon selectors for TXT/Memo and folders.
- TXT/Memo options are limited to the approved image-1 selections 1, 2, 4, 5, 6, 7, and 8: file-with-lines, blank-file, notebook-with-pen, notebook, clipboard, sticky-note, and file-with-pen. Folder options are limited to image-2 selections 1, 2, 5, and 6: Folder, FolderOpen, FolderCheck, FolderHeart.
- Initial defaults: NotebookPen for TXT/Memo and Folder for folders. Settings persist in app preferences.
- Default changes apply to internal and external browser entries without overriding saved per-memo custom emoji icons. Manual “Dùng icon mặc định” continues to remove only that memo's custom override.
- The icon artwork is drawn in a single tint color; only the approved compatible designs are selectable in each category.


## Default icon settings order

- In General Settings, the folder default icon selector is displayed before the TXT/Memo default icon selector.
- The approved option sets remain unchanged: seven TXT/Memo icons (image 1: 1, 2, 4, 5, 6, 7, 8) and four folder icons (image 2: 1, 2, 5, 6).
- The initial TXT/Memo choice is NotebookPen, which is option index 2 (third item) in the seven-item list; the folder default is Folder.


## J. Optional all-files access and current device-storage scope

- `MANAGE_EXTERNAL_STORAGE` is declared for Android 11+ and is requested only after the user enters **Bộ nhớ thiết bị** and chooses to open Android's permission settings. The user can defer the request. The app does not prompt on launch.
- When granted, the browser uses the shared-storage root as its navigation anchor, but the app's path guard permits browsing and operations only under `Documents` and `Download`. Search is recursive within the current allowed folder; at the root it searches those two supported folders. `.recycle` is excluded. Android/data and Android/obb remain restricted by Android.
- Device storage is accessed directly through filesystem paths under the granted all-files permission. No document-tree picker, document-provider wrapper, persisted tree URI, or related preference state is part of the implementation. If permission is not granted or is revoked, the external browser is unavailable and must fail safely.
- Verify app launch never displays the permission dialog. Tapping **Bộ nhớ thiết bị** displays the explanation; choosing “Để sau” leaves the user in the app; granting access opens the supported device browser. Verify revoking access and restarting the app do not crash or expose unsupported paths.
- Device — pending: verify permission grant/revoke, app restart, Documents/Download scope, deep TXT and folder-name search, large folders, `.recycle` protection, Android/data and Android/obb restrictions, cross-storage operations, and Export.


## K. New user-requested improvements — regression suite

These cases are added for the current maintenance batch. They are **not marked passed** until CI and the Android device checks are complete.

| ID | Check | Expected result | Status |
|---|---|---|---|
| MV-001 | Tap **Tạo memo**. | The name field is focused immediately, the caret is visible, and typing can begin without an extra tap. | Source change included — device pending |
| MV-002 | Sort internal and device TXT/folder names containing `a`, `ă`, `â`, `b`, `z`, and tone marks. | Vietnamese collation is used; `ă` and `â` appear after the `a` group and before `b`, never after `z`. | Automated comparator test + device pending |
| MV-003 | In app settings and memo/editor settings, change several options, then press **Đóng**; repeat and press **Hoàn tất**. | **Đóng** restores all values from before opening the dialog, including persisted values. **Hoàn tất** keeps the changes. | Source change included — device pending |
| MV-004 | Navigate into a nested folder under Documents or Download, leave the browser, close/reopen MemoVault, and enter device storage again. | The last accessible folder is restored when it still exists and permission is available; otherwise the browser safely returns to the supported root. | Source change included — device pending |
| MV-005 | Browse folders containing `.recycle` at root and nested levels in device storage. | `.recycle` folders and their contents are omitted from browsing/search. No folder or file is deleted. | Device — pending |
| MV-006 | Open a memo and inspect the editor toolbar. | Left-to-right: memo icon, Save, saved-status text immediately after Save, then the remaining icons aligned right in their previous relative order. | Source change included — device pending |
| MV-007 | Open **Lưu thành/Export**, choose device storage, navigate to `Documents` or `Download` and a nested folder, then save. | Folder selection stays inside MemoVault's own UI, saves to the exact selected folder, uses a neutral non-Lavender selection background, and does not change the existing Notes export destination. | Source change included — device pending |
| MV-008 | Copy/cut one or more TXT files, navigate to another folder, and paste. Also test Hủy before pasting. | Paste appears immediately left of the vertical overflow icon. A successful paste clears completed clipboard entries and removes Hủy when none remain. Hủy clears the pending operation without navigating back to the source. | Source change included — device pending |
| MV-009 | Open the file action menu and inspect **Đổi tên**. | The icon is a clear I-beam with horizontal flared caps at top and bottom, visually distinct from Edit. Its action and position remain unchanged. | Source change included — device pending |

## L. Maintenance audit — path safety, storage scope, and compatibility

- Internal and device-storage search use canonical-path containment and visited-directory tracking so symlinks cannot escape the approved roots or create recursive loops.
- Internal create, rename, Save As, and paste operations validate that destinations resolve as direct children of the intended folder. Device-storage writes additionally remain inside Documents or Download.
- Internal folder copy rejects copying a folder into itself or a descendant and removes partial destinations after a failed recursive copy.
- Subfolders under Documents and Download are selectable in grid and list layouts; create, select, copy, cut, paste, rename, delete, and info actions are available. Copy/move recursively handles the folder contents. The Documents and Download roots remain navigation-only.
- Copying a file with unsaved edits is blocked; cutting or deleting/renaming a folder containing open documents is blocked until those documents are closed.
- Folder tree operations validate every descendant, reject symlinks and paths outside the supported roots, and never traverse or delete .recycle.
- Changing search/filter scope clears stale selection. Select-all state compares the actual selected entries rather than only their counts.
- Shared imports accept .txt files or text/plain content; unrelated text formats and binary types are rejected.
- Legacy saved per-file theme names remain resolvable even when they are no longer offered as new presets. The current picker remains exactly 18 presets.
- Hidden .recycle directories are reserved against creation/rename, excluded by resolved path even through symlink aliases, and protected from parent-folder deletion.
- The automated maintenance suite passed in CI run #505. Real-device checks remain pending until the single consolidated final test round.

## M. Calculator

- Arithmetic follows standard multiplication/division precedence over addition/subtraction; parentheses and unary signs are supported.
- Both decimal point and decimal comma are accepted. Division by zero, malformed expressions, and non-finite results are rejected.
- The four most recent calculations can be recalled while the dialog is open. Closing the dialog discards its expression and history; no calculator data is persisted.
- Automated parser coverage is in CalculatorExpressionTest.kt. Verify the compact dialog layout and keypad interactions in the final device pass.


## N. File creation-time preservation

- Internal and directly browsed device-storage entries retain a creation timestamp in app metadata before an atomic save replaces the underlying filesystem entry.
- Creation timestamps move with internal and external rename/move operations. A copied item receives its own filesystem creation timestamp; it does not inherit the source's creation timestamp.
- The modified timestamp continues to reflect the last successful content save.
- Existing files whose filesystem creation timestamp was already reset by an earlier atomic replacement cannot have their original creation time reconstructed; the first timestamp captured by this update becomes the retained baseline.
- Content-provider `content://` items do not expose a reliable creation timestamp through the generic provider contract. MemoVault must continue to show that value as unavailable rather than substituting the modification time.


## ED-20 — Tab editor session and IME isolation

- [ ] Edit two documents independently; switch between tabs and confirm each retains its own READ/EDIT mode, cursor, selection direction, scroll position, and Undo/Redo history.
- [ ] Select text from left-to-right and right-to-left, switch tabs, then extend/collapse the selection with the footer arrows; confirm the anchor direction is unchanged.
- [ ] Start Vietnamese IME composition, leave the document, then type in another tab. Confirm the old input connection cannot modify the previous document after detachment.
- [ ] Return to the previous tab and verify composed text remains exactly once, with no duplicate, missing, or displaced characters.
- [ ] Close a tab while an IME composition is active; verify the old editor is made read-only and its retained content is released only after the view is released.


## ED-21 — Preserve the per-tab editing mode when reopening an existing document

- [ ] Edit an internal memo, return to the file browser without closing its tab, then open the same file again. It must remain in EDIT mode and retain Undo/Redo.
- [ ] Repeat after switching to another tab and returning through the open-files menu.
- [ ] Repeat with a writable device-storage TXT file.
- [ ] Verify a read-only provider document remains READ-only and never requests the keyboard.
- [ ] Verify an explicit open-in-edit request still enters EDIT and requests the keyboard only when needed.
- [ ] Verify reopening an already selected EDIT tab does not unexpectedly restart the IME.

## ED-22 — Text integrity under editing operations

- [ ] On multi-line text, insert at the beginning, middle, and end of lines; verify every untouched prefix, suffix, and other line remains unchanged after save/reopen.
- [ ] Replace selected text in both selection directions; cut, delete, paste, and backspace at line boundaries and around CRLF.
- [ ] Repeat with Vietnamese tone-marked characters, supplementary Unicode emoji, tabs, consecutive spaces, empty lines, and a final newline.
- [ ] Exercise IME composing updates, commit, cancellation, and switching tabs while composition is active; verify each committed character appears exactly once.
- [ ] Undo every operation in reverse order, then redo; compare the complete document snapshot after every step.
- [ ] Save during/after rapid edits; verify the disk snapshot is exactly the saved revision or the save reports newer unsaved edits, never a mixed document.
- [ ] Repeat after editor detach/recreation and after returning from the app background.

## BR-09 — Clipboard cancellation and atomic copy publication

- [ ] Press Back with a pending clipboard operation from a nested internal folder and from a nested device folder. The clipboard operation must be cancelled before folder navigation.
- [ ] Copy a single TXT file between internal and device storage; verify destination bytes exactly match source bytes and a failed stream leaves no destination.
- [ ] Copy a nested folder containing multiple TXT files; verify failed copies remove partial output and never overwrite an existing destination.
- [ ] Export a TXT copy to both internal and device storage; verify destination publication occurs only after a complete copy.


## ED-23 — Retain Sora Content and undo history across editor recreation

- [ ] On detach, store the exact `Content` object from the editor; capture cursor range, selection anchor, and scroll offsets separately.
- [ ] Release the old `CodeEditor` listener/resources without releasing the retained `Content`.
- [ ] Reattach the same `Content` object to the next editor and verify text, cursor direction, Undo, Redo, and composing-text completion.
- [ ] Repeat detach/reattach cycles; verify history remains valid after every cycle.
- [ ] Release the retained `Content` only when the document tab is closed or its resources are explicitly discarded.


## BR-10 — No-overwrite moves and metadata migration

- [ ] Rename and same-storage cut/move never replace an existing destination, including a destination created between validation and the move.
- [ ] Move files and folders within internal storage and device storage; verify source and destination bytes/tree contents.
- [ ] Move a folder containing pinned memos; verify every descendant pin follows the new path and similarly prefixed sibling paths remain unchanged.
- [ ] Verify file moves migrate only the exact pin and folder renames migrate descendant pins.


## ED-24 — Preserve the complete editor viewport and paste without the IME

- [ ] Scroll horizontally and vertically, switch READ/EDIT, switch tabs, leave and reopen the document; verify both offsets remain stable where the new viewport permits.
- [ ] Use the footer Paste button with the keyboard hidden and no active InputConnection; verify text is inserted at the caret/selection exactly once.
- [ ] Paste Vietnamese text, emoji, multiline text, and clipboard content with an empty clip; verify exact contents and no unintended auto-indent.
- [ ] Change photo themes that reuse the same image path but have different brightness/blur settings; reopen settings and verify controls reflect the active theme.


## ED-25 — Restore editor viewport and IME after app background/foreground

- [ ] Open a long memo, scroll to a distinctive position in both vertical and horizontal directions, switch to another app for a short interval, then return. The same visible text region and offsets must remain; repeat after a longer interval.
- [ ] Repeat with the software keyboard hidden, visible, and with the caret near the top, middle, and bottom of the document. Viewport restoration must not jump to the caret or unexpectedly expose the keyboard.
- [ ] Repeat in READ and EDIT modes, with multiple open tabs. Each tab must retain its own horizontal and vertical viewport.
- [ ] With Gboard set to Vietnamese, type tone-marked text, background MemoVault, return, and continue typing without changing keyboard language. Repeat after switching apps several times and after Gboard itself is temporarily backgrounded.
- [ ] Verify that returning to MemoVault does not force the keyboard to appear when it was hidden before leaving, and does not discard or duplicate an in-progress Vietnamese composition.
- [ ] Repeat with Laban Key as a comparison, without treating keyboard-specific cursor behavior as an app regression unless it also reproduces with Gboard.

## ED-26 — Photo theme viewport stability across window and IME changes

- [ ] Use a photo theme with zoom 1.0, then with non-default zoom and pan. Background and foreground the app repeatedly with the keyboard hidden and visible.
- [ ] Verify the photo retains its full content-area coverage and the same crop; it must not shrink, letterbox, or change scale after returning.
- [ ] Show and hide the keyboard repeatedly. The image must retain the full-height viewport while the IME resizes the editor, then refresh to the actual content viewport when the IME is hidden.
- [ ] Reopen the same document and switch tabs; verify each photo theme's image, crop, pan, zoom, brightness, and blur remain unchanged.
