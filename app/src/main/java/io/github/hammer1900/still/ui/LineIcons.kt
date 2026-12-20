// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hammer1900.still.data.ShortcutKind
import io.github.hammer1900.still.data.WeatherFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.strokeStyle(): Stroke = Stroke(
    width = size.minDimension * 0.085f,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

@Composable
fun WeatherGlyph(
    family: WeatherFamily,
    modifier: Modifier = Modifier,
    iconSize: Dp = 22.dp,
) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeStyle()
        when (family) {
            WeatherFamily.CLEAR -> {
                val center = Offset(w * 0.5f, h * 0.5f)
                val r = size.minDimension * 0.20f
                drawCircle(Ink, radius = r, center = center, style = stroke)
                repeat(8) { i ->
                    val angle = i * PI / 4.0
                    val inner = r * 1.45f
                    val outer = r * 2.05f
                    drawLine(
                        color = Ink,
                        start = Offset(
                            center.x + cos(angle).toFloat() * inner,
                            center.y + sin(angle).toFloat() * inner,
                        ),
                        end = Offset(
                            center.x + cos(angle).toFloat() * outer,
                            center.y + sin(angle).toFloat() * outer,
                        ),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round,
                    )
                }
            }
            WeatherFamily.CLOUD -> drawCloud(stroke)
            WeatherFamily.FOG -> {
                drawCloud(stroke, topFraction = 0.02f, scaleY = 0.72f)
                for (i in 0..2) {
                    val y = h * (0.72f + i * 0.11f)
                    drawLine(
                        Ink,
                        Offset(w * (0.18f + i * 0.05f), y),
                        Offset(w * (0.82f - i * 0.03f), y),
                        stroke.width,
                        StrokeCap.Round,
                    )
                }
            }
            WeatherFamily.RAIN -> {
                drawCloud(stroke, topFraction = -0.04f, scaleY = 0.80f)
                for (i in 0..2) {
                    val x = w * (0.34f + i * 0.16f)
                    val y = h * if (i == 1) 0.76f else 0.70f
                    drawLine(
                        Ink,
                        Offset(x, y),
                        Offset(x - w * 0.06f, y + h * 0.17f),
                        stroke.width,
                        StrokeCap.Round,
                    )
                }
            }
            WeatherFamily.SNOW -> {
                drawCloud(stroke, topFraction = -0.04f, scaleY = 0.78f)
                for (i in 0..2) {
                    val cx = w * (0.32f + i * 0.18f)
                    val cy = h * (0.80f + (if (i == 1) 0.04f else 0f))
                    val r = size.minDimension * 0.07f
                    drawLine(Ink, Offset(cx - r, cy), Offset(cx + r, cy), stroke.width, StrokeCap.Round)
                    drawLine(Ink, Offset(cx, cy - r), Offset(cx, cy + r), stroke.width, StrokeCap.Round)
                    drawLine(Ink, Offset(cx - r * 0.7f, cy - r * 0.7f), Offset(cx + r * 0.7f, cy + r * 0.7f), stroke.width, StrokeCap.Round)
                    drawLine(Ink, Offset(cx + r * 0.7f, cy - r * 0.7f), Offset(cx - r * 0.7f, cy + r * 0.7f), stroke.width, StrokeCap.Round)
                }
            }
            WeatherFamily.THUNDER -> {
                drawCloud(stroke, topFraction = -0.06f, scaleY = 0.78f)
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.64f)
                    lineTo(w * 0.42f, h * 0.84f)
                    lineTo(w * 0.54f, h * 0.84f)
                    lineTo(w * 0.46f, h * 1.0f)
                }
                drawPath(bolt, Ink, style = stroke)
            }
        }
    }
}

