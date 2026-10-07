package cz.petlukdev.storetherating.ui.symbols

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val StarOutlined: ImageVector
    get() {
        if (_star != null) {
            return _star!!
        }
        _star =
            ImageVector.Builder(
                name = "star",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(8.85f, 16.83f)
                        lineTo(12f, 14.93f)
                        lineToRelative(3.15f, 1.93f)
                        lineToRelative(-0.82f, -3.6f)
                        lineToRelative(2.78f, -2.4f)
                        lineTo(13.45f, 10.52f)
                        lineTo(12f, 7.13f)
                        lineTo(10.55f, 10.5f)
                        lineTo(6.9f, 10.83f)
                        lineToRelative(2.78f, 2.43f)
                        lineTo(8.85f, 16.83f)
                        close()
                        moveTo(12f, 15.75f)
                        lineToRelative(-3.47f, 2.1f)
                        quadTo(8.4f, 17.9f, 8.31f, 17.89f)
                        reflectiveQuadTo(8.13f, 17.83f)
                        reflectiveQuadTo(7.98f, 17.66f)
                        reflectiveQuadToRelative(0f, -0.24f)
                        lineTo(8.9f, 13.5f)
                        lineTo(5.85f, 10.85f)
                        quadTo(5.75f, 10.77f, 5.71f, 10.66f)
                        reflectiveQuadTo(5.73f, 10.45f)
                        reflectiveQuadTo(5.85f, 10.29f)
                        reflectiveQuadTo(6.05f, 10.2f)
                        lineTo(10.08f, 9.85f)
                        lineTo(11.65f, 6.13f)
                        quadTo(11.7f, 6f, 11.79f, 5.95f)
                        reflectiveQuadTo(12f, 5.9f)
                        reflectiveQuadToRelative(0.21f, 0.05f)
                        reflectiveQuadToRelative(0.14f, 0.18f)
                        lineToRelative(1.57f, 3.72f)
                        lineToRelative(4.02f, 0.35f)
                        quadToRelative(0.13f, 0.03f, 0.2f, 0.09f)
                        reflectiveQuadToRelative(0.13f, 0.16f)
                        reflectiveQuadToRelative(0.01f, 0.21f)
                        quadToRelative(-0.04f, 0.11f, -0.14f, 0.19f)
                        lineTo(15.1f, 13.5f)
                        lineToRelative(0.93f, 3.93f)
                        quadToRelative(0.05f, 0.13f, 0f, 0.24f)
                        quadToRelative(-0.05f, 0.11f, -0.15f, 0.16f)
                        quadToRelative(-0.1f, 0.05f, -0.19f, 0.06f)
                        reflectiveQuadTo(15.48f, 17.85f)
                        lineTo(12f, 15.75f)
                        close()
                        moveToRelative(0f, -3.5f)
                        close()
                    }
                }
                .build()
        return _star!!
    }

private var _star: ImageVector? = null
