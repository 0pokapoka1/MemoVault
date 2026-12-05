package com.memovault.app

import java.io.File

/**
 * Returns corresponding paths for every node in a copied file tree, including
 * the source and destination roots. The caller owns metadata persistence.
 */
internal fun collectFileTreePathPairs(source: File, target: File): List<Pair<File, File>> {
    val result = mutableListOf<Pair<File, File>>()

    fun visit(oldPath: File, newPath: File) {
        result.add(oldPath to newPath)
        if (oldPath.isDirectory) {
            oldPath.listFiles().orEmpty().forEach { child ->
                visit(child, File(newPath, child.name))
            }
        }
    }

    visit(source, target)
    return result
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
