package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.file.Files

class FileMetadataTest {
    @Test
    fun fileTreePairsIncludeRootFilesAndEveryNestedDirectory() {
        val base = Files.createTempDirectory("memovault-tree-pairs").toFile()
        try {
            val source = File(base, "source").apply { mkdirs() }
            val target = File(base, "target").apply { mkdirs() }
            File(source, "Folder/Nested").mkdirs()
            File(source, "Folder/Nested/note.txt").writeText("memo")
            File(source, "root.txt").writeText("root")

            val expectedPaths = setOf(
                "",
                "Folder",
                "Folder/Nested",
                "Folder/Nested/note.txt",
                "root.txt"
            )
            assertEquals(
                expectedPaths,
                collectFileTreePaths(source).map { it.relativeTo(source).path }.toSet()
            )

            val pairs = collectFileTreePathPairs(source, target)
            val relativePairs = pairs.map { (oldPath, newPath) ->
                oldPath.relativeTo(source).path to newPath.relativeTo(target).path
            }.toSet()

            assertEquals(expectedPaths.map { it to it }.toSet(), relativePairs)
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun externalMetadataPathsIncludeFoldersAndTxtButExcludeRecycleAndOtherFiles() {
        val root = Files.createTempDirectory("memovault-external-metadata").toFile()
        try {
            File(root, "Projects/Nested").mkdirs()
            File(root, "Projects/Nested/Deep.TXT").writeText("memo")
            File(root, "Projects/readme.md").writeText("not a memo")
            File(root, ".recycle/hidden.txt").apply { parentFile?.mkdirs(); writeText("protected") }
            File(root, "top.txt").writeText("memo")
            File(root, "image.png").writeText("not a memo")

            val paths = collectExternalMetadataRelativePaths(root) { candidate ->
                runCatching {
                    val rootPath = root.canonicalPath
                    val candidatePath = candidate.canonicalPath
                    candidatePath == rootPath || candidatePath.startsWith(rootPath + File.separator)
                }.getOrDefault(false)
            }.toSet()

            assertEquals(
                setOf("Projects", "Projects/Nested", "Projects/Nested/Deep.TXT", "top.txt"),
                paths
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun externalMetadataTraversalRejectsDisallowedRoot() {
        val root = Files.createTempDirectory("memovault-external-disallowed").toFile()
        try {
            File(root, "memo.txt").writeText("memo")
            assertEquals(emptyList<String>(), collectExternalMetadataRelativePaths(root) { false })
        } finally {
            root.deleteRecursively()
        }
    }
}
