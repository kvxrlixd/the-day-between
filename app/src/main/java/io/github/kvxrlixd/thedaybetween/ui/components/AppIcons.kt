package io.github.kvxrlixd.thedaybetween.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Lightweight built-in icons so the app stays small and dependency-free. */
object AppIcons {
    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            moveTo(19f, 12f); lineTo(5f, 12f)
            moveTo(12f, 19f); lineTo(5f, 12f); lineTo(12f, 5f)
        }
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon("ChevronLeft") {
            moveTo(15f, 6f); lineTo(9f, 12f); lineTo(15f, 18f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", width = 2.4f) {
            moveTo(5f, 13f); lineTo(9.5f, 17.5f); lineTo(19f, 7f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            moveTo(6f, 6f); lineTo(18f, 18f)
            moveTo(18f, 6f); lineTo(6f, 18f)
        }
    }

    val Home: ImageVector by lazy {
        strokeIcon("Home", width = 2f) {
            moveTo(3f, 10.5f); lineTo(12f, 3.5f); lineTo(21f, 10.5f)
            moveTo(5.5f, 9f); lineTo(5.5f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 9f)
        }
    }

    val Chart: ImageVector by lazy {
        strokeIcon("Chart", width = 2f) {
            moveTo(4f, 19f); lineTo(20f, 19f)
            moveTo(7f, 19f); lineTo(7f, 12f)
            moveTo(12f, 19f); lineTo(12f, 6f)
            moveTo(17f, 19f); lineTo(17f, 9.5f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings", width = 2f) {
            moveTo(4f, 7f); lineTo(14f, 7f)
            moveTo(18f, 7f); lineTo(20f, 7f)
            moveTo(16f, 5f); lineTo(16f, 9f)
            moveTo(4f, 12f); lineTo(7f, 12f)
            moveTo(11f, 12f); lineTo(20f, 12f)
            moveTo(9f, 10f); lineTo(9f, 14f)
            moveTo(4f, 17f); lineTo(13f, 17f)
            moveTo(17f, 17f); lineTo(20f, 17f)
            moveTo(15f, 15f); lineTo(15f, 19f)
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search", width = 2f) {
            moveTo(11f, 4f)
            curveTo(14.87f, 4f, 18f, 7.13f, 18f, 11f)
            curveTo(18f, 14.87f, 14.87f, 18f, 11f, 18f)
            curveTo(7.13f, 18f, 4f, 14.87f, 4f, 11f)
            curveTo(4f, 7.13f, 7.13f, 4f, 11f, 4f)
            close()
            moveTo(16.2f, 16.2f); lineTo(20.5f, 20.5f)
        }
    }

    val Bell: ImageVector by lazy {
        strokeIcon("Bell", width = 2f) {
            moveTo(6f, 16f)
            lineTo(6f, 10f)
            curveTo(6f, 6.69f, 8.69f, 4f, 12f, 4f)
            curveTo(15.31f, 4f, 18f, 6.69f, 18f, 10f)
            lineTo(18f, 16f)
            lineTo(20f, 18f)
            lineTo(4f, 18f)
            close()
            moveTo(10f, 20f)
            curveTo(10.5f, 21f, 13.5f, 21f, 14f, 20f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh", width = 2f) {
            moveTo(19f, 8f)
            curveTo(17.5f, 5.2f, 14.9f, 3.8f, 12f, 3.8f)
            curveTo(7.6f, 3.8f, 4f, 7.4f, 4f, 11.8f)
            curveTo(4f, 16.2f, 7.6f, 19.8f, 12f, 19.8f)
            curveTo(15.8f, 19.8f, 19f, 17.1f, 19.7f, 13.5f)
            moveTo(19.5f, 4.5f); lineTo(19.5f, 8.5f); lineTo(15.5f, 8.5f)
        }
    }

    val Copy: ImageVector by lazy {
        strokeIcon("Copy", width = 1.9f) {
            moveTo(9f, 9f); lineTo(19f, 9f); lineTo(19f, 20f); lineTo(9f, 20f); close()
            moveTo(15f, 9f); lineTo(15f, 5f); lineTo(5f, 5f); lineTo(5f, 16f); lineTo(9f, 16f)
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash", width = 1.9f) {
            moveTo(5f, 7f); lineTo(19f, 7f)
            moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
            moveTo(7f, 7f); lineTo(8f, 20f); lineTo(16f, 20f); lineTo(17f, 7f)
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download", width = 2f) {
            moveTo(12f, 4f); lineTo(12f, 15f)
            moveTo(7.5f, 10.5f); lineTo(12f, 15f); lineTo(16.5f, 10.5f)
            moveTo(5f, 19.5f); lineTo(19f, 19.5f)
        }
    }

    val Upload: ImageVector by lazy {
        strokeIcon("Upload", width = 2f) {
            moveTo(12f, 15f); lineTo(12f, 4f)
            moveTo(7.5f, 8.5f); lineTo(12f, 4f); lineTo(16.5f, 8.5f)
            moveTo(5f, 19.5f); lineTo(19f, 19.5f)
        }
    }

    val ListView: ImageVector by lazy {
        strokeIcon("ListView", width = 2f) {
            moveTo(5f, 7f); lineTo(19f, 7f)
            moveTo(5f, 12f); lineTo(19f, 12f)
            moveTo(5f, 17f); lineTo(19f, 17f)
        }
    }

    val GridView: ImageVector by lazy {
        strokeIcon("GridView", width = 1.9f) {
            moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
            moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
            moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
            moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
        }
    }

    val StarFilled: ImageVector by lazy {
        ImageVector.Builder("StarFilled", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 2.8f)
                lineTo(14.8f, 8.6f)
                lineTo(21.2f, 9.5f)
                lineTo(16.6f, 14f)
                lineTo(17.7f, 20.4f)
                lineTo(12f, 17.3f)
                lineTo(6.3f, 20.4f)
                lineTo(7.4f, 14f)
                lineTo(2.8f, 9.5f)
                lineTo(9.2f, 8.6f)
                close()
            }
        }.build()
    }

    val StarOutline: ImageVector by lazy {
        strokeIcon("StarOutline", width = 1.9f) {
            moveTo(12f, 2.8f)
            lineTo(14.8f, 8.6f)
            lineTo(21.2f, 9.5f)
            lineTo(16.6f, 14f)
            lineTo(17.7f, 20.4f)
            lineTo(12f, 17.3f)
            lineTo(6.3f, 20.4f)
            lineTo(7.4f, 14f)
            lineTo(2.8f, 9.5f)
            lineTo(9.2f, 8.6f)
            close()
        }
    }

    val History: ImageVector by lazy {
        strokeIcon("History", width = 2f) {
            moveTo(5f, 4f); lineTo(19f, 4f)
            curveTo(20.1f, 4f, 21f, 4.9f, 21f, 6f)
            lineTo(21f, 18f)
            curveTo(21f, 19.1f, 20.1f, 20f, 19f, 20f)
            lineTo(5f, 20f)
            curveTo(3.9f, 20f, 3f, 19.1f, 3f, 18f)
            lineTo(3f, 6f)
            curveTo(3f, 4.9f, 3.9f, 4f, 5f, 4f)
            close()
            moveTo(3f, 9.5f); lineTo(21f, 9.5f)
            moveTo(8f, 2.5f); lineTo(8f, 5.5f)
            moveTo(16f, 2.5f); lineTo(16f, 5.5f)
        }
    }



    val Fingerprint: ImageVector by lazy {
        strokeIcon("Fingerprint", width = 1.9f) {
            moveTo(12f, 3.5f)
            curveTo(7.5f, 3.5f, 4.5f, 6.8f, 4.5f, 11.2f)
            moveTo(19.5f, 11.2f)
            curveTo(19.5f, 6.8f, 16.5f, 3.5f, 12f, 3.5f)
            moveTo(7.5f, 18.5f)
            curveTo(7.2f, 16.5f, 7f, 14f, 7f, 11.2f)
            curveTo(7f, 8.2f, 9.2f, 6.2f, 12f, 6.2f)
            curveTo(14.8f, 6.2f, 17f, 8.2f, 17f, 11.2f)
            curveTo(17f, 13.5f, 16.8f, 15.6f, 16.4f, 17.4f)
            moveTo(10f, 19.8f)
            curveTo(9.7f, 17f, 9.5f, 14.2f, 9.5f, 11.2f)
            curveTo(9.5f, 9.7f, 10.6f, 8.7f, 12f, 8.7f)
            curveTo(13.4f, 8.7f, 14.5f, 9.7f, 14.5f, 11.2f)
            curveTo(14.5f, 13.5f, 14.2f, 16f, 13.5f, 18.8f)
            moveTo(12f, 11.5f)
            curveTo(12f, 14.2f, 11.8f, 17f, 11.4f, 20.2f)
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock", width = 2f) {
            moveTo(7f, 11f); lineTo(17f, 11f)
            curveTo(18.1f, 11f, 19f, 11.9f, 19f, 13f)
            lineTo(19f, 19f)
            curveTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
            lineTo(7f, 21f)
            curveTo(5.9f, 21f, 5f, 20.1f, 5f, 19f)
            lineTo(5f, 13f)
            curveTo(5f, 11.9f, 5.9f, 11f, 7f, 11f)
            close()
            moveTo(8f, 11f); lineTo(8f, 7.5f)
            curveTo(8f, 5.01f, 9.79f, 3f, 12f, 3f)
            curveTo(14.21f, 3f, 16f, 5.01f, 16f, 7.5f)
            lineTo(16f, 11f)
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("Edit", width = 2f) {
            moveTo(4f, 20f)
            lineTo(8.5f, 19f)
            lineTo(19.5f, 8f)
            curveTo(20.3f, 7.2f, 20.3f, 5.9f, 19.5f, 5.1f)
            lineTo(18.9f, 4.5f)
            curveTo(18.1f, 3.7f, 16.8f, 3.7f, 16f, 4.5f)
            lineTo(5f, 15.5f)
            close()
            moveTo(14f, 6.5f); lineTo(17.5f, 10f)
        }
    }

    private fun strokeIcon(
        name: String,
        width: Float = 2.1f,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()
}
