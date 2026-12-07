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
}
