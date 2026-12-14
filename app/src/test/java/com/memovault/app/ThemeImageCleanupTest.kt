package com.memovault.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ThemeImageCleanupTest {
    @Test
    fun cleanupDeletesOnlyImagesNotReferencedByDocumentsOrSavedThemes() {
        val base = Files.createTempDirectory("memovault-theme-cleanup").toFile()
        try {
            val themes = File(base, "themes").apply { mkdirs() }
            val documentTheme = File(themes, "theme_100.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }
            val savedTheme = File(themes, "theme_200.jpg").apply { writeBytes(byteArrayOf(4, 5, 6)) }
            val orphan = File(themes, "theme_300.jpg").apply { writeBytes(byteArrayOf(7, 8, 9)) }
            val unrelatedImage = File(themes, "profile.jpg").apply { writeBytes(byteArrayOf(10)) }
            val unrelatedFile = File(themes, "theme_backup.png").apply { writeBytes(byteArrayOf(11)) }

            val preferenceValues = listOf(
                "Photo|${documentTheme.absolutePath}|#112233",
                "Default\nPhoto|${savedTheme.absolutePath}|#445566"
            )

            assertEquals(1, cleanupOrphanedThemeImages(themes, preferenceValues))

            assertTrue(documentTheme.exists())
            assertTrue(savedTheme.exists())
            assertFalse(orphan.exists())
            assertTrue(unrelatedImage.exists())
            assertTrue(unrelatedFile.exists())
            assertEquals(0, cleanupOrphanedThemeImages(themes, preferenceValues))
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun cleanupIgnoresMalformedReferencesAndFilesOutsideThemeDirectory() {
        val base = Files.createTempDirectory("memovault-theme-cleanup-boundary").toFile()
        try {
            val themes = File(base, "themes").apply { mkdirs() }
            val orphan = File(themes, "theme_400.jpg").apply { writeBytes(byteArrayOf(1)) }
            val outside = File(base, "theme_500.jpg").apply { writeBytes(byteArrayOf(2)) }

            val preferenceValues = listOf(
                "Photo|${outside.absolutePath}|#445566",
                "not-a-theme-value"
            )

            assertEquals(1, cleanupOrphanedThemeImages(themes, preferenceValues))
            assertFalse(orphan.exists())
            assertTrue(outside.exists())
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun cleanupAbortsWhenAnyPhotoReferenceCannotBeVerified() {
        val base = Files.createTempDirectory("memovault-theme-cleanup-uncertain").toFile()
        try {
            val themes = File(base, "themes").apply { mkdirs() }
            val possibleOrphan = File(themes, "theme_600.jpg").apply { writeBytes(byteArrayOf(1)) }

            val preferenceValues = listOf(
                "Photo|relative/theme_600.jpg|#112233"
            )

            assertEquals(0, cleanupOrphanedThemeImages(themes, preferenceValues))
            assertTrue(possibleOrphan.exists())
        } finally {
            base.deleteRecursively()
        }
    }

    @Test
    fun cleanupDoesNothingWhenThemeDirectoryDoesNotExist() {
        val base = Files.createTempDirectory("memovault-theme-cleanup-missing").toFile()
        try {
            assertEquals(0, cleanupOrphanedThemeImages(File(base, "missing"), emptyList()))
        } finally {
            base.deleteRecursively()
        }
    }
}
