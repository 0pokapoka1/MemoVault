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
        assertEquals("PaleGold", normalizeAppTheme("PaleGold"))
        assertEquals("Navy", normalizeAppTheme("Navy"))
        assertEquals("Sage", normalizeAppTheme("Sage"))
        assertEquals("Rosewood", normalizeAppTheme("Rosewood"))
    }

    @Test
    fun currentPaletteChoicesRemainUnchanged() {
        listOf("Lavender", "Periwinkle", "Lilac", "Iris", "Orchid", "Mauve", "Plum", "Rose", "Blush", "Berry", "Ruby", "Wine", "Coral", "Terracotta", "Apricot", "Copper", "Amber", "PaleGold", "Citrus", "Olive", "Sage", "Moss", "Forest", "Emerald", "Jade", "Teal", "Aqua", "Lagoon", "Ocean", "Azure", "Sky", "IceBlue", "SteelBlue", "Navy", "Slate", "Graphite", "Charcoal", "Silver", "Cloud", "Sand", "Taupe", "Mocha", "Cocoa", "Yellow", "Orange", "Red", "Green", "Blue", "Pink", "Brown", "Gray").forEach {
            assertEquals(it, normalizeAppTheme(it))
        }
    }

    @Test
    fun validCustomAppThemeIsPreservedAndInvalidValuesUseGray() {
        assertEquals("Custom:#A1B2C3", normalizeAppTheme("Custom:#A1B2C3"))
        assertEquals("Gray", normalizeAppTheme("Custom:not-a-color"))
        assertEquals("Gray", normalizeAppTheme("UnknownLegacyTheme"))
    }
}
