package com.supplerhino.uppercask.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import kotlin.math.sin
import kotlin.random.Random

/**
 * The cooperage backdrop: upright barrel staves with drawn oak grain, dark seams,
 * a couple of knots and burnished copper hoops top and bottom.
 *
 * Drawn on Canvas rather than shipped as a bitmap so it stays crisp at any density and
 * follows the light (honey oak) / dark (charred oak) palette. No flat colour fields.
 */
@Composable
fun WoodBackground(modifier: Modifier = Modifier) {
    val c = LocalUpperCaskPalette.current
    val charred = c.canvas.luminance() < 0.12f
    val deepOak = if (charred) Color(0xFF0C0603) else Color(0xFF7A4A20)
    val paleOak = if (charred) Color(0xFF6B4528) else Color(0xFFFFE9C4)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(color = c.canvas)

        // Night / day stave shading: alternate lighter and darker quarter-sawn boards.
        // Kept gentle so the timber reads as wood without competing with text or labels.
        val staveCount = 8
        val staveWidth = w / staveCount
        val tone = floatArrayOf(0.06f, 0.24f, 0.12f, 0.32f, 0.16f, 0.28f, 0.08f, 0.20f)
        val seam = lerp(c.canvas, deepOak, if (charred) 0.72f else 0.42f)
        val highlight = lerp(c.canvas, paleOak, if (charred) 0.28f else 0.48f)

        for (s in 0 until staveCount) {
            val left = s * staveWidth
            val topShade = lerp(c.canvas, deepOak, tone[s] * 0.26f)
            val midShade = lerp(c.canvas, paleOak, tone[s] * 0.24f)
            val bottomShade = lerp(c.canvas, deepOak, tone[s] * 0.30f)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to topShade,
                        0.42f to midShade,
                        1f to bottomShade,
                    ),
                    startY = 0f,
                    endY = h,
                ),
                topLeft = Offset(left, 0f),
                size = Size(staveWidth + 0.5f, h),
            )

            // Long, slightly wandering grain lines. Each stave gets its own seed so the
            // pattern reads as cut timber rather than a repeating texture.
            val rng = Random(1043 + s * 97)
            val lines = 15
            for (i in 0 until lines) {
                val baseX = left + rng.nextFloat() * staveWidth
                // Whisper-quiet grain: no black lines, only warm tonal shifts.
                val alpha = if (charred) 0.06f + rng.nextFloat() * 0.10f else 0.05f + rng.nextFloat() * 0.09f
                val lineColor = if (i % 3 == 0) {
                    lerp(c.canvas, paleOak, if (charred) 0.45f else 0.55f).copy(alpha = alpha * 0.9f)
                } else {
                    lerp(c.canvas, deepOak, if (charred) 0.7f else 0.8f).copy(alpha = alpha)
                }
                val segments = 6
                val stepY = h / segments
                val phase = rng.nextFloat() * 6.28f
                val wobble = (1.0f + rng.nextFloat() * 2.2f) * density
                val path = Path()
                path.moveTo(baseX, -stepY * 0.2f)
                for (k in 1..segments) {
                    val y = k * stepY - stepY * 0.2f
                    val prevY = (k - 1) * stepY - stepY * 0.2f
                    val x = baseX + sin(phase + k * 0.9f) * wobble
                    val prevX = baseX + sin(phase + (k - 1) * 0.9f) * wobble
                    path.cubicTo(
                        prevX, (prevY + y) / 2f,
                        x, (prevY + y) / 2f,
                        x, y,
                    )
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = (0.7f + rng.nextFloat() * 1.2f) * density, cap = StrokeCap.Round),
                )
            }

            // An occasional soft knot: low-contrast rings, never a hard black mark.
            if (s == 1 || s == 4 || s == 6) {
                val kx = left + staveWidth * (0.36f + rng.nextFloat() * 0.28f)
                val ky = h * (if (s == 1) 0.34f else if (s == 4) 0.72f else 0.42f)
                val knotColor = lerp(c.canvas, deepOak, if (charred) 0.7f else 0.55f)
                for (ring in 1..3) {
                    drawOval(
                        color = knotColor.copy(alpha = if (charred) 0.16f - ring * 0.03f else 0.10f - ring * 0.02f),
                        topLeft = Offset(kx - ring * 5.5f * density, ky - ring * 9f * density),
                        size = Size(ring * 11f * density, ring * 18f * density),
                        style = Stroke(width = 1.2f * density),
                    )
                }
                drawOval(
                    color = knotColor.copy(alpha = if (charred) 0.22f else 0.14f),
                    topLeft = Offset(kx - 3.2f * density, ky - 5.2f * density),
                    size = Size(6.4f * density, 10.4f * density),
                )
            }
        }

        // Stave seams: a soft joint and a slim lit edge, as on a coopered cask.
        for (s in 0..staveCount) {
            val x = (s * staveWidth).coerceIn(0f, w)
            drawLine(
                color = seam.copy(alpha = if (charred) 0.55f else 0.34f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 2f * density,
            )
            if (s < staveCount) {
                drawLine(
                    color = highlight.copy(alpha = if (charred) 0.14f else 0.30f),
                    start = Offset(x + 2.2f * density, 0f),
                    end = Offset(x + 2.2f * density, h),
                    strokeWidth = 1.2f * density,
                )
            }
        }

        // Soft vignette so the cream labels sit forward of the timber.
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color.Black.copy(alpha = if (charred) 0.22f else 0.04f),
                    0.26f to Color.Transparent,
                    0.74f to Color.Transparent,
                    1f to Color.Black.copy(alpha = if (charred) 0.28f else 0.08f),
                ),
                startY = 0f,
                endY = h,
            ),
        )

        // Burnished copper hoops with peened rivets, framing the screen top and bottom.
        val hoopHeight = 15.dp.toPx()
        val copperTop = Color(0xFFF3D49B)
        val copperMid = Color(0xFFC08A4C)
        val copperDeep = Color(0xFF6E4218)
        val hoopBrush = Brush.verticalGradient(
            colorStops = arrayOf(
                0f to copperTop,
                0.28f to copperMid,
                0.72f to Color(0xFF9A642C),
                1f to copperDeep,
            ),
            startY = 0f,
            endY = hoopHeight,
        )
        drawRect(brush = hoopBrush, topLeft = Offset(0f, 0f), size = Size(w, hoopHeight))
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to copperDeep,
                    0.30f to Color(0xFF9A642C),
                    0.75f to copperMid,
                    1f to copperTop,
                ),
                startY = 0f,
                endY = hoopHeight,
            ),
            topLeft = Offset(0f, h - hoopHeight),
            size = Size(w, hoopHeight),
        )
        val rivetRadius = 2.6.dp.toPx()
        val rivetXs = listOf(w * 0.12f, w * 0.37f, w * 0.63f, w * 0.88f)
        rivetXs.forEach { x ->
            listOf(hoopHeight / 2f, h - hoopHeight / 2f).forEach { y ->
                drawCircle(color = Color(0xFF4A2A10).copy(alpha = 0.55f), radius = rivetRadius * 1.15f, center = Offset(x + 0.8f, y + 0.9f))
                drawCircle(color = Color(0xFFF6DCA8), radius = rivetRadius, center = Offset(x, y))
                drawCircle(color = Color(0xFF8A5A24).copy(alpha = 0.65f), radius = rivetRadius * 0.45f, center = Offset(x - 0.6f, y - 0.6f))
            }
        }
    }
}
