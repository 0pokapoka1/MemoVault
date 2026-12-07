package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BrowserInteractionTest {

    @Test
    fun sharedImportsAcceptOnlyTxtFilesOrPlainTextMime() {
        assertEquals(true, isSupportedSharedText("note.TXT", "application/octet-stream"))
        assertEquals(true, isSupportedSharedText("note", "text/plain"))
        assertEquals(false, isSupportedSharedText("page.html", "text/html"))
        assertEquals(false, isSupportedSharedText("style.css", "text/css"))
        assertEquals(false, isSupportedSharedText("archive.bin", "application/octet-stream"))
    }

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
    fun externalFolderCanBeSelectedWhenActionModeIsActive() {
        assertEquals(
            BrowserEntryAction.SELECT,
            resolveExternalBrowserEntryAction(
                isDirectory = true,
                selectionMode = true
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
    fun externalFolderTapNavigatesWhenSelectionModeIsInactive() {
        assertEquals(
            BrowserEntryAction.OPEN_FOLDER,
            resolveExternalBrowserEntryAction(isDirectory = true, selectionMode = false)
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
    fun selectedPaletteContainsExactlyTheApprovedTwentyThemes() {
        assertEquals(
            listOf("Lavender", "Turquoise", "Moss", "Ocean", "Champagne", "Rose", "Pine", "Periwinkle", "Coral", "Lime", "Sapphire", "Plum", "IceBlue", "Azure", "Violet", "Terracotta", "Honey", "Sand", "Olive", "Lilac"),
            appThemePalette.map { it.first }
        )
        assertEquals(false, appThemePalette.any { it.first == "Garnet" })
    }

    @Test
    fun legacyColorsMigrateToRetainedPaletteChoices() {
        assertEquals("Champagne", normalizeAppTheme("PaleGold"))
        assertEquals("Sapphire", normalizeAppTheme("Navy"))
        assertEquals("Olive", normalizeAppTheme("Sage"))
        assertEquals("Rose", normalizeAppTheme("Rosewood"))
        assertEquals("Ocean", normalizeAppTheme("OceanDeep"))
        assertEquals("Ocean", normalizeAppTheme("Gray"))
        assertEquals("Terracotta", normalizeAppTheme("Garnet"))
        assertEquals("Terracotta", normalizeAppTheme("Ruby"))
    }

    @Test
    fun retainedPaletteChoicesRemainUnchanged() {
        appThemePalette.map { it.first }.forEach {
            assertEquals(it, normalizeAppTheme(it))
        }
    }

    @Test
    fun validCustomAppThemeIsPreservedAndUnknownValuesUseLavenderFallback() {
        assertEquals("Custom:#A1B2C3", normalizeAppTheme("Custom:#A1B2C3"))
        assertEquals("Lavender", normalizeAppTheme("Custom:not-a-color"))
        assertEquals("Lavender", normalizeAppTheme("UnknownLegacyTheme"))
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


class DefaultIconOptionsTest {
    @Test fun memoDefaultIconOptionsMatchTheTwentyFourAvailableChoices() {
        assertEquals(
            listOf(
                "file_text", "file_blank", "notebook_pen", "notebook", "clipboard", "sticky_note",
                "file_pen", "file_plus", "file_check", "file_x", "file_clock", "file_search",
                "file_code", "file_json", "file_image", "file_audio", "file_video", "file_archive",
                "file_lock", "file_key", "file_heart", "file_chart", "file_spreadsheet", "file_question"
            ),
            defaultMemoIconOptions.map { it.first }
        )
        assertEquals("notebook_pen", defaultMemoIconOptions[2].first)
    }

    @Test fun folderDefaultIconOptionsMatchTheTwentyFourAvailableChoices() {
        assertEquals(
            listOf(
                "folder", "folder_open", "folder_check", "folder_heart", "folder_plus", "folder_minus",
                "folder_x", "folder_lock", "folder_key", "folder_search", "folder_cog", "folder_clock",
                "folder_code", "folder_git", "folder_tree", "folder_sync", "folder_up", "folder_down",
                "folder_archive", "folder_dot", "folder_pen", "folder_bookmark", "folder_input", "folder_output"
            ),
            defaultFolderIconOptions.map { it.first }
        )
        assertEquals("folder", defaultFolderIconOptions.first().first)
    }
}


class MemoThemePresetTest {
    @Test
    fun memoThemePresetsContainExactlyEighteenChoices() {
        assertEquals(18, fileThemePresets.size)
        assertEquals(
            listOf("Default", "Paper", "Mint", "Lavender", "Ocean", "Rose", "Sage", "Mocha",
                "Midnight", "Peach", "Plum", "Aqua", "Lemon", "Gray", "Blue", "Red",
                "Blossom", "Lagoon"),
            fileThemePresets
        )
    }
}


class VietnameseNameCollationTest {
    @Test
    fun latinBaseLettersAndVietnameseModifiedVowelsUseVietnameseAlphabetOrder() {
        assertEquals(true, compareVietnameseNames("a", "ă") < 0)
        assertEquals(true, compareVietnameseNames("ă", "â") < 0)
        assertEquals(true, compareVietnameseNames("â", "b") < 0)
        assertEquals(true, compareVietnameseNames("b", "z") < 0)
    }

    @Test
    fun toneMarkedNamesRemainWithinTheirVietnameseLetterGroup() {
        assertEquals(true, compareVietnameseNames("a", "á") < 0)
        assertEquals(true, compareVietnameseNames("á", "ă") < 0)
    }
}
