package com.memovault.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lucide-style 24dp outline vectors for MemoVault.
 * Paths are bundled locally; tint is supplied by the caller.
 */
internal object LucideIcons {
    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(block).build()

    private fun androidx.compose.ui.graphics.vector.PathBuilder.circle(cx: Float, cy: Float, radius: Float) {
        val k = radius * 0.5522848f
        moveTo(cx + radius, cy)
        curveTo(cx + radius, cy + k, cx + k, cy + radius, cx, cy + radius)
        curveTo(cx - k, cy + radius, cx - radius, cy + k, cx - radius, cy)
        curveTo(cx - radius, cy - k, cx - k, cy - radius, cx, cy - radius)
        curveTo(cx + k, cy - radius, cx + radius, cy - k, cx + radius, cy)
        close()
    }

    private fun androidx.compose.ui.graphics.vector.PathBuilder.roundedRect(left: Float, top: Float, width: Float, height: Float, radius: Float) {
        moveTo(left + radius, top)
        lineTo(left + width - radius, top)
        curveTo(left + width - radius / 2, top, left + width, top + radius / 2, left + width, top + radius)
        lineTo(left + width, top + height - radius)
        curveTo(left + width, top + height - radius / 2, left + width - radius / 2, top + height, left + width - radius, top + height)
        lineTo(left + radius, top + height)
        curveTo(left + radius / 2, top + height, left, top + height - radius / 2, left, top + height - radius)
        lineTo(left, top + radius)
        curveTo(left, top + radius / 2, left + radius / 2, top, left + radius, top)
        close()
    }

    private fun ImageVector.Builder.strokePath(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    val ArrowLeft = icon("arrow-left") {
        strokePath {
            moveTo(12f, 19f); lineTo(5f, 12f); lineTo(12f, 5f)
            moveTo(19f, 12f); lineTo(5f, 12f)
        }
    }

    val ChevronDown = icon("chevron-down") {
        strokePath { moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f) }
    }

    val Image = icon("image") {
        strokePath {
            roundedRect(3f, 3f, 18f, 18f, 2f)
            circle(9f, 9f, 2f)
            moveTo(21f, 15f); lineTo(17.914f, 11.914f)
            curveTo(17.133f, 11.133f, 15.867f, 11.133f, 15.086f, 11.914f)
            lineTo(6f, 21f)
        }
    }

