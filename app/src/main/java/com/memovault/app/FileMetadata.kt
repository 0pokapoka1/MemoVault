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
        if (path.isDirectory && !java.nio.file.Files.isSymbolicLink(path.toPath())) {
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
                if (!isAllowed(child) || isInsideRecycleDirectory(child) || child.name.equals(".recycle", ignoreCase = true) ||
                    runCatching { java.nio.file.Files.isSymbolicLink(child.toPath()) }.getOrDefault(true)) false
                else if (child.isDirectory) visit(child)
                else child.isFile && child.extension.equals("txt", ignoreCase = true)
            }
        }.getOrDefault(false)
    }

    return visit(root)
}

/** Accepts one plain child name, never a path or traversal segment. */
internal fun isSafeChildName(name: String): Boolean =
    name.isNotBlank() && name != "." && name != ".." &&
        !name.contains('/') && !name.contains('\\') && !File(name).isAbsolute

/** Android/Linux filesystems commonly limit one filename component to 255 UTF-8 bytes. */
internal fun isWithinFileNameByteLimit(name: String, maxBytes: Int = 255): Boolean =
    maxBytes > 0 && name.toByteArray(Charsets.UTF_8).size <= maxBytes

/** Confirms that a path resolves inside the app-managed Notes root. */
internal fun isWithinDirectory(root: File, candidate: File): Boolean = runCatching {
    val rootPath = root.canonicalPath
    val candidatePath = candidate.canonicalPath
    candidatePath == rootPath || candidatePath.startsWith(rootPath.trimEnd(File.separatorChar) + File.separator)
}.getOrDefault(false)

