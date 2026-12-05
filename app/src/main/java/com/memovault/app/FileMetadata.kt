package com.memovault.app

import java.io.File

/**
 * Collects every node in a file tree, including the root.
 * The caller owns metadata persistence and path mapping.
 */
internal fun collectFileTreePaths(root: File): List<File> {
    val result = mutableListOf<File>()

    fun visit(path: File) {
        result.add(path)
        if (path.isDirectory) {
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
