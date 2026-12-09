package com.metrolist.android.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Fork: the rounded top corners of Overclock's page sheet. Drawn under the solid top bar in its colour, so the
 * page below looks like a sheet with 24 dp rounded top corners.
 */
@Composable
fun SheetTopCorners(
    color: Color,
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
) {
    Canvas(modifier.fillMaxWidth().height(radius)) {
        val r = radius.toPx()
        val path =
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, size))
                addRoundRect(
                    RoundRect(
                        rect = androidx.compose.ui.geometry.Rect(Offset.Zero, Size(size.width, size.height + r)),
                        topLeft = CornerRadius(r),
                        topRight = CornerRadius(r),
                    ),
                )
            }
        // The rounded rect reaches below the canvas; keep the fill inside it.
        clipRect { drawPath(path, color) }
    }
}