/** Rejects symlinks in every path component from a candidate up to its trusted root. */
internal fun hasSymbolicLinkInPath(candidate: File, allowedRoot: File): Boolean = runCatching {
    val candidatePath = candidate.toPath().toAbsolutePath().normalize()
    val rootPath = allowedRoot.toPath().toAbsolutePath().normalize()
    if (!candidatePath.startsWith(rootPath)) {
        true
    } else {
        var current = candidatePath
        var found = false
        while (true) {
            if (java.nio.file.Files.isSymbolicLink(current)) {
                found = true
                break
            }
            if (current == rootPath) break
            val parent = current.parent
            if (parent == null) {
                found = true
                break
            }
            current = parent
        }
        found
    }
}.getOrDefault(true)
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
    if (!isWithinDirectory(root, currentFolder) || hasSymbolicLinkInPath(currentFolder, root)) return emptyList()

    if (query.isBlank()) {
        return currentFolder.listFiles().orEmpty().filter { child ->
            isWithinDirectory(root, child) && !isInsideRecycleDirectory(child) &&
                !runCatching { java.nio.file.Files.isSymbolicLink(child.toPath()) }.getOrDefault(true) &&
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
            if (!isWithinDirectory(root, child) || isInsideRecycleDirectory(child) ||
                runCatching { java.nio.file.Files.isSymbolicLink(child.toPath()) }.getOrDefault(true)) return@forEach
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
    if (target.exists() || !isSafeInternalTreeForMutation(source, allowedRoot) ||
        !isWithinDirectory(allowedRoot, target) || hasSymbolicLinkInPath(target, allowedRoot) || isInsideRecycleDirectory(target) ||
        (source.isDirectory && isWithinDirectory(source, target))
    ) return false

    val visitedDirectories = mutableSetOf<String>()

    fun copy(currentSource: File, currentTarget: File): Boolean {
        if (!isWithinDirectory(allowedRoot, currentSource) || currentTarget.exists() ||
            runCatching { java.nio.file.Files.isSymbolicLink(currentSource.toPath()) }.getOrDefault(true) ||
            isInsideRecycleDirectory(currentSource)
        ) return false

        return if (currentSource.isDirectory) {
            val canonicalPath = runCatching { currentSource.canonicalPath }.getOrNull() ?: return false
            if (!visitedDirectories.add(canonicalPath)) return false
            val children = runCatching { currentSource.listFiles() }.getOrNull() ?: return false
            if (!currentTarget.mkdir()) return false
            val copied = runCatching {
                children.all { child -> copy(child, File(currentTarget, child.name)) }
            }.getOrDefault(false)
            if (!copied) currentTarget.deleteRecursively()
            copied
        } else {
            copyStreamToNewFileSafely(currentTarget) { currentSource.inputStream() }
        }
    }

    return runCatching { copy(source, target) }.getOrDefault(false)
}
/** Confirms that a destination resolves as a direct child of an allowed parent. */
internal fun isSafeChildPath(root: File, parent: File, candidate: File): Boolean = runCatching {
    val canonicalParent = parent.canonicalFile
    val canonicalCandidate = candidate.canonicalFile
    !hasSymbolicLinkInPath(candidate, root) && !hasSymbolicLinkInPath(parent, root) &&
        isWithinDirectory(root, canonicalParent) &&
        isWithinDirectory(root, canonicalCandidate) &&
        canonicalCandidate.parentFile == canonicalParent
}.getOrDefault(false)
internal fun isReservedRecycleFolderName(name: String): Boolean =
    name.equals(".recycle", ignoreCase = true)
/** Detects a hidden recycle folder before a containing internal directory is deleted. */
internal fun containsRecycleDirectory(
    root: File,
    isAllowed: (File) -> Boolean,
    listChildren: (File) -> Array<File>? = { it.listFiles() }
): Boolean {
    if (isInsideRecycleDirectory(root)) return true
    if (!root.isDirectory || !isAllowed(root)) return false
    val visitedDirectories = mutableSetOf<String>()

    fun visit(directory: File): Boolean {
        val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return true
        if (!visitedDirectories.add(canonicalPath)) return false
        val children = runCatching { listChildren(directory) }.getOrNull() ?: return true
        return children.any { child ->
            child.name.equals(".recycle", ignoreCase = true) || isInsideRecycleDirectory(child) ||
                (child.isDirectory && isAllowed(child) && visit(child))
        }
    }

    return visit(root)
}

internal fun isSafeInternalTreeForMutation(
    source: File,
    allowedRoot: File,
    listChildren: (File) -> Array<File>? = { it.listFiles() }
): Boolean {
    if (!source.exists() || !isWithinDirectory(allowedRoot, source) || hasSymbolicLinkInPath(source, allowedRoot)) return false
    val visitedDirectories = mutableSetOf<String>()

    fun visit(item: File): Boolean {
        if (!item.exists() || !isWithinDirectory(allowedRoot, item) || hasSymbolicLinkInPath(item, allowedRoot) || isInsideRecycleDirectory(item)) return false
        if (runCatching { java.nio.file.Files.isSymbolicLink(item.toPath()) }.getOrDefault(true)) return false
        if (item.name.equals(".recycle", ignoreCase = true)) return false
        if (!item.isDirectory) return item.isFile
        val canonicalPath = runCatching { item.canonicalPath }.getOrNull() ?: return false
        if (!visitedDirectories.add(canonicalPath)) return false
        val children = runCatching { listChildren(item) }.getOrNull() ?: return false
        return children.all(::visit)
    }

    return visit(source)
}

internal fun isSameOrDescendantPath(parent: File, candidate: File): Boolean = runCatching {
    val parentCanonical = parent.canonicalFile
    val candidateCanonical = candidate.canonicalFile
    candidateCanonical == parentCanonical ||
        (parent.isDirectory && candidateCanonical.path.startsWith(parentCanonical.path.trimEnd(File.separatorChar) + File.separator))
}.getOrDefault(false)

internal fun topLevelFileSelection(entries: List<File>): List<File> {
    val unique = entries.distinctBy { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
    val canonicalPaths = unique.associateWith { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
    return unique.filterNot { candidate ->
        val candidatePath = canonicalPaths.getValue(candidate)
        unique.any { parent ->
            if (parent === candidate || !parent.isDirectory) return@any false
            val parentPath = canonicalPaths.getValue(parent)
            candidatePath != parentPath && candidatePath.startsWith(parentPath + File.separator)
        }
    }
}
/** Detects a path whose resolved location is inside the hidden recycle area. */
internal fun isInsideRecycleDirectory(path: File): Boolean = runCatching {
    path.canonicalPath.split(File.separatorChar).any { it.equals(".recycle", ignoreCase = true) }
}.getOrDefault(true)

/** Stable SharedPreferences key for a creation timestamp retained across atomic saves. */
internal fun fileCreationTimeKey(path: String): String = "file_created_at:$path"


/** Migrates pinned keys for one file or an entire moved directory tree. */
internal fun migratePinnedMemoKeySet(
    currentKeys: Set<String>,
    oldKey: String,
    newKey: String,
    isDirectory: Boolean
): Set<String> {
    val moved = currentKeys.filter { key ->
        key == oldKey || (isDirectory && key.startsWith(oldKey + File.separator))
    }
    if (moved.isEmpty()) return currentKeys
    return (currentKeys - moved.toSet()) + moved.map { key -> newKey + key.removePrefix(oldKey) }
}
