package com.memovault.app

import java.io.File

/**
 * Collects every node in a file tree, including the root.
 * The caller owns metadata persistence and path mapping.
 */
internal fun collectFileTreePaths(root: File): List<File> {
    val result = mutableListOf<File>()
    val visitedDirectories = mutableSetOf<String>()

    fun visit(path: File) {
        result.add(path)
        if (path.isDirectory) {
            val canonicalPath = runCatching { path.canonicalPath }.getOrNull() ?: return
            if (!visitedDirectories.add(canonicalPath)) return
            path.listFiles().orEmpty().forEach(::visit)
        }
    }

    visit(root)
    return result
}

/**
 * Returns corresponding paths for every node in a copied file tree, including
 * the source and destination roots. The caller owns metadata persistence.
 */
internal fun collectFileTreePathPairs(source: File, target: File): List<Pair<File, File>> =
    collectFileTreePaths(source).map { oldPath ->
        val relativePath = oldPath.relativeTo(source).path
        oldPath to if (relativePath.isEmpty() || relativePath == ".") target else File(target, relativePath)
    }

/**
 * Finds metadata-bearing descendants of a device-storage folder.
 * Folders are included because their themes are stored independently; files
 * are included only when they are TXT memos. The root is handled by callers.
 */
internal fun collectExternalMetadataRelativePaths(
    root: File,
    isAllowed: (File) -> Boolean
): List<String> {
    if (!root.isDirectory || !isAllowed(root)) return emptyList()

    val result = mutableListOf<String>()
    val visitedDirectories = mutableSetOf<String>()

    fun visit(directory: File) {
        val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return
        if (!visitedDirectories.add(canonicalPath)) return

        directory.listFiles().orEmpty().forEach { child ->
            if (!isAllowed(child) || child.name.equals(".recycle", ignoreCase = true)) return@forEach

            when {
                child.isDirectory -> {
                    result.add(child.relativeTo(root).path)
                    visit(child)
                }
                child.isFile && child.extension.equals("txt", ignoreCase = true) -> {
                    result.add(child.relativeTo(root).path)
                }
            }
        }
    }

    visit(root)
    return result
}
/**
 * Checks whether a device-storage directory contains a TXT memo.
 * Canonical-path tracking prevents symlink cycles from recursing forever.
 */
internal fun containsExternalTxtMemo(
    root: File,
    isAllowed: (File) -> Boolean
): Boolean {
    if (!root.isDirectory || !isAllowed(root)) return false

    val visitedDirectories = mutableSetOf<String>()

    fun visit(directory: File): Boolean {
        val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return false
        if (!visitedDirectories.add(canonicalPath)) return false

        return runCatching {
            directory.listFiles().orEmpty().any { child ->
                if (!isAllowed(child) || child.name.equals(".recycle", ignoreCase = true)) false
                else if (child.isDirectory) visit(child)
                else child.isFile && child.extension.equals("txt", ignoreCase = true)
            }
        }.getOrDefault(false)
    }

    return visit(root)
}

/**
 * Detects protected recycle folders before a device-storage directory is deleted.
 * A visited set also makes the check safe when the tree contains directory links.
 */
internal fun containsExternalRecycleDirectory(
    root: File,
    isAllowed: (File) -> Boolean
): Boolean {
    if (!root.isDirectory) return false

    val visitedDirectories = mutableSetOf<String>()

    fun visit(directory: File): Boolean {
        val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return false
        if (!visitedDirectories.add(canonicalPath)) return false

        return runCatching {
            directory.listFiles().orEmpty().any { child ->
                child.name.equals(".recycle", ignoreCase = true) ||
                    (child.isDirectory && isAllowed(child) && visit(child))
            }
        }.getOrDefault(false)
    }

    return visit(root)
}
/** Accepts one plain child name, never a path or traversal segment. */
internal fun isSafeChildName(name: String): Boolean =
    name.isNotBlank() && name != "." && name != ".." &&
        !name.contains('/') && !name.contains('\\') && !File(name).isAbsolute

/** Confirms that a path resolves inside the app-managed Notes root. */
internal fun isWithinDirectory(root: File, candidate: File): Boolean = runCatching {
    val rootPath = root.canonicalPath
    val candidatePath = candidate.canonicalPath
    candidatePath == rootPath || candidatePath.startsWith(rootPath.trimEnd(File.separatorChar) + File.separator)
}.getOrDefault(false)
/** Keeps legacy saved file-theme values readable in the theme manager. */
internal fun resolveSavedFileTheme(entry: String): String {
    val name = entry.substringBefore("|")
    val legacyNames = setOf("Night", "Emerald", "Cloud", "Sky", "Cocoa", "Slate", "Yellow", "Citrine", "Carbon")
    return if (entry.startsWith("Photo|") || name == "Custom" ||
        name in fileThemePresets || name in legacyNames
    ) entry else entry.substringAfter("|", "Default")
}
/**
 * Lists or searches an internal browser folder without escaping the Notes root.
 * Canonical directory tracking prevents recursive searches from following link cycles.
 */
internal fun collectInternalBrowserEntries(
    root: File,
    currentFolder: File,
    query: String
): List<File> {
    if (!isWithinDirectory(root, currentFolder)) return emptyList()

    if (query.isBlank()) {
        return currentFolder.listFiles().orEmpty().filter { child ->
            isWithinDirectory(root, child) &&
                !(child.isDirectory && child.name.equals(".recycle", ignoreCase = true))
        }
    }

    val matches = mutableListOf<File>()
    val visitedDirectories = mutableSetOf<String>()

    fun visit(directory: File) {
        if (!isWithinDirectory(root, directory)) return
        val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return
        if (!visitedDirectories.add(canonicalPath)) return

        directory.listFiles().orEmpty().forEach { child ->
            if (!isWithinDirectory(root, child)) return@forEach
            if (child.isDirectory) {
                if (!child.name.equals(".recycle", ignoreCase = true)) {
                    if (child.name.contains(query, ignoreCase = true)) matches.add(child)
                    visit(child)
                }
            } else if (child.name.contains(query, ignoreCase = true)) {
                matches.add(child)
            }
        }
    }

    visit(currentFolder)
    return matches
}
/**
 * Copies an internal file tree without following paths outside Notes, recursing
 * through directory-link cycles, or copying a directory into itself.
 */
internal fun copyFileTreeSafely(source: File, target: File, allowedRoot: File): Boolean {
    if (target.exists() || !isWithinDirectory(allowedRoot, source) ||
        !isWithinDirectory(allowedRoot, target) ||
        (source.isDirectory && isWithinDirectory(source, target))
    ) return false

    val visitedDirectories = mutableSetOf<String>()

    fun copy(currentSource: File, currentTarget: File): Boolean {
        if (!isWithinDirectory(allowedRoot, currentSource) || currentTarget.exists()) return false

        return if (currentSource.isDirectory) {
            val canonicalPath = runCatching { currentSource.canonicalPath }.getOrNull() ?: return false
            if (!visitedDirectories.add(canonicalPath)) return false
            val children = currentSource.listFiles() ?: return false
            if (!currentTarget.mkdir()) return false
            val copied = children.all { child ->
                copy(child, File(currentTarget, child.name))
            }
            if (!copied) currentTarget.deleteRecursively()
            copied
        } else {
            runCatching {
                currentSource.copyTo(currentTarget, overwrite = false)
                true
            }.getOrElse {
                currentTarget.delete()
                false
            }
        }
    }

    return runCatching { copy(source, target) }.getOrDefault(false)
}
