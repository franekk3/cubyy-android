package com.cubyy.timer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PuzzleSymbol(eventId: String, modifier: Modifier = Modifier) {
    val symbolColor = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = modifier.fillMaxSize()) {
        val side = minOf(size.width, size.height) * 0.72f
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f
        val right = left + side
        val bottom = top + side
        val center = Offset(size.width / 2f, size.height / 2f)
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)

        fun polygon(points: List<Offset>, close: Boolean = true) {
            if (points.isEmpty()) return
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
                if (close) close()
            }
            drawPath(path, symbolColor, style = stroke)
        }

        fun drawCube(divisions: Int) {
            val inset = side * 0.045f
            drawRoundRect(
                color = symbolColor,
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(side, side),
                cornerRadius = CornerRadius(side * 0.09f, side * 0.09f),
                style = stroke
            )
            for (index in 1 until divisions) {
                val fraction = index.toFloat() / divisions
                val x = left + side * fraction
                val y = top + side * fraction
                drawLine(symbolColor, Offset(x, top + inset), Offset(x, bottom - inset), stroke.width, cap = StrokeCap.Round)
                drawLine(symbolColor, Offset(left + inset, y), Offset(right - inset, y), stroke.width, cap = StrokeCap.Round)
            }
        }

        fun triangleGrid(apex: Offset, lowerLeft: Offset, lowerRight: Offset, divisions: Int) {
            polygon(listOf(apex, lowerRight, lowerLeft))
            fun point(apexWeight: Int, rightWeight: Int, leftWeight: Int): Offset {
                val divisor = divisions.toFloat()
                return Offset(
                    (apex.x * apexWeight + lowerRight.x * rightWeight + lowerLeft.x * leftWeight) / divisor,
                    (apex.y * apexWeight + lowerRight.y * rightWeight + lowerLeft.y * leftWeight) / divisor
                )
            }
            for (fixed in 1 until divisions) {
                val remaining = divisions - fixed
                drawLine(symbolColor, point(fixed, 0, remaining), point(fixed, remaining, 0), stroke.width)
                drawLine(symbolColor, point(0, fixed, remaining), point(remaining, fixed, 0), stroke.width)
                drawLine(symbolColor, point(0, remaining, fixed), point(remaining, 0, fixed), stroke.width)
            }
        }

        when {
            eventId.startsWith("222") -> drawCube(2)
            eventId.startsWith("333") -> drawCube(3)
            eventId.startsWith("444") -> drawCube(4)
            eventId.startsWith("555") -> drawCube(5)
            eventId.startsWith("666") -> drawCube(6)
            eventId.startsWith("777") -> drawCube(7)
            eventId == "clock" -> {
                val radius = side * 0.47f
                drawCircle(symbolColor, radius, center, style = stroke)
                for (row in -1..1) for (column in -1..1) {
                    val dialCenter = Offset(
                        center.x + column * radius * 0.48f,
                        center.y + row * radius * 0.48f
                    )
                    val dialRadius = radius * 0.12f
                    drawCircle(symbolColor, dialRadius, dialCenter, style = stroke)
                    drawLine(
                        symbolColor,
                        dialCenter,
                        Offset(dialCenter.x + dialRadius * 0.55f, dialCenter.y - dialRadius * 0.55f),
                        stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
            eventId == "pyraminx" -> {
                val apex = Offset(center.x, top)
                val lowerLeft = Offset(left, bottom)
                val lowerRight = Offset(right, bottom)
                triangleGrid(apex, lowerLeft, lowerRight, divisions = 3)
            }
            eventId == "skewb" -> {
                val diamond = listOf(
                    Offset(center.x, top), Offset(right, center.y),
                    Offset(center.x, bottom), Offset(left, center.y)
                )
                polygon(diamond)
                diamond.forEach { point -> drawLine(symbolColor, point, center, stroke.width) }
            }
            eventId == "megaminx" -> {
                val points = (0 until 5).map { index ->
                    val angle = -PI / 2 + index * 2 * PI / 5
                    Offset(center.x + side * 0.48f * cos(angle).toFloat(), center.y + side * 0.48f * sin(angle).toFloat())
                }
                polygon(points)
                val inner = (0 until 5).map { index ->
                    val angle = -PI / 2 + index * 2 * PI / 5
                    Offset(center.x + side * 0.19f * cos(angle).toFloat(), center.y + side * 0.19f * sin(angle).toFloat())
                }
                polygon(inner)
                points.forEachIndexed { index, point ->
                    drawLine(symbolColor, point, inner[index], stroke.width)
                    val nextOuter = points[(index + 1) % points.size]
                    val nextInner = inner[(index + 1) % inner.size]
                    drawLine(
                        symbolColor,
                        Offset((point.x + nextOuter.x) / 2f, (point.y + nextOuter.y) / 2f),
                        Offset((inner[index].x + nextInner.x) / 2f, (inner[index].y + nextInner.y) / 2f),
                        stroke.width
                    )
                }
            }
            eventId == "square1" -> {
                val digitWidth = side * 0.48f
                val digitHeight = side * 0.78f
                val digitLeft = center.x - digitWidth / 2f
                val digitTop = center.y - digitHeight / 2f
                val digitRight = digitLeft + digitWidth
                val digitBottom = digitTop + digitHeight
                val digitStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                val one = Path().apply {
                    moveTo(digitLeft, digitTop + digitHeight * 0.22f)
                    lineTo(center.x, digitTop)
                    lineTo(center.x, digitBottom)
                    moveTo(digitLeft + digitWidth * 0.18f, digitBottom)
                    lineTo(digitRight - digitWidth * 0.12f, digitBottom)
                }
                drawPath(one, symbolColor, style = digitStroke)
            }
            eventId == "fto" -> {
                val diamond = listOf(
                    Offset(center.x, top), Offset(right, center.y),
                    Offset(center.x, bottom), Offset(left, center.y)
                )
                polygon(diamond)
                drawLine(symbolColor, Offset(left + side * 0.18f, center.y), Offset(right - side * 0.18f, center.y), stroke.width)
                drawLine(symbolColor, Offset(center.x, top + side * 0.18f), Offset(center.x, bottom - side * 0.18f), stroke.width)
                drawLine(symbolColor, diamond[0], diamond[2], stroke.width)
                drawLine(symbolColor, diamond[1], diamond[3], stroke.width)
            }
            else -> drawCube(3)
        }
    }
}