    val Save = icon("save") {
        strokePath {
            moveTo(15.2f, 3f)
            curveTo(15.73f, 3f, 16.24f, 3.21f, 16.6f, 3.6f)
            lineTo(20.4f, 7.4f)
            curveTo(20.79f, 7.76f, 21f, 8.27f, 21f, 8.8f)
            lineTo(21f, 19f); curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
            lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
            lineTo(3f, 5f); curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f); close()
            moveTo(17f, 21f); lineTo(17f, 14f); curveTo(17f, 13.45f, 16.55f, 13f, 16f, 13f)
            lineTo(8f, 13f); curveTo(7.45f, 13f, 7f, 13.45f, 7f, 14f)
            lineTo(7f, 21f)
            moveTo(7f, 3f); lineTo(7f, 7f); curveTo(7f, 7.55f, 7.45f, 8f, 8f, 8f)
            lineTo(15f, 8f)
        }
    }

    val Undo2 = icon("undo-2") {
        strokePath {
            moveTo(9f, 14f); lineTo(4f, 9f); lineTo(9f, 4f)
            moveTo(4f, 9f); horizontalLineTo(14.5f)
            curveTo(17.54f, 9f, 20f, 11.46f, 20f, 14.5f)
            curveTo(20f, 17.54f, 17.54f, 20f, 14.5f, 20f)
            horizontalLineTo(11f)
        }
    }

    val Redo2 = icon("redo-2") {
        strokePath {
            moveTo(15f, 14f); lineTo(20f, 9f); lineTo(15f, 4f)
            moveTo(20f, 9f); horizontalLineTo(9.5f)
            curveTo(6.46f, 9f, 4f, 11.46f, 4f, 14.5f)
            curveTo(4f, 17.54f, 6.46f, 20f, 9.5f, 20f)
            horizontalLineTo(13f)
        }
    }

    val Pencil = icon("pencil") {
        strokePath {
            moveTo(21.174f, 6.812f)
            curveTo(22.25f, 5.736f, 22.25f, 3.987f, 21.174f, 2.911f)
            curveTo(20.098f, 1.835f, 18.349f, 1.835f, 17.273f, 2.911f)
            lineTo(3.842f, 16.174f)
            curveTo(3.57f, 16.446f, 3.37f, 16.784f, 3.26f, 17.155f)
            lineTo(2.021f, 21.356f)
            curveTo(1.92f, 21.7f, 2.24f, 22.02f, 2.584f, 21.919f)
            lineTo(6.937f, 20.599f)
            curveTo(7.3f, 20.49f, 7.63f, 20.29f, 7.9f, 20.02f)
            lineTo(21.174f, 6.812f)
            moveTo(15f, 5f); lineTo(19f, 9f)
        }
    }

    val Search = icon("search") {
        strokePath {
            moveTo(21f, 21f); lineTo(16.66f, 16.66f)
            circle(11f, 11f, 8f)
        }
    }

    val Palette = icon("palette") {
        strokePath {
            moveTo(12f, 2f)
            curveTo(6.5f, 2f, 2f, 6.5f, 2f, 12f)
            curveTo(2f, 17.5f, 6.5f, 22f, 12f, 22f)
            curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f)
            curveTo(14f, 19.4f, 13.7f, 18.8f, 13.3f, 18.4f)
            curveTo(12.9f, 18f, 12.7f, 17.5f, 12.7f, 17f)
            curveTo(12.7f, 15.9f, 13.6f, 15f, 14.7f, 15f)
            lineTo(17f, 15f)
            curveTo(19.8f, 15f, 22f, 12.8f, 22f, 10f)
            curveTo(22f, 5.6f, 17.5f, 2f, 12f, 2f)
        }
        strokePath {
            circle(7.5f, 11f, 0.7f)
            circle(10f, 6.8f, 0.7f)
            circle(15.2f, 7.5f, 0.7f)
            circle(18f, 11f, 0.7f)
        }
    }

    val MoreVertical = icon("ellipsis-vertical") {
        strokePath {
            circle(12f, 5f, 1f)
            circle(12f, 12f, 1f)
            circle(12f, 19f, 1f)
        }
    }

    val Folder = icon("folder") {
        strokePath {
            moveTo(20f, 20f); horizontalLineTo(4f)
            curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(5f); curveTo(2f, 3.9f, 2.9f, 3f, 4f, 3f)
            horizontalLineTo(9f); lineTo(11f, 6f); horizontalLineTo(20f)
            curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f); verticalLineTo(18f)
            curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
        }
    }

    val FolderOpen = icon("folder-open") {
        strokePath {
            moveTo(3f, 7f); verticalLineTo(5f)
            curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
            horizontalLineTo(9f); lineTo(11f, 6f); horizontalLineTo(19f)
            curveTo(20.1f, 6f, 21f, 6.9f, 21f, 8f); verticalLineTo(11f)
            moveTo(2.4f, 17.5f); lineTo(4.1f, 12.7f)
            curveTo(4.4f, 11.7f, 5.3f, 11f, 6.3f, 11f)
            horizontalLineTo(20f)
            curveTo(21.4f, 11f, 22.3f, 12.4f, 21.7f, 13.7f)
            lineTo(19.6f, 18.3f)
            curveTo(19.2f, 19.3f, 18.3f, 20f, 17.2f, 20f)
            horizontalLineTo(4.3f)
            curveTo(2.9f, 20f, 1.9f, 18.8f, 2.4f, 17.5f)
        }
    }

    val FolderCheck = icon("folder-check") {
        strokePath {
            moveTo(20f, 20f); horizontalLineTo(4f)
            curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(5f); curveTo(2f, 3.9f, 2.9f, 3f, 4f, 3f)
            horizontalLineTo(9f); lineTo(11f, 6f); horizontalLineTo(20f)
            curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f); verticalLineTo(18f)
            curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
            moveTo(8f, 13f); lineTo(11f, 16f); lineTo(16f, 11f)
        }
    }

    val FolderHeart = icon("folder-heart") {
        strokePath {
            moveTo(20f, 20f); horizontalLineTo(4f)
            curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(5f); curveTo(2f, 3.9f, 2.9f, 3f, 4f, 3f)
            horizontalLineTo(9f); lineTo(11f, 6f); horizontalLineTo(20f)
            curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f); verticalLineTo(18f)
            curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
            moveTo(12f, 16f)
            curveTo(8.8f, 13.7f, 9.4f, 11f, 11.3f, 11f)
            curveTo(12.1f, 11f, 12.6f, 11.5f, 13f, 12f)
            curveTo(13.4f, 11.5f, 13.9f, 11f, 14.7f, 11f)
            curveTo(16.6f, 11f, 17.2f, 13.7f, 14f, 16f)
            lineTo(13f, 16.8f); close()
        }
    }

    val File = icon("file") {
        strokePath {
            moveTo(14f, 2f); horizontalLineTo(6f)
            curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
            curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(8f)
            lineTo(14f, 2f); close()
            moveTo(14f, 2f); verticalLineTo(8f); horizontalLineTo(20f)
        }
    }

    val FileText = icon("file-text") {
        strokePath {
            moveTo(14f, 2f); horizontalLineTo(6f)
            curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
            curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(8f)
            lineTo(14f, 2f); close()
            moveTo(14f, 2f); verticalLineTo(8f); horizontalLineTo(20f)
            moveTo(8f, 13f); horizontalLineTo(16f)
            moveTo(8f, 17f); horizontalLineTo(16f)
            moveTo(8f, 9f); horizontalLineTo(10f)
        }
    }

    val Notebook = icon("notebook") {
        strokePath {
            moveTo(2f, 6f); horizontalLineTo(4f)
            moveTo(2f, 10f); horizontalLineTo(4f)
            moveTo(2f, 14f); horizontalLineTo(4f)
            moveTo(2f, 18f); horizontalLineTo(4f)
            moveTo(6f, 2f); horizontalLineTo(19f)
            curveTo(20.1f, 2f, 21f, 2.9f, 21f, 4f); verticalLineTo(20f)
            curveTo(21f, 21.1f, 20.1f, 22f, 19f, 22f); horizontalLineTo(6f)
            curveTo(4.9f, 22f, 4f, 21.1f, 4f, 20f); verticalLineTo(4f)
            curveTo(4f, 2.9f, 4.9f, 2f, 6f, 2f)
            moveTo(8f, 7f); horizontalLineTo(17f)
            moveTo(8f, 11f); horizontalLineTo(17f)
            moveTo(8f, 15f); horizontalLineTo(15f)
        }
    }

    val NotebookPen = icon("notebook-pen") {
        strokePath {
            moveTo(2f, 6f); horizontalLineTo(4f)
            moveTo(2f, 10f); horizontalLineTo(4f)
            moveTo(2f, 14f); horizontalLineTo(4f)
            moveTo(2f, 18f); horizontalLineTo(4f)
            moveTo(6f, 2f); horizontalLineTo(17f)
            curveTo(18.1f, 2f, 19f, 2.9f, 19f, 4f); verticalLineTo(11f)
            moveTo(4f, 4f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(14f)
            moveTo(8f, 7f); horizontalLineTo(15f)
            moveTo(8f, 11f); horizontalLineTo(14f)
            moveTo(8f, 15f); horizontalLineTo(11f)
            moveTo(15f, 19f); lineTo(20.5f, 13.5f)
            curveTo(21.2f, 12.8f, 22.2f, 12.8f, 22.9f, 13.5f)
            curveTo(23.6f, 14.2f, 23.6f, 15.2f, 22.9f, 15.9f)
            lineTo(17.4f, 21.4f); lineTo(14f, 22f); close()
        }
    }

    val ClipboardList = icon("clipboard-list") {
        strokePath {
            moveTo(9f, 5f); horizontalLineTo(7f)
            curveTo(5.9f, 5f, 5f, 5.9f, 5f, 7f); verticalLineTo(20f)
            curveTo(5f, 21.1f, 5.9f, 22f, 7f, 22f); horizontalLineTo(17f)
            curveTo(18.1f, 22f, 19f, 21.1f, 19f, 20f); verticalLineTo(7f)
            curveTo(19f, 5.9f, 18.1f, 5f, 17f, 5f); horizontalLineTo(15f)
            moveTo(9f, 5f); curveTo(9f, 3.9f, 9.9f, 3f, 11f, 3f)
            horizontalLineTo(13f); curveTo(14.1f, 3f, 15f, 3.9f, 15f, 5f)
            verticalLineTo(7f); horizontalLineTo(9f); close()
            moveTo(9f, 12f); horizontalLineTo(15f)
            moveTo(9f, 16f); horizontalLineTo(15f)
        }
    }

    val StickyNote = icon("sticky-note") {
        strokePath {
            moveTo(5f, 3f); horizontalLineTo(19f)
            curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f); verticalLineTo(15f)
            lineTo(15f, 21f); horizontalLineTo(5f)
            curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f); verticalLineTo(5f)
            curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
            moveTo(15f, 21f); verticalLineTo(15f); horizontalLineTo(21f)
        }
    }

    val FilePenLine = icon("file-pen-line") {
        strokePath {
            moveTo(12f, 2f); horizontalLineTo(6f)
            curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(11f)
            moveTo(14f, 2f); verticalLineTo(8f); horizontalLineTo(20f)
            moveTo(14f, 2f); lineTo(20f, 8f)
            moveTo(12f, 18f); lineTo(18.5f, 11.5f)
            curveTo(19.3f, 10.7f, 20.3f, 10.7f, 21.1f, 11.5f)
            curveTo(21.9f, 12.3f, 21.9f, 13.3f, 21.1f, 14.1f)
            lineTo(14.6f, 20.6f); lineTo(11f, 21f); close()
        }
    }

    private fun folderVariant(name: String, variant: Int): ImageVector = icon(name) {
        strokePath {
            moveTo(20f, 20f); horizontalLineTo(4f)
            curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(5f); curveTo(2f, 3.9f, 2.9f, 3f, 4f, 3f)
            horizontalLineTo(9f); lineTo(11f, 6f); horizontalLineTo(20f)
            curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f); verticalLineTo(18f)
            curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
        }
        when (variant) {
            1 -> strokePath { moveTo(12f, 13f); lineTo(14.5f, 15.5f); lineTo(19f, 11f) }
            2 -> strokePath {
                moveTo(15f, 17f)
                curveTo(11.8f, 14.7f, 12.4f, 12f, 14.3f, 12f)
                curveTo(15.1f, 12f, 15.6f, 12.5f, 16f, 13f)
                curveTo(16.4f, 12.5f, 16.9f, 12f, 17.7f, 12f)
                curveTo(19.6f, 12f, 20.2f, 14.7f, 17f, 17f); close()
            }
            3 -> strokePath { moveTo(16f, 11f); verticalLineTo(17f); moveTo(13f, 14f); horizontalLineTo(19f) }
            4 -> strokePath { moveTo(13f, 14f); horizontalLineTo(19f) }
            5 -> strokePath { moveTo(13f, 11f); lineTo(19f, 17f); moveTo(19f, 11f); lineTo(13f, 17f) }
            6 -> strokePath {
                roundedRect(13f, 13f, 7f, 6f, 1f)
                moveTo(15f, 13f); verticalLineTo(11.5f)
                curveTo(15f, 9.2f, 18f, 9.2f, 18f, 11.5f); verticalLineTo(13f)
            }
            7 -> strokePath { circle(14f, 14f, 2f); moveTo(16f, 14f); horizontalLineTo(21f); verticalLineTo(16f); moveTo(19f, 14f); verticalLineTo(16f) }
            8 -> strokePath { circle(15f, 13f, 3f); moveTo(17.2f, 15.2f); lineTo(20f, 18f) }
            9 -> strokePath {
                circle(16f, 14f, 2f)
                moveTo(16f, 10f); verticalLineTo(11f); moveTo(16f, 17f); verticalLineTo(18f)
                moveTo(12f, 14f); horizontalLineTo(13f); moveTo(19f, 14f); horizontalLineTo(20f)
                moveTo(13.2f, 11.2f); lineTo(14f, 12f); moveTo(18f, 16f); lineTo(18.8f, 16.8f)
            }
            10 -> strokePath {
                circle(16f, 14f, 4f); moveTo(16f, 11.5f); verticalLineTo(14f); lineTo(18f, 15.2f)
            }
            11 -> strokePath { moveTo(14f, 12f); lineTo(11f, 15f); lineTo(14f, 18f); moveTo(18f, 12f); lineTo(21f, 15f); lineTo(18f, 18f) }
            12 -> strokePath {
                moveTo(14f, 11f); verticalLineTo(18f); moveTo(14f, 13f); lineTo(18f, 11f)
                moveTo(14f, 15f); lineTo(18f, 18f); circle(14f, 10f, 1f); circle(18f, 11f, 1f); circle(18f, 18f, 1f)
            }
            13 -> strokePath {
                moveTo(16f, 11f); verticalLineTo(18f); moveTo(16f, 14f); horizontalLineTo(19f)
                moveTo(16f, 14f); horizontalLineTo(13f); circle(16f, 10f, 1f); circle(13f, 14f, 1f); circle(19f, 14f, 1f); circle(16f, 19f, 1f)
            }
            14 -> strokePath {
                moveTo(13f, 13f); curveTo(13f, 10f, 18f, 10f, 19f, 13f)
                moveTo(19f, 13f); lineTo(19f, 10f); moveTo(19f, 13f); lineTo(16f, 13f)
                moveTo(19f, 16f); curveTo(19f, 19f, 14f, 19f, 13f, 16f)
                moveTo(13f, 16f); lineTo(13f, 19f); moveTo(13f, 16f); lineTo(16f, 16f)
            }
            15 -> strokePath { moveTo(16f, 18f); verticalLineTo(11f); moveTo(13f, 14f); lineTo(16f, 11f); lineTo(19f, 14f) }
            16 -> strokePath { moveTo(16f, 11f); verticalLineTo(18f); moveTo(13f, 15f); lineTo(16f, 18f); lineTo(19f, 15f) }
            17 -> strokePath {
                roundedRect(13f, 12f, 7f, 6f, 1f)
                moveTo(13f, 14f); horizontalLineTo(20f); moveTo(16.5f, 12f); verticalLineTo(15f)
            }
            18 -> strokePath { circle(14f, 13f, 1f); circle(18f, 13f, 1f); circle(16f, 17f, 1f) }
            19 -> strokePath { moveTo(13f, 18f); lineTo(19f, 12f); lineTo(21f, 14f); lineTo(15f, 20f); lineTo(12f, 21f); close() }
            20 -> strokePath { moveTo(14f, 11f); verticalLineTo(19f); lineTo(17f, 17f); lineTo(20f, 19f); verticalLineTo(11f) }
        }
    }

    private fun fileVariant(name: String, variant: Int): ImageVector = icon(name) {
        strokePath {
            moveTo(14f, 2f); horizontalLineTo(6f)
            curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
            curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
            curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(8f)
            lineTo(14f, 2f); close()
            moveTo(14f, 2f); verticalLineTo(8f); horizontalLineTo(20f)
        }
        when (variant) {
            1 -> strokePath { moveTo(12f, 13f); verticalLineTo(19f); moveTo(9f, 16f); horizontalLineTo(15f) }
            2 -> strokePath { moveTo(8f, 15f); lineTo(11f, 18f); lineTo(17f, 12f) }
            3 -> strokePath { moveTo(9f, 13f); lineTo(16f, 20f); moveTo(16f, 13f); lineTo(9f, 20f) }
            4 -> strokePath { circle(14f, 15f, 4f); moveTo(14f, 12.5f); verticalLineTo(15f); lineTo(16f, 16f) }
            5 -> strokePath { circle(13f, 15f, 3f); moveTo(15.2f, 17.2f); lineTo(18f, 20f) }
            6 -> strokePath { moveTo(9f, 13f); lineTo(12f, 16f); lineTo(9f, 19f); moveTo(16f, 13f); lineTo(13f, 16f); lineTo(16f, 19f) }
            7 -> strokePath { moveTo(10f, 14f); curveTo(8f, 12f, 11f, 10f, 13f, 12f); curveTo(15f, 10f, 18f, 12f, 16f, 14f); lineTo(13f, 18f); close() }
            8 -> strokePath {
                moveTo(9f, 15f); lineTo(11f, 13f); lineTo(13f, 15f); lineTo(15f, 13f); lineTo(17f, 15f)
                moveTo(9f, 18f); horizontalLineTo(17f)
            }
            9 -> strokePath {
                roundedRect(9f, 13f, 8f, 6f, 1f)
                moveTo(12f, 13f); lineTo(12f, 16f); lineTo(14f, 14.5f); lineTo(16f, 16f); verticalLineTo(13f)
            }
            10 -> strokePath {
                moveTo(10f, 14f); lineTo(17f, 14f); moveTo(10f, 17f); lineTo(17f, 17f)
                moveTo(10f, 20f); lineTo(17f, 20f)
            }
            11 -> strokePath {
                roundedRect(9f, 13f, 8f, 6f, 1f)
                moveTo(9f, 15f); horizontalLineTo(17f); moveTo(13f, 13f); verticalLineTo(16f)
            }
            12 -> strokePath {
                roundedRect(10f, 14f, 7f, 5f, 1f)
                moveTo(12f, 14f); verticalLineTo(12f); curveTo(12f, 9f, 16f, 9f, 16f, 12f); verticalLineTo(14f)
            }
            13 -> strokePath { circle(12f, 14f, 2f); moveTo(14f, 14f); horizontalLineTo(19f); verticalLineTo(16f); moveTo(17f, 14f); verticalLineTo(16f) }
            14 -> strokePath {
                moveTo(12f, 19f); curveTo(8f, 16f, 9f, 12f, 12f, 13f)
                curveTo(13f, 10f, 18f, 11f, 17f, 15f); curveTo(17f, 18f, 14f, 19f, 12f, 19f); close()
            }
            15 -> strokePath { moveTo(9f, 19f); verticalLineTo(15f); moveTo(13f, 19f); verticalLineTo(11f); moveTo(17f, 19f); verticalLineTo(13f); moveTo(8f, 19f); horizontalLineTo(19f) }
            16 -> strokePath {
                moveTo(9f, 13f); horizontalLineTo(17f); moveTo(9f, 16f); horizontalLineTo(17f); moveTo(9f, 19f); horizontalLineTo(17f)
                moveTo(12f, 12f); verticalLineTo(20f); moveTo(15f, 12f); verticalLineTo(20f)
            }
            17 -> strokePath { circle(13f, 15f, 3f); moveTo(13f, 13f); verticalLineTo(15f); moveTo(13f, 17f); verticalLineTo(17.1f) }
            18 -> strokePath {
                moveTo(11f, 13f); curveTo(9f, 13f, 9f, 18f, 11f, 18f)
                moveTo(16f, 13f); curveTo(18f, 13f, 18f, 18f, 16f, 18f)
                moveTo(13f, 16f); lineTo(14f, 15f); lineTo(15f, 16f)
            }
        }
    }

    val FolderPlus = folderVariant("folder-plus", 3)
    val FolderMinus = folderVariant("folder-minus", 4)
    val FolderX = folderVariant("folder-x", 5)
    val FolderLock = folderVariant("folder-lock", 6)
    val FolderKey = folderVariant("folder-key", 7)
    val FolderSearch = folderVariant("folder-search", 8)
    val FolderCog = folderVariant("folder-cog", 9)
    val FolderClock = folderVariant("folder-clock", 10)
    val FolderCode = folderVariant("folder-code", 11)
    val FolderGit = folderVariant("folder-git", 12)
    val FolderTree = folderVariant("folder-tree", 13)
    val FolderSync = folderVariant("folder-sync", 14)
    val FolderUp = folderVariant("folder-up", 15)
    val FolderDown = folderVariant("folder-down", 16)
    val FolderArchive = folderVariant("folder-archive", 17)
    val FolderDot = folderVariant("folder-dot", 18)
    val FolderPen = folderVariant("folder-pen", 19)
    val FolderBookmark = folderVariant("folder-bookmark", 20)
    val FolderInput = folderVariant("folder-input", 16)
    val FolderOutput = folderVariant("folder-output", 15)

    val FilePlus = fileVariant("file-plus", 1)
    val FileCheck = fileVariant("file-check", 2)
    val FileX = fileVariant("file-x", 3)
    val FileClock = fileVariant("file-clock", 4)
    val FileSearch = fileVariant("file-search", 5)
    val FileCode = fileVariant("file-code", 6)
    val FileHeart = fileVariant("file-heart", 7)
    val FileAudio = fileVariant("file-audio", 8)
    val FileVideo = fileVariant("file-video", 9)
    val FileTextLines = fileVariant("file-text-lines", 10)
    val FileArchive = fileVariant("file-archive", 11)
    val FileLock = fileVariant("file-lock", 12)
    val FileKey = fileVariant("file-key", 13)
    val FileImage = fileVariant("file-image", 14)
    val FileChart = fileVariant("file-chart-column", 15)
    val FileSpreadsheet = fileVariant("file-spreadsheet", 16)
    val FileQuestion = fileVariant("file-question", 17)
    val FileJson = fileVariant("file-json", 18)

}
