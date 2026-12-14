package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
    fun externalTxtSearchRejectsDisallowedRoot() {
        val root = Files.createTempDirectory("memovault-external-disallowed").toFile()
        try {
            File(root, "memo.txt").writeText("memo")
            assertEquals(false, containsExternalTxtMemo(root) { false })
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
        assertEquals(false, isSafeChildName("folder\\note.txt"))
        assertEquals(false, isSafeChildName("/absolute/path.txt"))
    }

    @Test
    fun fileNameByteLimitCountsUtf8BytesAndTheAppendedExtension() {
        assertTrue(isWithinFileNameByteLimit("Ghi chú mới.txt"))
        assertTrue(isWithinFileNameByteLimit("a".repeat(251) + ".txt"))
        assertFalse(isWithinFileNameByteLimit("a".repeat(252) + ".txt"))
        assertFalse(isWithinFileNameByteLimit("ấ".repeat(86)))
        assertTrue(isWithinFileNameByteLimit("ấ".repeat(85)))
        assertFalse(isWithinFileNameByteLimit("memo.txt", maxBytes = 0))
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
    fun creationTimeMetadataKeysAreScopedToTheExactFilePath() {
        assertEquals("file_created_at:/notes/a.txt", fileCreationTimeKey("/notes/a.txt"))
        assertEquals("file_created_at:/notes/folder/a.txt", fileCreationTimeKey("/notes/folder/a.txt"))
        assertEquals(false, fileCreationTimeKey("/notes/a.txt") == fileCreationTimeKey("/notes/folder/a.txt"))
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

    @Test
    fun externalSearchExcludesRecycleButFindsVisibleTxtMemos() {
        val root = Files.createTempDirectory("memovault-external-search").toFile()
        try {
            File(root, ".recycle/hidden.txt").apply {
                parentFile?.mkdirs()
                writeText("hidden")
            }
            val isAllowed: (File) -> Boolean = { candidate ->
                runCatching {
                    val rootPath = root.canonicalPath
                    val candidatePath = candidate.canonicalPath
                    candidatePath == rootPath || candidatePath.startsWith(rootPath + File.separator)
                }.getOrDefault(false)
            }

            assertEquals(false, containsExternalTxtMemo(root, isAllowed))
            File(root, "Nested/visible.TXT").apply {
                parentFile?.mkdirs()
                writeText("visible")
            }
            assertEquals(true, containsExternalTxtMemo(root, isAllowed))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun safeChildPathRejectsSymlinkDestinationsOutsideAllowedParent() {
        val base = Files.createTempDirectory("memovault-child-path").toFile()
        try {
            val root = File(base, "Notes").apply { mkdirs() }
            val parent = File(root, "Folder").apply { mkdirs() }
            val outside = File(base, "Outside").apply { mkdirs() }
            val safe = File(parent, "memo.txt")
            val escape = File(parent, "escape.txt")
            File(outside, "target.txt").writeText("outside")
            try {
                Files.createSymbolicLink(escape.toPath(), File(outside, "target.txt").toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            assertEquals(true, isSafeChildPath(root, parent, safe))
            assertEquals(false, isSafeChildPath(root, parent, escape))
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun recycleFolderNameIsReservedRegardlessOfCase() {
        assertEquals(true, isReservedRecycleFolderName(".recycle"))
        assertEquals(true, isReservedRecycleFolderName(".RECYCLE"))
        assertEquals(false, isReservedRecycleFolderName("recycle"))
        assertEquals(false, isReservedRecycleFolderName(".recycle.txt"))
        assertEquals(true, isReservedRecycleFolderName(".Recycle"))
    }

    @Test
    fun internalDeleteProtectionFindsNestedRecycleFolder() {
        val root = Files.createTempDirectory("memovault-recycle-protection").toFile()
        try {
            val folder = File(root, "Projects/Archive").apply { mkdirs() }
            File(folder, "Nested/.recycle/hidden.txt").apply {
                parentFile?.mkdirs()
                writeText("protected")
            }
            val isAllowed: (File) -> Boolean = { candidate -> isWithinDirectory(root, candidate) }

            assertEquals(true, containsRecycleDirectory(folder, isAllowed))
            assertEquals(false, containsRecycleDirectory(File(root, "Projects"), { false }))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun safeCopyRejectsSymbolicLinkDirectorySources() {
        val root = Files.createTempDirectory("memovault-copy-symlink").toFile()
        try {
            val realFolder = File(root, "Real").apply { mkdirs() }
            File(realFolder, "memo.txt").writeText("memo")
            val link = File(root, "Alias")
            try {
                Files.createSymbolicLink(link.toPath(), realFolder.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            assertEquals(false, copyFileTreeSafely(link, File(root, "AliasCopy"), root))
            assertEquals(false, File(root, "AliasCopy").exists())
            assertEquals(setOf("", "Real", "Real/memo.txt", "Alias"), collectFileTreePaths(root).map { it.relativeTo(root).path }.toSet())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun safeChildPathRejectsSymlinkDestinationsEvenInsideTheSameParent() {
        val root = Files.createTempDirectory("memovault-child-link").toFile()
        try {
            val parent = File(root, "Folder").apply { mkdirs() }
            File(parent, "real.txt").writeText("real")
            val alias = File(parent, "alias.txt")
            try {
                Files.createSymbolicLink(alias.toPath(), File(parent, "real.txt").toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            assertEquals(false, isSafeChildPath(root, parent, alias))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun recycleAliasesAreExcludedByResolvedPathNotOnlyTheirVisibleName() {
        val root = Files.createTempDirectory("memovault-recycle-alias").toFile()
        try {
            val recycle = File(root, ".recycle").apply { mkdirs() }
            File(recycle, "hidden.txt").writeText("hidden")
            val alias = File(root, "visible-folder")
            try {
                Files.createSymbolicLink(alias.toPath(), recycle.toPath())
            } catch (error: Exception) {
                org.junit.Assume.assumeNoException(error)
            }

            assertEquals(true, isInsideRecycleDirectory(alias))
            assertEquals(false, collectInternalBrowserEntries(root, root, "").contains(alias))
            assertEquals(true, containsRecycleDirectory(root, { isWithinDirectory(root, it) }))
        } finally {
            root.deleteRecursively()
        }
    }
}


class InternalTreeSafetyTest {
    @Test
    fun recycleFolderAnywhereInTreeBlocksMutationAndCopy() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val source = File(root, "source").apply { mkdir() }
            val nested = File(source, "nested").apply { mkdir() }
            File(nested, ".recycle").mkdir()
            val target = File(root, "copy")
            assertFalse(isSafeInternalTreeForMutation(source, root))
            assertFalse(copyFileTreeSafely(source, target, root))
            assertFalse(target.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun unreadableSubtreeFailsClosedDuringSafetyChecks() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val nested = File(root, "nested").apply { mkdir() }
            val listChildren: (File) -> Array<File>? = { directory ->
                if (directory == nested) null else directory.listFiles()
            }
            assertTrue(containsRecycleDirectory(root, { true }, listChildren))
            assertFalse(isSafeInternalTreeForMutation(root, root, listChildren))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun overlappingSelectionsKeepOnlyHighestSelectedFolders() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val parent = File(root, "parent").apply { mkdir() }
            val nested = File(parent, "nested").apply { mkdir() }
            val child = File(nested, "memo.txt").apply { writeText("text") }
            val sibling = File(root, "sibling.txt").apply { writeText("sibling") }
            assertEquals(listOf(parent, sibling), topLevelFileSelection(listOf(parent, nested, child, sibling, child)))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun symlinkFileIsRejectedAsMutationSource() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val outside = Files.createTempDirectory("memo-outside-").toFile()
            try {
                val target = File(outside, "secret.txt").apply { writeText("secret") }
                val link = File(root, "linked.txt")
                Files.createSymbolicLink(link.toPath(), target.toPath())
                assertFalse(isSafeInternalTreeForMutation(link, root))
                assertFalse(copyFileTreeSafely(link, File(root, "copy.txt"), root))
            } finally {
                outside.deleteRecursively()
            }
        } finally {
            root.deleteRecursively()
        }
    }
}


class FileTreeRelationshipTest {
    @Test
    fun directoryContainsDescendantsButFilesDoNotContainSiblingPaths() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val folder = File(root, "folder").apply { mkdir() }
            val nested = File(folder, "nested").apply { mkdir() }
            val child = File(nested, "memo.txt").apply { writeText("text") }
            assertTrue(isSameOrDescendantPath(folder, child))
            assertTrue(isSameOrDescendantPath(child, child))
            assertFalse(isSameOrDescendantPath(child, folder))
            assertFalse(isSameOrDescendantPath(folder, File(root, "folder2/memo.txt")))
        } finally {
            root.deleteRecursively()
        }
    }
}


class SymlinkAncestorSafetyTest {
    @Test
    fun internalMutationRejectsSymlinkedParentEvenWhenTargetResolvesInsideRoot() {
        val root = Files.createTempDirectory("memo-root-").toFile()
        try {
            val real = File(root, "real").apply { mkdir() }
            val memo = File(real, "memo.txt").apply { writeText("safe") }
            val alias = File(root, "alias")
            Files.createSymbolicLink(alias.toPath(), real.toPath())
            val throughAlias = File(alias, "memo.txt")
            assertTrue(isWithinDirectory(root, throughAlias))
            assertTrue(hasSymbolicLinkInPath(throughAlias, root))
            assertFalse(isSafeInternalTreeForMutation(throughAlias, root))
            assertFalse(isSafeChildPath(root, alias, File(alias, "new.txt")))
            assertEquals("safe", memo.readText())
        } finally {
            root.deleteRecursively()
        }
    }
}


class PinnedMemoKeyMigrationTest {
    @Test
    fun directoryMoveMigratesRootAndDescendantPinsButNotPrefixSiblings() {
        val current = setOf(
            "internal:/Notes/Folder",
            "internal:/Notes/Folder/child.txt",
            "internal:/Notes/Folder/Nested/other.txt",
            "internal:/Notes/Folder2/keep.txt"
        )
        val expected = setOf(
            "internal:/Notes/Moved",
            "internal:/Notes/Moved/child.txt",
            "internal:/Notes/Moved/Nested/other.txt",
            "internal:/Notes/Folder2/keep.txt"
        )
        assertEquals(expected, migratePinnedMemoKeySet(current, "internal:/Notes/Folder", "internal:/Notes/Moved", true))
    }

    @Test
    fun fileMoveMigratesOnlyTheExactPin() {
        val current = setOf(
            "external:file:///storage/Download/note.txt",
            "external:file:///storage/Download/note.txt/child",
            "external:file:///storage/Download/note2.txt"
        )
        val expected = setOf(
            "external:file:///storage/Download/renamed.txt",
            "external:file:///storage/Download/note.txt/child",
            "external:file:///storage/Download/note2.txt"
        )
        assertEquals(expected, migratePinnedMemoKeySet(
            current,
            "external:file:///storage/Download/note.txt",
            "external:file:///storage/Download/renamed.txt",
            false
        ))
    }
}
