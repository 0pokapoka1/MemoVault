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
