package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserInteractionTest {
    @Test
    fun internalFolderIsSelectedWhenActionModeIsActive() {
        assertEquals(
            BrowserEntryAction.SELECT,
            resolveBrowserEntryAction(
                isDirectory = true,
                selectionMode = true,
                allowDirectorySelection = true
            )
        )
    }

    @Test
    fun externalFolderRemainsNavigationOnlyDuringSelectionMode() {
        assertEquals(
            BrowserEntryAction.OPEN_FOLDER,
            resolveBrowserEntryAction(
                isDirectory = true,
                selectionMode = true,
                allowDirectorySelection = false
            )
        )
    }

    @Test
    fun externalFileIsSelectedWhenActionModeIsActiveWithoutPriorSelection() {
        assertEquals(
            BrowserEntryAction.SELECT,
            resolveBrowserEntryAction(
                isDirectory = false,
                selectionMode = true,
                allowDirectorySelection = false
            )
        )
    }

    @Test
    fun normalFolderTapNavigates() {
        assertEquals(
            BrowserEntryAction.OPEN_FOLDER,
            resolveBrowserEntryAction(
                isDirectory = true,
                selectionMode = false,
                allowDirectorySelection = true
            )
        )
    }

    @Test
    fun normalFileTapOpensDocument() {
        assertEquals(
            BrowserEntryAction.OPEN_FILE,
            resolveBrowserEntryAction(
                isDirectory = false,
                selectionMode = false,
                allowDirectorySelection = true
            )
        )
    }
}

class SortDirectionLabelTest {
    @Test
    fun nameSortOffersDescendingWhenCurrentlyAscending() {
        assertEquals("Giảm dần", nextSortDirectionLabel(SortMode.NAME, false))
    }

    @Test
    fun nameSortOffersAscendingWhenCurrentlyDescending() {
        assertEquals("Tăng dần", nextSortDirectionLabel(SortMode.NAME, true))
    }

    @Test
    fun dateAndSizeSortOfferAscendingWhenCurrentlyDescending() {
        assertEquals("Tăng dần", nextSortDirectionLabel(SortMode.MODIFIED, false))
        assertEquals("Tăng dần", nextSortDirectionLabel(SortMode.SIZE, false))
    }

    @Test
    fun dateAndSizeSortOfferDescendingWhenCurrentlyAscending() {
        assertEquals("Giảm dần", nextSortDirectionLabel(SortMode.MODIFIED, true))
        assertEquals("Giảm dần", nextSortDirectionLabel(SortMode.SIZE, true))
    }
}

class AppThemeNormalizationTest {
    @Test
    fun lavenderAppThemeRemainsAvailable() {
        assertEquals("Lavender", normalizeAppTheme("Lavender"))
    }

    @Test
    fun legacyBasicColorsMapToVisiblePaletteChoices() {
        assertEquals("Champagne", normalizeAppTheme("PaleGold"))
        assertEquals("Sapphire", normalizeAppTheme("Navy"))
        assertEquals("Sage", normalizeAppTheme("Sage"))
        assertEquals("Rose", normalizeAppTheme("Rosewood"))
    }

    @Test
    fun currentPaletteChoicesRemainUnchanged() {
        listOf("Lavender", "Emerald", "Copper", "Turquoise", "Raspberry", "Moss", "OceanDeep", "Citron", "Fuchsia", "Mahogany", "Jade", "Cobalt", "Champagne", "Rose", "Mulberry", "Pine", "Periwinkle", "Vermilion", "Bronze", "Coral", "Lime", "Forest", "Sapphire", "Orchid", "Ochre", "Plum", "IceBlue", "Mint", "Amethyst", "Indigo", "Blush", "Azure", "Evergreen", "Violet", "Berry", "Sage", "Lagoon", "Terracotta", "Honey", "Sand", "Olive", "Spring", "Teal", "Garnet", "Lilac", "Sky", "RoyalBlue", "Mauve").forEach {
            assertEquals(it, normalizeAppTheme(it))
        }
    }

    @Test
    fun validCustomAppThemeIsPreservedAndInvalidValuesUseGraphite() {
        assertEquals("Custom:#A1B2C3", normalizeAppTheme("Custom:#A1B2C3"))
        assertEquals("Graphite", normalizeAppTheme("Custom:not-a-color"))
        assertEquals("Graphite", normalizeAppTheme("UnknownLegacyTheme"))
    }
}


class MemoTileIconResolutionTest {
    @Test
    fun internalMemoUsesItsSavedCustomIcon() {
        assertEquals("💡", resolveMemoTileIcon(isMemo = true, customIcon = "💡"))
    }

    @Test
    fun externalMemoUsesItsSavedCustomIcon() {
        assertEquals("📚", resolveMemoTileIcon(isMemo = true, customIcon = "📚"))
    }

    @Test
    fun memoWithoutCustomIconUsesDefaultRenderer() {
        assertEquals(null, resolveMemoTileIcon(isMemo = true, customIcon = null))
        assertEquals(null, resolveMemoTileIcon(isMemo = true, customIcon = "   "))
    }

    @Test
    fun foldersNeverUseMemoEmoji() {
        assertEquals(null, resolveMemoTileIcon(isMemo = false, customIcon = "📚"))
    }
}

class MemoIconSourceIntegrityTest {
    @Test
    fun pickerSourceContainsNoDuplicateEmojis() {
        assertEquals(memoIconOptions.size, memoIconOptions.toSet().size)
    }
}
