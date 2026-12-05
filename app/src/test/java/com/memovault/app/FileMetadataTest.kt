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

    @Test
    fun externalTraversalHandlesDirectoryLinkCycles() {
        val root = Files.createTempDirectory("memovault-external-cycle").toFile()
        try {
            val nested = File(root, "Nested").apply { mkdirs() }
            try {
                Files.createSymbolicLink(File(nested, "back-to-root").toPath(), root.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }
            val isAllowed: (File) -> Boolean = { candidate ->
                runCatching {
                    val rootPath = root.canonicalPath
                    val candidatePath = candidate.canonicalPath
                    candidatePath == rootPath || candidatePath.startsWith(rootPath + File.separator)
                }.getOrDefault(false)
            }

            assertEquals(false, containsExternalTxtMemo(root, isAllowed))
            assertEquals(false, containsExternalRecycleDirectory(root, isAllowed))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun externalRecycleDetectionFindsNestedProtectedFolder() {
        val root = Files.createTempDirectory("memovault-external-recycle").toFile()
        try {
            File(root, "Nested/.recycle/hidden.txt").apply {
                parentFile?.mkdirs()
                writeText("protected")
            }
            val isAllowed: (File) -> Boolean = { candidate ->
                runCatching {
                    val rootPath = root.canonicalPath
                    val candidatePath = candidate.canonicalPath
                    candidatePath == rootPath || candidatePath.startsWith(rootPath + File.separator)
                }.getOrDefault(false)
            }

            assertEquals(true, containsExternalRecycleDirectory(root, isAllowed))
            assertEquals(false, containsExternalTxtMemo(root, isAllowed))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun childNameValidationRejectsPathTraversalAndSeparators() {
        assertEquals(true, isSafeChildName("memo.txt"))
        assertEquals(true, isSafeChildName("Ghi chú mới"))
        assertEquals(false, isSafeChildName(""))
        assertEquals(false, isSafeChildName("   "))
        assertEquals(false, isSafeChildName("."))
        assertEquals(false, isSafeChildName(".."))
        assertEquals(false, isSafeChildName("../outside.txt"))
        assertEquals(false, isSafeChildName("folder/note.txt"))
        assertEquals(false, isSafeChildName("folder\\\\note.txt"))
        assertEquals(false, isSafeChildName("/absolute/path.txt"))
    }

    @Test
    fun directoryContainmentAcceptsOnlyPathsInsideTheNotesRoot() {
        val base = Files.createTempDirectory("memovault-path-boundary").toFile()
        try {
            val root = File(base, "Notes").apply { mkdirs() }
            val nested = File(root, "Projects/Nested").apply { mkdirs() }
            val outside = File(base, "Outside").apply { mkdirs() }

            assertEquals(true, isWithinDirectory(root, root))
            assertEquals(true, isWithinDirectory(root, File(nested, "memo.txt")))
            assertEquals(false, isWithinDirectory(root, outside))
            assertEquals(false, isWithinDirectory(root, File(root, "../Outside/escape.txt")))
            try {
                Files.createSymbolicLink(File(root, "outside-link").toPath(), outside.toPath())
                assertEquals(false, isWithinDirectory(root, File(root, "outside-link")))
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun savedThemeResolutionPreservesCurrentAndLegacyThemeValues() {
        assertEquals("Default", resolveSavedFileTheme("Default"))
        assertEquals("Custom|#112233|#DDEEFF", resolveSavedFileTheme("Custom|#112233|#DDEEFF"))
        assertEquals("Photo|/tmp/theme.jpg|#112233", resolveSavedFileTheme("Photo|/tmp/theme.jpg|#112233"))
        listOf("Night", "Emerald", "Cloud", "Sky", "Cocoa", "Slate", "Yellow", "Citrine", "Carbon").forEach {
            assertEquals(it, resolveSavedFileTheme(it))
        }
        assertEquals("Default", resolveSavedFileTheme("UnknownLegacyTheme"))
        assertEquals("Paper", resolveSavedFileTheme("OldLabel|Paper"))
    }

    @Test
    fun internalBrowserSearchStaysInsideNotesAndSkipsRecycle() {
        val base = Files.createTempDirectory("memovault-internal-search").toFile()
        try {
            val root = File(base, "Notes").apply { mkdirs() }
            File(root, "Projects/Nested").mkdirs()
            File(root, "Projects/Nested/needle.txt").writeText("memo")
            File(root, ".recycle/needle-hidden.txt").apply {
                parentFile?.mkdirs()
                writeText("hidden")
            }
            val outside = File(base, "Outside").apply { mkdirs() }
            File(outside, "needle-outside.txt").writeText("outside")
            try {
                Files.createSymbolicLink(File(root, "outside-link").toPath(), outside.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            val results = collectInternalBrowserEntries(root, root, "needle")
            assertEquals(setOf("Projects/Nested/needle.txt"), results.map { it.relativeTo(root).path }.toSet())
            assertEquals(false, collectInternalBrowserEntries(root, root, "").any { it.name == "outside-link" })
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun internalBrowserSearchTerminatesOnDirectoryLinkCycles() {
        val root = Files.createTempDirectory("memovault-internal-cycle").toFile()
        try {
            val nested = File(root, "Nested").apply { mkdirs() }
            File(nested, "needle.txt").writeText("memo")
            try {
                Files.createSymbolicLink(File(nested, "back-to-root").toPath(), root.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            val results = collectInternalBrowserEntries(root, root, "needle")
            assertEquals(setOf("Nested/needle.txt"), results.map { it.relativeTo(root).path }.toSet())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun safeCopyRejectsCopyingFolderIntoItsOwnDescendant() {
        val root = Files.createTempDirectory("memovault-copy-self").toFile()
        try {
            val source = File(root, "Source").apply { mkdirs() }
            File(source, "memo.txt").writeText("memo")
            val target = File(source, "Nested/Copy")

            assertEquals(false, copyFileTreeSafely(source, target, root))
            assertEquals(false, target.exists())
            assertEquals("memo", File(source, "memo.txt").readText())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun safeCopyCopiesNestedFilesAndCleansUpAfterLinkCycle() {
        val root = Files.createTempDirectory("memovault-copy-tree").toFile()
        try {
            val source = File(root, "Source").apply { mkdirs() }
            File(source, "Nested").mkdirs()
            File(source, "Nested/memo.txt").writeText("memo")
            val target = File(root, "Copy")

            assertEquals(true, copyFileTreeSafely(source, target, root))
            assertEquals("memo", File(target, "Nested/memo.txt").readText())

            val cyclic = File(root, "Cyclic").apply { mkdirs() }
            File(cyclic, "Nested").mkdirs()
            try {
                Files.createSymbolicLink(File(cyclic, "Nested/back-to-root").toPath(), cyclic.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }
            val failedTarget = File(root, "CyclicCopy")
            assertEquals(false, copyFileTreeSafely(cyclic, failedTarget, root))
            assertEquals(false, failedTarget.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun fileTreeTraversalTerminatesOnDirectoryLinkCycles() {
        val root = Files.createTempDirectory("memovault-tree-cycle").toFile()
        try {
            val nested = File(root, "Nested").apply { mkdirs() }
            File(nested, "memo.txt").writeText("memo")
            try {
                Files.createSymbolicLink(File(nested, "back-to-root").toPath(), root.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            val paths = collectFileTreePaths(root).map { it.relativeTo(root).path }.toSet()
            assertEquals(setOf("", "Nested", "Nested/memo.txt", "Nested/back-to-root"), paths)
        } finally {
            root.deleteRecursively()
        }
    }
}
