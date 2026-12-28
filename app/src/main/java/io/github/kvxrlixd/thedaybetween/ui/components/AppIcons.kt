package io.github.kvxrlixd.thedaybetween.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Lightweight built-in icons so the app stays dependency-free and offline. */
object AppIcons {
    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder("ArrowBack", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 13f)
                lineTo(9.5f, 17.5f)
                lineTo(19f, 7f)
            }
        }.build()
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
        ImageVector.Builder("StarOutline", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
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

    val History: ImageVector by lazy {
        ImageVector.Builder("History", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 4f)
                lineTo(19f, 4f)
                curveTo(20.1f, 4f, 21f, 4.9f, 21f, 6f)
                lineTo(21f, 18f)
                curveTo(21f, 19.1f, 20.1f, 20f, 19f, 20f)
                lineTo(5f, 20f)
                curveTo(3.9f, 20f, 3f, 19.1f, 3f, 18f)
                lineTo(3f, 6f)
                curveTo(3f, 4.9f, 3.9f, 4f, 5f, 4f)
                close()
                moveTo(3f, 9.5f)
                lineTo(21f, 9.5f)
                moveTo(8f, 2.5f)
                lineTo(8f, 5.5f)
                moveTo(16f, 2.5f)
                lineTo(16f, 5.5f)
                moveTo(8f, 14f)
                lineTo(11f, 14f)
                moveTo(14f, 14f)
                lineTo(16f, 14f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 11f)
                lineTo(17f, 11f)
                curveTo(18.1f, 11f, 19f, 11.9f, 19f, 13f)
                lineTo(19f, 19f)
                curveTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
                lineTo(7f, 21f)
                curveTo(5.9f, 21f, 5f, 20.1f, 5f, 19f)
                lineTo(5f, 13f)
                curveTo(5f, 11.9f, 5.9f, 11f, 7f, 11f)
                close()
                moveTo(8f, 11f)
                lineTo(8f, 7.5f)
                curveTo(8f, 5.01f, 9.79f, 3f, 12f, 3f)
                curveTo(14.21f, 3f, 16f, 5.01f, 16f, 7.5f)
                lineTo(16f, 11f)
            }
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder("Edit", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 20f)
                lineTo(8.5f, 19f)
                lineTo(19.5f, 8f)
                curveTo(20.3f, 7.2f, 20.3f, 5.9f, 19.5f, 5.1f)
                lineTo(18.9f, 4.5f)
                curveTo(18.1f, 3.7f, 16.8f, 3.7f, 16f, 4.5f)
                lineTo(5f, 15.5f)
                close()
                moveTo(14f, 6.5f)
                lineTo(17.5f, 10f)
            }
        }.build()
    }
}