private fun DrawScope.drawCloud(stroke: Stroke, topFraction: Float = 0f, scaleY: Float = 1f) {
    val w = size.width
    val h = size.height * scaleY
    val y0 = size.height * topFraction
    val path = Path().apply {
        moveTo(w * 0.24f, y0 + h * 0.70f)
        cubicTo(w * 0.08f, y0 + h * 0.70f, w * 0.06f, y0 + h * 0.50f, w * 0.24f, y0 + h * 0.48f)
        cubicTo(w * 0.27f, y0 + h * 0.26f, w * 0.58f, y0 + h * 0.22f, w * 0.68f, y0 + h * 0.42f)
        cubicTo(w * 0.88f, y0 + h * 0.38f, w * 0.96f, y0 + h * 0.58f, w * 0.82f, y0 + h * 0.70f)
        lineTo(w * 0.24f, y0 + h * 0.70f)
    }
    drawPath(path, Ink, style = stroke)
}

@Composable
fun ShortcutGlyph(
    kind: ShortcutKind,
    modifier: Modifier = Modifier,
    iconSize: Dp = 26.dp,
) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeStyle()
        when (kind) {
            ShortcutKind.CAMERA -> {
                drawRoundRect(
                    color = Ink,
                    topLeft = Offset(w * 0.10f, h * 0.30f),
                    size = Size(w * 0.80f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = stroke,
                )
                drawLine(Ink, Offset(w * 0.32f, h * 0.30f), Offset(w * 0.38f, h * 0.20f), stroke.width, StrokeCap.Round)
                drawLine(Ink, Offset(w * 0.38f, h * 0.20f), Offset(w * 0.62f, h * 0.20f), stroke.width, StrokeCap.Round)
                drawLine(Ink, Offset(w * 0.62f, h * 0.20f), Offset(w * 0.68f, h * 0.30f), stroke.width, StrokeCap.Round)
                drawCircle(Ink, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.56f), style = stroke)
            }
            ShortcutKind.SETTINGS -> {
                val c = Offset(w * 0.5f, h * 0.5f)
                drawCircle(Ink, radius = w * 0.18f, center = c, style = stroke)
                drawCircle(Ink, radius = w * 0.34f, center = c, style = stroke)
                rotate(22.5f, pivot = c) {
                    repeat(8) { i ->
                        rotate(i * 45f, pivot = c) {
                            drawLine(
                                Ink,
                                Offset(c.x, c.y - w * 0.34f),
                                Offset(c.x, c.y - w * 0.46f),
                                stroke.width,
                                StrokeCap.Round,
                            )
                        }
                    }
                }
            }
            ShortcutKind.PHONE -> {
                val handset = Path().apply {
                    moveTo(w * 0.24f, h * 0.16f)
                    lineTo(w * 0.40f, h * 0.13f)
                    lineTo(w * 0.48f, h * 0.31f)
                    lineTo(w * 0.38f, h * 0.40f)
                    cubicTo(w * 0.44f, h * 0.54f, w * 0.56f, h * 0.66f, w * 0.70f, h * 0.72f)
                    lineTo(w * 0.78f, h * 0.63f)
                    lineTo(w * 0.96f, h * 0.70f)
                    lineTo(w * 0.92f, h * 0.86f)
                    cubicTo(w * 0.62f, h * 0.96f, w * 0.10f, h * 0.48f, w * 0.16f, h * 0.24f)
                    close()
                }
                drawPath(handset, Ink, style = stroke)
            }
            ShortcutKind.APP -> {
                drawRoundRect(
                    color = Ink,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(w * 0.16f),
                    style = stroke,
                )
                drawCircle(
                    color = Ink,
                    radius = w * 0.10f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = stroke,
                )
            }
        }
    }
}

@Composable
fun DrawerDotGlyph(modifier: Modifier = Modifier, iconSize: Dp = 28.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = strokeStyle()
        drawCircle(Ink, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        val r = w * 0.045f
        for (i in -1..1) {
            drawCircle(Ink, radius = r, center = Offset(w * 0.5f + i * w * 0.15f, h * 0.5f))
        }
    }
}

