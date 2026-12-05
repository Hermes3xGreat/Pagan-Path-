package org.paganpath.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vector symbols for each tradition, drawn on a 100 x 100 grid:
 * norse = valknut, celtic = triskele, hellenic = tetractys, slavic = kolovrat,
 * roman = laurel wreath, egyptian = ankh, "emblem" (and anything else) = thunderbolt.
 */
@Composable
fun TraditionSymbol(id: String?, color: Color, modifier: Modifier = Modifier, size: Dp = 40.dp, glow: Boolean = true) {
    // Prefer the artist's own symbol artwork where it exists (assets/symbols/<id>.png).
    val art = if (id != null && id in SYMBOL_ART) rememberAssetImage("symbols/$id.png") else null
    if (art != null) {
        Canvas(modifier.size(size)) {
            if (glow) {
                drawCircle(
                    Brush.radialGradient(listOf(color.copy(alpha = 0.28f * color.alpha), Color.Transparent)),
                    radius = this.size.minDimension * 0.62f,
                )
            }
            val inset = this.size.minDimension * 0.06f
            val side = (this.size.minDimension - 2 * inset).toInt()
            drawImage(
                art,
                dstOffset = IntOffset(inset.toInt(), inset.toInt()),
                dstSize = IntSize(side, side),
                alpha = color.alpha,
                filterQuality = FilterQuality.High,
            )
        }
        return
    }
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 100f
        if (glow) {
            // A soft halo behind the symbol, like the neon style of the reference art.
            drawSymbol(id ?: "emblem", color.copy(alpha = 0.18f), u, extra = 6f)
            drawSymbol(id ?: "emblem", color.copy(alpha = 0.10f), u, extra = 12f)
        }
        drawSymbol(id ?: "emblem", color, u, extra = 0f)
    }
}

