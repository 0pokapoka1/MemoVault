package com.memovault.app

import java.io.File

private val managedThemeImageName = Regex("^theme_\\d+\\.jpg$")

/**
 * Removes only app-generated theme images that are no longer referenced by any
 * persisted document theme or saved-theme entry.
 *
 * This is intended to run once during startup, before the user can create a new
 * theme image. If the directory cannot be listed or a path cannot be verified,
 * the corresponding files are left untouched.
 */
internal fun cleanupOrphanedThemeImages(
    themeDirectory: File,
    preferenceValues: Collection<Any?>
): Int {
    val canonicalDirectory = runCatching { themeDirectory.canonicalFile }.getOrNull() ?: return 0
    if (!canonicalDirectory.isDirectory) return 0

    // SharedPreferences stores both individual document themes and the
    // newline-separated saved-theme list. Inspect every String value so that
    // removing a saved-theme entry never deletes an image still used by a note.
    val referencedPaths = mutableSetOf<String>()
    for (storedValue in preferenceValues.filterIsInstance<String>()) {
        for (line in storedValue.lineSequence()) {
            val parts = line.trim().split('|', limit = 3)
            if (parts.firstOrNull() != "Photo") continue
            val storedPath = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return 0
            val storedFile = File(storedPath)
            if (!storedFile.isAbsolute) return 0
            val referencedFile = runCatching { storedFile.canonicalFile }.getOrNull() ?: return 0
            if (referencedFile.parentFile == canonicalDirectory) {
                referencedPaths.add(referencedFile.path)
            }
        }
    }

    // A null listing can mean an I/O or permission problem. Treat that as an
    // incomplete scan and do not delete anything.
    val candidates = canonicalDirectory.listFiles() ?: return 0
    var deletedCount = 0
    candidates.forEach { candidate ->
        if (!candidate.isFile || !managedThemeImageName.matches(candidate.name)) return@forEach

        val canonicalCandidate = runCatching { candidate.canonicalFile }.getOrNull()
            ?: return@forEach
        // Restrict deletion to regular files directly inside this exact folder.
        // The name check also rejects symlinks that resolve to another filename.
        if (canonicalCandidate.parentFile != canonicalDirectory ||
            canonicalCandidate.name != candidate.name ||
            canonicalCandidate.path in referencedPaths
        ) return@forEach

        if (runCatching { candidate.delete() }.getOrDefault(false)) {
            deletedCount++
        }
    }
    return deletedCount
}
