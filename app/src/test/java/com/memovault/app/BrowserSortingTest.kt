package com.memovault.app

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserSortingTest {
    private data class Entry(
        val name: String,
        val directory: Boolean = false,
        val modified: Long = 0L,
        val bytes: Long = 0L,
        val pinned: Boolean = false
    )

    private fun sort(
        entries: List<Entry>,
        mode: SortMode = SortMode.NAME,
        descending: Boolean = false
    ) = sortBrowserEntries(
        entries = entries,
        mode = mode,
        descending = descending,
        isDirectory = { it.directory },
        name = { it.name },
        lastModified = { it.modified },
        size = { it.bytes },
        isPinned = { it.pinned }
    )

    @Test
    fun nameSortKeepsFoldersBeforeFilesAndUsesVietnameseNameOrder() {
        val entries = listOf(
            Entry("Beta.txt"),
            Entry("ThuMuc", directory = true),
            Entry("Alpha.txt"),
            Entry("DuLieu", directory = true)
        )

        assertEquals(
            listOf("DuLieu", "ThuMuc", "Alpha.txt", "Beta.txt"),
            sort(entries).map { it.name }
        )
    }

    @Test
    fun descendingNameSortReversesOrderButKeepsPinnedMemosAtTop() {
        val entries = listOf(
            Entry("Folder", directory = true),
            Entry("Alpha.txt"),
            Entry("Zulu.txt", pinned = true)
        )

        assertEquals(
            listOf("Zulu.txt", "Alpha.txt", "Folder"),
            sort(entries, descending = true).map { it.name }
        )
    }

    @Test
    fun modifiedAndSizeSortKeepTheirExistingDefaultDescendingOrder() {
        val entries = listOf(
            Entry("Older-small.txt", modified = 1, bytes = 10),
            Entry("Newer-large.txt", modified = 3, bytes = 30),
            Entry("Middle.txt", modified = 2, bytes = 20)
        )

        assertEquals(
            listOf("Newer-large.txt", "Middle.txt", "Older-small.txt"),
            sort(entries, SortMode.MODIFIED).map { it.name }
        )
        assertEquals(
            listOf("Older-small.txt", "Middle.txt", "Newer-large.txt"),
            sort(entries, SortMode.SIZE, descending = true).map { it.name }
        )
    }
}

class ForegroundContrastTest {
    @Test
    fun bestOnColorChoosesReadableForegroundForBlackAndWhiteBackgrounds() {
        assertEquals(Color(0xFF202020), bestOnColor(Color.White))
        assertEquals(Color.White, bestOnColor(Color.Black))
    }

    @Test
    fun readableForegroundPreservesPreferredColorWhenItAlreadyHasContrast() {
        assertEquals(Color.Black, readableForeground(Color.Black, Color.White))
    }

    @Test
    fun readableForegroundUsesTheSharedBestContrastFallback() {
        assertEquals(bestOnColor(Color.White), readableForeground(Color.White, Color.White))
    }

    @Test
    fun selectAllDetectionUsesEntryIdentityNotOnlyMatchingCounts() {
        val first = listOf("a.txt", "b.txt")
        assertEquals(true, areAllEntriesSelected(first, first))
        assertEquals(false, areAllEntriesSelected(listOf("a.txt", "folder"), first))
        assertEquals(false, areAllEntriesSelected(listOf("a.txt"), first))
        assertEquals(false, areAllEntriesSelected(emptyList<String>(), emptyList()))
    }
}
