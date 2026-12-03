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
    fun legacyLavenderAppThemeFallsBackToNeutralGray() {
        assertEquals("Gray", normalizeAppTheme("Lavender"))
    }

    @Test
    fun legacyBasicColorsMapToVisiblePaletteChoices() {
        assertEquals("Yellow", normalizeAppTheme("PaleGold"))
        assertEquals("Blue", normalizeAppTheme("Navy"))
        assertEquals("Green", normalizeAppTheme("Sage"))
        assertEquals("Pink", normalizeAppTheme("Rosewood"))
    }

    @Test
    fun currentPaletteChoicesRemainUnchanged() {
        listOf("Yellow", "Orange", "Red", "Green", "Teal", "Blue", "Purple", "Pink", "Brown", "Gray").forEach {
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
