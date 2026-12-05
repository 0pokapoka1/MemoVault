# MemoVault

MemoVault is a local-first Android TXT manager and editor built with Kotlin and Jetpack Compose. It combines private in-app notes, device-storage TXT access, multi-tab editing, customizable themes, and explicit manual saving in a touch-friendly interface.

## Features

- Create and organize TXT files and nested folders in MemoVault's private app storage.
- Browse files in grid or list layouts, with configurable column count and sorting.
- Search recursively through file and folder names in the current internal folder and its descendants. The recycle area is excluded.
- In private storage, create, rename, move, copy, cut, paste, and delete files and folders, with safeguards for unsafe operations and unsaved documents.
- Open multiple documents in tabs. Documents open read-only by default; editing and saving are explicit.
- Use editor tools including Undo/Redo, font controls, and the UTF toolbar.
- Use the built-in calculator for arithmetic expressions; its four-entry history lasts only for the current dialog session.
- Customize the appearance of individual files with preset colors or image-based themes. Imported theme images are stored inside the app.
- Keep file and folder appearance metadata when supported file operations move or copy items.

## Device storage

Device storage access is optional and requires Android's MANAGE_EXTERNAL_STORAGE permission on supported Android versions.

- The device browser is deliberately limited to the shared-storage Documents and Download folders.
- At the device-storage root, search checks both supported folders recursively. Inside a folder, search is limited to that folder and its descendants.
- Search results include TXT files and folders; existing folders are navigation-only and can be opened to continue browsing. Creating new folders within Documents or Download is supported; other device-storage actions apply to TXT files, not folders.
- Select-all, copy, cut, rename, and delete are limited to supported TXT files. Unrelated file types are not modified.
- The browser does not provide general access to arbitrary shared-storage locations or other apps' private Android/data and Android/obb directories.
- If the required permission is not granted, the device browser is unavailable. Device storage is accessed directly through filesystem paths; no document-tree picker is used.
- Android/provider permissions can affect whether an external TXT file can be read or written. Shared-file imports accept TXT files or plain-text content.

MemoVault's own private storage remains available without device-storage permission.

## Saving and data handling

- Saving is explicit; the editor does not silently autosave.
- Unsaved document buffers are protected during file operations.
- File operations that cannot be completed safely should report failure rather than appearing successful.
- Open tabs are session state and are not restored after the app is fully closed.
- MemoVault is designed around local files; an account or network connection is not required for its core note-taking workflow.

## Build

The GitHub Actions workflow uses JDK 17 and Gradle 8.11.1. It runs unit tests and builds the Android app for pull requests targeting main, pushes to main, and manual workflow dispatches. When release-signing secrets are configured, the workflow builds a signed release APK; otherwise, it builds a debug APK.

To build locally with the Gradle wrapper:

    ./gradlew :app:assembleDebug

The debug APK is generated at:

    app/build/outputs/apk/debug/app-debug.apk

## Project status

MemoVault is an actively maintained personal-use project. Core file-management, editor, theme, and search workflows have been exercised on-device. Broader device/Android-version coverage and performance testing with very large TXT files may still be useful as the project evolves.
