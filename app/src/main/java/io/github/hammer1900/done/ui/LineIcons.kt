// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.ShortcutKind
import io.github.hammer1900.done.data.WeatherFamily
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

// Phosphor Icons, Light weight (camera / gear-six / phone / squares-four), MIT
// License — see THIRD_PARTY_NOTICES.md and assets/licenses/Phosphor-MIT.txt.
@Composable
fun ShortcutGlyph(
    kind: ShortcutKind,
    modifier: Modifier = Modifier,
    iconSize: Dp = 26.dp,
) {
    val drawable = when (kind) {
        ShortcutKind.CAMERA -> R.drawable.ic_shortcut_camera
        ShortcutKind.SETTINGS -> R.drawable.ic_shortcut_settings
        ShortcutKind.PHONE -> R.drawable.ic_shortcut_phone
        ShortcutKind.APP -> R.drawable.ic_shortcut_app
    }
    Icon(
        painter = painterResource(drawable),
        contentDescription = null,
        tint = Ink,
        modifier = modifier.size(iconSize),
    )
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


@Composable
fun PencilGlyph(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = strokeStyle()
        val pen = Path().apply {
            moveTo(w * 0.18f, h * 0.78f)
            lineTo(w * 0.24f, h * 0.56f)
            lineTo(w * 0.68f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.32f)
            lineTo(w * 0.44f, h * 0.76f)
            close()
        }
        drawPath(pen, Ink, style = stroke)
        drawLine(
            Ink,
            Offset(w * 0.58f, h * 0.22f),
            Offset(w * 0.78f, h * 0.42f),
            stroke.width,
            StrokeCap.Round,
        )
        drawLine(
            Ink,
            Offset(w * 0.26f, h * 0.82f),
            Offset(w * 0.44f, h * 0.76f),
            stroke.width,
            StrokeCap.Round,
        )
    }
}

@Composable
fun BackGlyph(modifier: Modifier = Modifier, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = strokeStyle()
        drawLine(Ink, Offset(w * 0.82f, h * 0.5f), Offset(w * 0.18f, h * 0.5f), stroke.width, StrokeCap.Round)
        drawLine(Ink, Offset(w * 0.46f, h * 0.22f), Offset(w * 0.18f, h * 0.5f), stroke.width, StrokeCap.Round)
        drawLine(Ink, Offset(w * 0.46f, h * 0.78f), Offset(w * 0.18f, h * 0.5f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun SearchGlyph(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = strokeStyle()
        val r = w * 0.26f
        val c = Offset(w * 0.42f, h * 0.42f)
        drawCircle(Ink, radius = r, center = c, style = stroke)
        drawLine(
            Ink,
            Offset(c.x + r * 0.72f, c.y + r * 0.72f),
            Offset(w * 0.86f, h * 0.86f),
            stroke.width,
            StrokeCap.Round,
        )
    }
}

@Composable
fun KeyboardGlyph(modifier: Modifier = Modifier, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = size.minDimension * 0.075f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val left = w * 0.08f
        val top = h * 0.18f
        val width = w * 0.84f
        val height = h * 0.64f
        drawRoundRect(
            color = Ink,
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = stroke,
        )
        for (i in 0..2) {
            val x = left + width * (0.26f + i * 0.24f)
            drawLine(
                Ink,
                Offset(x, top + height * 0.38f),
                Offset(x + width * 0.06f, top + height * 0.38f),
                stroke.width,
                StrokeCap.Round,
            )
        }
        drawLine(
            Ink,
            Offset(left + width * 0.32f, top + height * 0.68f),
            Offset(left + width * 0.68f, top + height * 0.68f),
            stroke.width,
            StrokeCap.Round,
        )
    }
}

@Composable
fun MoreVerticalGlyph(modifier: Modifier = Modifier, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val r = w * 0.075f
        for (i in -1..1) {
            drawCircle(Ink, radius = r, center = Offset(w * 0.5f, h * 0.5f + i * h * 0.24f))
        }
    }
}

@Composable
fun PlusGlyph(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = strokeStyle()
        drawLine(Ink, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), stroke.width, StrokeCap.Round)
        drawLine(Ink, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun ChevronRightGlyph(modifier: Modifier = Modifier, iconSize: Dp = 18.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val stroke = strokeStyle()
        drawLine(
            Muted,
            Offset(w * 0.36f, h * 0.22f),
            Offset(w * 0.68f, h * 0.5f),
            stroke.width,
            StrokeCap.Round,
        )
        drawLine(
            Muted,
            Offset(w * 0.68f, h * 0.5f),
            Offset(w * 0.36f, h * 0.78f),
            stroke.width,
            StrokeCap.Round,
        )
    }
}