private fun DrawScope.drawSymbol(id: String, c: Color, u: Float, extra: Float) {
    fun p(x: Float, y: Float) = Offset(x * u, y * u)
    fun stroke(w: Float) = Stroke(width = (w + extra) * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (id) {
        "hellenic" -> { // Tetractys: 1 + 2 + 3 + 4 points
            val r = 7.5f + extra / 2
            for (row in 0 until 4) {
                for (i in 0..row) {
                    val x = 50f + (i - row / 2f) * 21f
                    val y = 16f + row * 21f
                    drawCircle(c, r * u, p(x, y))
                }
            }
        }
        "roman" -> { // Laurel wreath: two branches meeting at the bottom
            val s = stroke(3.5f)
            for (side in listOf(-1f, 1f)) {
                val stem = Path()
                for (k in 0..20) {
                    val a = (110f + k * 6.2f) * PI.toFloat() / 180f
                    val x = 50f + side * 36f * cos(a).let { -it }
                    val y = 50f + 36f * sin(a)
                    if (k == 0) stem.moveTo(x * u, y * u) else stem.lineTo(x * u, y * u)
                }
                // Swap so the branch runs from the top down to the crossing point.
                drawPath(stem, c, style = s)
                for (k in 0..5) {
                    val deg = 122f + k * 21f
                    val a = deg * PI.toFloat() / 180f
                    val cx = 50f - side * 36f * cos(a)
                    val cy = 50f + 36f * sin(a)
                    // Leaves on both sides of the stem, pointing up along the branch.
                    for (o in listOf(-1f, 1f)) {
                        val lx = cx + o * 7f * cos(a) * -side
                        val ly = cy + o * 7f * sin(a) - 2f
                        rotate(degrees = -side * (deg - 90f) + o * 25f * side, pivot = p(lx, ly)) {
                            drawOval(c, topLeft = p(lx - 3.6f - extra / 2, ly - 7f - extra / 2), size = Size((7.2f + extra) * u, (14f + extra) * u))
                        }
                    }
                }
            }
            drawLine(c, p(34f, 92f), p(66f, 80f), (3.5f + extra) * u, StrokeCap.Round)
            drawLine(c, p(66f, 92f), p(34f, 80f), (3.5f + extra) * u, StrokeCap.Round)
        }
        "norse" -> { // Valknut: three interlaced triangles
            val s = stroke(5f)
            fun tri(cx: Float, cy: Float, h: Float) {
                val w = h * 1.1547f / 2f
                val path = Path().apply {
                    moveTo(cx * u, (cy - h * 2f / 3f) * u)
                    lineTo((cx + w) * u, (cy + h / 3f) * u)
                    lineTo((cx - w) * u, (cy + h / 3f) * u)
                    close()
                }
                drawPath(path, c, style = s)
            }
            tri(34f, 48f, 44f)
            tri(66f, 48f, 44f)
            tri(50f, 70f, 44f)
        }
        "slavic" -> { // Kolovrat: eight bent solar rays
            val s = stroke(6f)
            val r = 38f
            for (k in 0 until 8) {
                val a = k * 45f
                val rad = a * PI.toFloat() / 180f
                drawLine(c, p(50f, 50f), p(50f + r * cos(rad), 50f + r * sin(rad)), s.width, StrokeCap.Round)
                drawArc(
                    c, startAngle = a, sweepAngle = 32f, useCenter = false,
                    topLeft = p(50f - r, 50f - r), size = Size(2 * r * u, 2 * r * u), style = s,
                )
            }
        }
        "celtic" -> { // Triskele: three spirals joined at the centre
            val s = stroke(4.5f)
            val deg = PI.toFloat() / 180f
            for (k in 0 until 3) {
                val base = -90f + k * 120f
                // Centre of this arm's spiral, out from the middle.
                val ox = 50f + 22f * cos(base * deg)
                val oy = 54f + 22f * sin(base * deg)
                val path = Path()
                val steps = 50
                var lx = 0f
                var ly = 0f
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val ang = (base + 90f + t * 450f) * deg
                    val rr = 2.5f + 14.5f * t
                    lx = ox + rr * cos(ang)
                    ly = oy + rr * sin(ang)
                    if (i == 0) path.moveTo(lx * u, ly * u) else path.lineTo(lx * u, ly * u)
                }
                // Sweep from the end of the spiral back into the shared centre.
                val mid = (base + 60f) * deg
                path.quadraticBezierTo((50f + 20f * cos(mid)) * u, (54f + 20f * sin(mid)) * u, 50f * u, 54f * u)
                drawPath(path, c, style = s)
            }
        }
        "egyptian" -> { // Ankh: the sign of life
            val s = stroke(6.5f)
            drawOval(c, topLeft = p(37f, 6f), size = Size(26f * u, 32f * u), style = s)
            drawLine(c, p(50f, 38f), p(50f, 94f), s.width, StrokeCap.Round)
            drawLine(c, p(24f, 46f), p(76f, 46f), s.width, StrokeCap.Round)
        }
        "emblem" -> { // Thunderbolt: a spindle with forked lightning to each side
            val s = stroke(3f)
            drawLine(c, p(30f, 50f), p(70f, 50f), (5f + extra) * u, StrokeCap.Round)
            for (side in listOf(-1f, 1f)) for (v in listOf(-1f, 1f)) {
                val path = Path().apply {
                    moveTo((50f + side * 8f) * u, 50f * u)
                    lineTo((50f + side * 20f) * u, (50f + v * 14f) * u)
                    lineTo((50f + side * 15f) * u, (50f + v * 18f) * u)
                    lineTo((50f + side * 30f) * u, (50f + v * 34f) * u)
                    lineTo((50f + side * 26f) * u, (50f + v * 37f) * u)
                    lineTo((50f + side * 42f) * u, (50f + v * 46f) * u)
                }
                drawPath(path, c, style = s)
            }
            for (side in listOf(-1f, 1f)) {
                drawLine(c, p(50f + side * 20f, 50f), p(50f + side * 46f, 50f), (2.5f + extra) * u, StrokeCap.Round)
            }
        }
        else -> drawSymbol("emblem", c, u, extra)
    }
}

/** Traditions with a bundled symbol image. */
private val SYMBOL_ART = setOf("norse", "celtic", "hellenic", "slavic", "roman")

/** Radiating rays behind a hero area, as in the reference art. */
fun DrawScope.drawRays(color: Color, rays: Int = 36, center: Offset = Offset(size.width / 2f, size.height * 0.45f)) {
    val r = size.maxDimension * 1.2f
    for (k in 0 until rays step 2) {
        val a1 = (k * 360f / rays) * PI.toFloat() / 180f
        val a2 = ((k + 1) * 360f / rays) * PI.toFloat() / 180f
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + r * cos(a1), center.y + r * sin(a1))
            lineTo(center.x + r * cos(a2), center.y + r * sin(a2))
            close()
        }
        drawPath(path, color)
    }
}
