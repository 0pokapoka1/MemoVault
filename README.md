# MemoVault

MemoVault is an Android-native TXT file manager and editor focused on long documents, multi-tab editing, and explicit manual saving.

## Project status

This repository contains the first implementation foundation. It is not yet the complete MemoVault 1.0 specification. Features will be added in milestones and marked complete only after implementation and verification.

### Current foundation
- Kotlin + Android Native + Jetpack Compose
- Portrait-first application shell
- App-private storage at `filesDir/MemoVault/Notes`
- Initial file and folder creation
- List/grid browsing foundation
- Multiple in-memory editor tabs
- Explicit Save button and unsaved-change warning
- GitHub Actions debug APK build

### Planned milestones
1. Reliable storage layer, external document picker, rename and file operations.
2. Per-tab editor state, robust Undo/Redo, search and replace.
3. Whole-library content search with result navigation.
4. Dense 2/3/4-column grid, list mode, drag-and-drop ordering and folder moves.
5. Large-file-aware reader/editor, encoding and newline preservation.
6. Accessibility, UI polish, tests, signed release configuration and release automation.

## Build

The GitHub Actions workflow uses JDK 17 and Gradle 8.10.2 to build the debug APK:

```bash
gradle :app:assembleDebug
```

The output is:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Storage and privacy

The initial app storage is private to MemoVault. External file access will be added through Android's Storage Access Framework. The app does not require an account or network access for its core note workflow.

## Product decisions

- TXT-focused; UTF-8 baseline with explicit encoding handling to follow.
- Manual save only. No autosave drafts and no version-history backups.
- No restoration of tabs after the app process is closed.
- While the process remains alive, open tabs must retain independent editing state.
- Touch-first interface; no physical-keyboard shortcut dependency.
