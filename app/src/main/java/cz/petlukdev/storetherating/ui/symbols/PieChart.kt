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
public val Pie_Chart: ImageVector
    get() {
        if (_pie_chart != null) {
            return _pie_chart!!
        }
        _pie_chart =
            ImageVector.Builder(
                name = "pie_chart",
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
                        moveTo(13f, 11f)
                        horizontalLineToRelative(6.95f)
                        quadTo(19.58f, 8.25f, 17.66f, 6.34f)
                        reflectiveQuadTo(13f, 4.05f)
                        verticalLineTo(11f)
                        close()
                        moveToRelative(-2f, 8.95f)
                        verticalLineTo(4.05f)
                        quadTo(7.98f, 4.42f, 5.99f, 6.69f)
                        reflectiveQuadTo(4f, 12f)
                        reflectiveQuadToRelative(1.99f, 5.31f)
                        reflectiveQuadTo(11f, 19.95f)
                        close()
                        moveToRelative(2f, 0f)
                        quadToRelative(2.75f, -0.35f, 4.68f, -2.27f)
                        reflectiveQuadTo(19.95f, 13f)
                        horizontalLineTo(13f)
                        verticalLineToRelative(6.95f)
                        close()
                        moveTo(12f, 12f)
                        close()
                        moveToRelative(0f, 10f)
                        quadTo(9.93f, 22f, 8.1f, 21.21f)
                        quadTo(6.28f, 20.43f, 4.93f, 19.08f)
                        quadTo(3.58f, 17.73f, 2.79f, 15.9f)
                        reflectiveQuadTo(2f, 12f)
                        quadTo(2f, 9.92f, 2.79f, 8.1f)
                        quadTo(3.58f, 6.27f, 4.93f, 4.93f)
                        quadTo(6.28f, 3.57f, 8.1f, 2.79f)
                        quadTo(9.93f, 2f, 12f, 2f)
                        reflectiveQuadToRelative(3.89f, 0.79f)
                        reflectiveQuadToRelative(3.17f, 2.15f)
                        reflectiveQuadToRelative(2.15f, 3.17f)
                        reflectiveQuadTo(22f, 12f)
                        quadToRelative(0f, 2.05f, -0.79f, 3.88f)
                        reflectiveQuadToRelative(-2.14f, 3.19f)
                        quadToRelative(-1.35f, 1.36f, -3.17f, 2.15f)
                        reflectiveQuadTo(12f, 22f)
                        close()
                    }
                }
                .build()
        return _pie_chart!!
    }

private var _pie_chart: ImageVector? = null
