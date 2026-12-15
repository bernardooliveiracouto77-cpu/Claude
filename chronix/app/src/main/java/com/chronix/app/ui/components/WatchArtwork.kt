package com.chronix.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.chronix.app.data.Bezel
import com.chronix.app.data.CaseShape
import com.chronix.app.data.DialTexture
import com.chronix.app.data.Indices
import com.chronix.app.data.Metal
import com.chronix.app.data.Strap
import com.chronix.app.data.WatchArt
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Rendu vectoriel d'une montre, utilisé quand aucune photo n'est fournie.
 * Les aiguilles sont posées sur 10 h 09, comme dans les catalogues horlogers.
 */
@Composable
fun WatchArtwork(art: WatchArt, modifier: Modifier = Modifier, stage: Color = Color(0xFFF1EBE0)) {
    Canvas(modifier) {
        val s = min(size.width, size.height)
        val c = Offset(size.width / 2, size.height / 2)
        drawWatch(art, c, s, stage)
    }
}

private fun angleOf(fraction: Float) = (fraction * 2 * PI - PI / 2).toFloat()
private fun polar(c: Offset, r: Float, a: Float) = Offset(c.x + r * cos(a), c.y + r * sin(a))

private class Geometry(
    val case: Path,
    val caseBounds: Rect,
    val bezelOuter: Path,
    val bezelInner: Path,
    val dial: Path,
    val dialBounds: Rect,
    val round: Boolean,
    /** Distance du centre au bord du cadran dans la direction donnée (angle en radians). */
    val edge: (Float) -> Float,
)

private fun roundRect(r: Rect, radius: Float) = Path().apply { addRoundRect(RoundRect(r, CornerRadius(radius))) }
private fun circle(c: Offset, r: Float) = Path().apply { addOval(Rect(c, r)) }

private fun polygon(c: Offset, r: Float, n: Int, rot: Float): Path = Path().apply {
    for (i in 0 until n) {
        val a = rot + i * 2 * PI.toFloat() / n
        val p = polar(c, r, a)
        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

private fun tonneau(c: Offset, w: Float, h: Float): Path = Path().apply {
    val l = c.x - w / 2; val r = c.x + w / 2; val t = c.y - h / 2; val b = c.y + h / 2
    val bulge = w * 0.07f
    moveTo(l + w * 0.12f, t)
    lineTo(r - w * 0.12f, t)
    quadraticBezierTo(r + bulge, t, r + bulge * 0.4f, c.y)
    quadraticBezierTo(r + bulge, b, r - w * 0.12f, b)
    lineTo(l + w * 0.12f, b)
    quadraticBezierTo(l - bulge, b, l - bulge * 0.4f, c.y)
    quadraticBezierTo(l - bulge, t, l + w * 0.12f, t)
    close()
}

/** Distance au bord d'un rectangle centré (demi-largeur hw, demi-hauteur hh) dans la direction a. */
private fun rectEdge(hw: Float, hh: Float, a: Float): Float {
    val dx = abs(cos(a)); val dy = abs(sin(a))
    val tx = if (dx < 1e-4f) Float.MAX_VALUE else hw / dx
    val ty = if (dy < 1e-4f) Float.MAX_VALUE else hh / dy
    return min(tx, ty)
}

private fun geometry(art: WatchArt, c: Offset, s: Float): Geometry {
    val hasBezel = art.bezel != Bezel.NONE
    return when (art.shape) {
        CaseShape.ROUND -> {
            val rc = s * 0.30f
            val rb = rc * 0.985f
            val rd = if (hasBezel && art.bezel != Bezel.FLUTED) rc * 0.78f else rc * 0.86f
            Geometry(
                case = circle(c, rc), caseBounds = Rect(c, rc),
                bezelOuter = circle(c, rb), bezelInner = circle(c, rd * 1.02f),
                dial = circle(c, rd), dialBounds = Rect(c, rd), round = true, edge = { rd },
            )
        }
        CaseShape.OCTAGON -> {
            val half = s * 0.30f
            val caseR = Rect(c.x - half * 1.02f, c.y - half, c.x + half * 1.02f, c.y + half)
            val ob = half * 0.98f
            val rd = half * 0.70f
            Geometry(
                case = roundRect(caseR, half * 0.38f), caseBounds = caseR,
                bezelOuter = polygon(c, ob, 8, (PI / 8).toFloat()),
                bezelInner = polygon(c, rd * 1.06f, 8, (PI / 8).toFloat()),
                dial = circle(c, rd), dialBounds = Rect(c, rd), round = true, edge = { rd },
            )
        }
        CaseShape.CUSHION -> {
            val half = s * 0.30f
            val caseR = Rect(c.x - half * 1.05f, c.y - half, c.x + half * 1.05f, c.y + half)
            val dh = half * 0.74f
            val dialR = Rect(c.x - dh, c.y - dh, c.x + dh, c.y + dh)
            Geometry(
                case = roundRect(caseR, half * 0.42f), caseBounds = caseR,
                bezelOuter = roundRect(Rect(c.x - half * 0.92f, c.y - half * 0.9f, c.x + half * 0.92f, c.y + half * 0.9f), half * 0.4f),
                bezelInner = roundRect(dialR.inflate(half * 0.02f), dh * 0.55f),
                dial = roundRect(dialR, dh * 0.55f), dialBounds = dialR, round = false,
                edge = { a -> rectEdge(dh, dh, a) * 0.97f },
            )
        }
        CaseShape.SQUARE -> {
            val half = s * 0.28f
            val caseR = Rect(c.x - half, c.y - half * 1.1f, c.x + half, c.y + half * 1.1f)
            val dh = half * 0.74f
            val dialR = Rect(c.x - dh, c.y - dh * 1.08f, c.x + dh, c.y + dh * 1.08f)
            Geometry(
                case = roundRect(caseR, half * 0.28f), caseBounds = caseR,
                bezelOuter = roundRect(caseR.deflate(half * 0.04f), half * 0.26f),
                bezelInner = roundRect(dialR.inflate(half * 0.02f), dh * 0.12f),
                dial = roundRect(dialR, dh * 0.12f), dialBounds = dialR, round = false,
                edge = { a -> rectEdge(dh, dh * 1.08f, a) },
            )
        }
        CaseShape.RECTANGLE -> {
            val hw = s * 0.20f; val hh = s * 0.30f
            val caseR = Rect(c.x - hw, c.y - hh, c.x + hw, c.y + hh)
            val dialR = Rect(c.x - hw * 0.74f, c.y - hh * 0.82f, c.x + hw * 0.74f, c.y + hh * 0.82f)
            Geometry(
                case = roundRect(caseR, hw * 0.16f), caseBounds = caseR,
                bezelOuter = roundRect(caseR.deflate(hw * 0.03f), hw * 0.14f),
                bezelInner = roundRect(dialR.inflate(hw * 0.02f), hw * 0.04f),
                dial = roundRect(dialR, hw * 0.04f), dialBounds = dialR, round = false,
                edge = { a -> rectEdge(dialR.width / 2, dialR.height / 2, a) },
            )
        }
        CaseShape.TONNEAU -> {
            val w = s * 0.56f; val h = s * 0.66f
            val dw = w * 0.78f; val dh = h * 0.80f
            Geometry(
                case = tonneau(c, w, h), caseBounds = Rect(c.x - w / 2, c.y - h / 2, c.x + w / 2, c.y + h / 2),
                bezelOuter = tonneau(c, w * 0.95f, h * 0.95f), bezelInner = tonneau(c, dw * 1.02f, dh * 1.02f),
                dial = tonneau(c, dw, dh), dialBounds = Rect(c.x - dw / 2, c.y - dh / 2, c.x + dw / 2, c.y + dh / 2),
                round = false, edge = { a -> rectEdge(dw / 2, dh / 2, a) * 0.95f },
            )
        }
    }
}

private fun metalBrush(m: Metal, r: Rect, reverse: Boolean = false): Brush {
    val colors = listOf(m.light, m.mid, m.dark, m.mid, m.light, m.mid)
    return Brush.linearGradient(
        if (reverse) colors.reversed() else colors,
        start = r.topLeft, end = r.bottomRight,
    )
}

/** Pour Rolesor : maillons centraux et lunette en or. */
private val goldFor = Metal.YELLOW_GOLD

private fun DrawScope.drawWatch(art: WatchArt, c: Offset, s: Float, stage: Color) {
    val g = geometry(art, c, s)
    val bezelMetal = if (art.metal == Metal.ROLESOR) goldFor else art.metal

    // Ombre portée douce
    drawOval(
        Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent), c + Offset(s * 0.02f, s * 0.05f), s * 0.42f),
        topLeft = Offset(c.x - s * 0.42f, c.y - s * 0.38f), size = Size(s * 0.84f, s * 0.86f),
    )

    drawStrap(art, g, c, s)
    drawLugsAndCrown(art, g, c, s)

    // Boîtier
    drawPath(g.case, metalBrush(art.metal, g.caseBounds))
    drawPath(g.case, Color.Black.copy(alpha = 0.35f), style = Stroke(s * 0.004f))

    drawBezel(art, g, c, s, bezelMetal)

    // Cadran
    clipPath(g.dial) {
        drawDial(art, g, c, s)
    }
    drawPath(g.dial, Color.Black.copy(alpha = 0.45f), style = Stroke(s * 0.004f))

    drawIndices(art, g, c, s)
    drawSubdials(art, g, c, s)
    drawDate(art, g, c, s)
    drawHands(art, g, c, s)

    // Reflet du verre saphir
    clipPath(g.dial) {
        drawOval(
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.03f), Color.Transparent),
                start = g.dialBounds.topLeft, end = g.dialBounds.center,
            ),
            topLeft = g.dialBounds.topLeft - Offset(g.dialBounds.width * 0.3f, g.dialBounds.height * 0.35f),
            size = Size(g.dialBounds.width * 1.1f, g.dialBounds.height * 0.95f),
        )
    }

    // Le bracelet se fond dans la scène en haut et en bas
    val fade = size.height * 0.16f
    drawRect(Brush.verticalGradient(listOf(stage, stage.copy(alpha = 0f)), 0f, fade), size = Size(size.width, fade))
    drawRect(
        Brush.verticalGradient(listOf(stage.copy(alpha = 0f), stage), size.height - fade, size.height),
        topLeft = Offset(0f, size.height - fade), size = Size(size.width, fade),
    )
}

private fun DrawScope.drawStrap(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val w = when (art.shape) {
        CaseShape.RECTANGLE -> g.caseBounds.width * 0.86f
        CaseShape.TONNEAU -> g.caseBounds.width * 0.74f
        CaseShape.OCTAGON, CaseShape.CUSHION -> g.caseBounds.width * 0.70f
        else -> s * 0.40f
    }
    val top = Rect(c.x - w / 2, 0f, c.x + w / 2, c.y)
    val bottom = Rect(c.x - w / 2, c.y, c.x + w / 2, size.height)
    for (r in listOf(top, bottom)) {
        when (art.strap) {
            Strap.BRACELET, Strap.JUBILEE -> {
                val jubilee = art.strap == Strap.JUBILEE
                // Largeurs relatives des maillons d'une rangée
                val widths = if (jubilee) listOf(0.24f, 0.13f, 0.26f, 0.13f, 0.24f) else listOf(0.31f, 0.38f, 0.31f)
                val linkH = s * (if (jubilee) 0.032f else 0.05f)
                val gap = s * 0.004f
                var y = r.top
                while (y < r.bottom) {
                    var x = r.left
                    widths.forEachIndexed { i, f ->
                        val pw = w * f
                        val center = if (jubilee) i % 2 == 1 else i == 1
                        val m = if (art.metal == Metal.ROLESOR && center) goldFor else art.metal
                        val lr = Rect(x + gap / 2, y + gap / 2, x + pw - gap / 2, y + linkH - gap / 2)
                        drawRoundRect(
                            Brush.horizontalGradient(
                                if (center) listOf(m.mid, m.light, m.light, m.mid) else listOf(m.dark, m.mid, m.light, m.mid),
                                lr.left, lr.right,
                            ),
                            lr.topLeft, lr.size, CornerRadius(s * 0.006f),
                        )
                        drawLine(Color.White.copy(alpha = 0.35f), Offset(lr.left + s * 0.004f, lr.top + s * 0.003f), Offset(lr.right - s * 0.004f, lr.top + s * 0.003f), s * 0.002f)
                        x += pw
                    }
                    drawLine(Color.Black.copy(alpha = 0.35f), Offset(r.left, y), Offset(r.right, y), gap)
                    y += linkH
                }
            }
            else -> {
                val base = when (art.strap) {
                    Strap.LEATHER_BROWN -> Color(0xFF5A3321)
                    Strap.LEATHER_BLACK -> Color(0xFF151413)
                    Strap.RUBBER_BLACK -> Color(0xFF1C1C1C)
                    else -> Color(0xFF222120)
                }
                drawRect(
                    Brush.horizontalGradient(listOf(base.darken(0.5f), base, base.lighten(0.12f), base, base.darken(0.5f)), r.left, r.right),
                    r.topLeft, r.size,
                )
                if (art.strap == Strap.LEATHER_BROWN || art.strap == Strap.LEATHER_BLACK) {
                    // Grain d'alligator : écailles rectangulaires
                    val rnd = Random(7)
                    var y = r.top
                    while (y < r.bottom) {
                        val h = s * (0.025f + rnd.nextFloat() * 0.02f)
                        drawLine(Color.Black.copy(alpha = 0.35f), Offset(r.left, y), Offset(r.right, y), s * 0.002f)
                        drawLine(Color.Black.copy(alpha = 0.25f), Offset(c.x + (rnd.nextFloat() - 0.5f) * w * 0.3f, y), Offset(c.x + (rnd.nextFloat() - 0.5f) * w * 0.3f, y + h), s * 0.002f)
                        y += h
                    }
                    val inset = w * 0.07f
                    val stitch = Stroke(s * 0.003f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(s * 0.012f, s * 0.008f)))
                    drawLine(base.lighten(0.35f), Offset(r.left + inset, r.top), Offset(r.left + inset, r.bottom), stitch.width, pathEffect = stitch.pathEffect)
                    drawLine(base.lighten(0.35f), Offset(r.right - inset, r.top), Offset(r.right - inset, r.bottom), stitch.width, pathEffect = stitch.pathEffect)
                } else {
                    var y = r.top
                    while (y < r.bottom) {
                        drawLine(Color.White.copy(alpha = 0.05f), Offset(r.left + w * 0.12f, y), Offset(r.right - w * 0.12f, y), s * 0.003f)
                        y += s * 0.03f
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawLugsAndCrown(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val m = art.metal
    if (art.shape == CaseShape.ROUND) {
        val rc = g.caseBounds.width / 2
        val lw = s * 0.06f; val lh = s * 0.13f
        for (sx in listOf(-1f, 1f)) for (sy in listOf(-1f, 1f)) {
            val x = c.x + sx * s * 0.17f - lw / 2
            val y = c.y + sy * rc * 0.80f - (if (sy < 0) lh else 0f)
            val r = Rect(x, y, x + lw, y + lh)
            drawRoundRect(metalBrush(m, r), r.topLeft, r.size, CornerRadius(lw * 0.35f))
        }
    }
    if (art.shape == CaseShape.RECTANGLE) {
        // Brancards façon Tank
        val r = g.caseBounds
        for (x in listOf(r.left, r.right - r.width * 0.16f)) {
            val br = Rect(x, r.top - s * 0.04f, x + r.width * 0.16f, r.bottom + s * 0.04f)
            drawRoundRect(metalBrush(m, br), br.topLeft, br.size, CornerRadius(s * 0.012f))
        }
    }
    // Couronne à 3 h
    val right = g.caseBounds.right
    val crown = Rect(right - s * 0.01f, c.y - s * 0.035f, right + s * 0.035f, c.y + s * 0.035f)
    drawRoundRect(metalBrush(m, crown), crown.topLeft, crown.size, CornerRadius(s * 0.008f))
    for (i in 1..5) {
        val y = crown.top + crown.height * i / 6
        drawLine(Color.Black.copy(alpha = 0.25f), Offset(crown.left + s * 0.012f, y), Offset(crown.right, y), s * 0.0025f)
    }
    if (art.shape == CaseShape.RECTANGLE || art.shape == CaseShape.SQUARE) {
        // Cabochon
        drawCircle(Color(0xFF203060), s * 0.012f, Offset(crown.right + s * 0.004f, c.y))
    }
    if (art.subdials >= 2 && art.texture != DialTexture.SKELETON) {
        // Poussoirs de chronographe
        for (a in listOf(-0.65f, 0.65f)) {
            val p = polar(c, g.caseBounds.width * 0.5f, a)
            rotate(Math.toDegrees(a.toDouble()).toFloat(), p) {
                val pr = Rect(p.x - s * 0.005f, p.y - s * 0.022f, p.x + s * 0.04f, p.y + s * 0.022f)
                drawRoundRect(metalBrush(m, pr), pr.topLeft, pr.size, CornerRadius(s * 0.008f))
            }
        }
    }
}

private fun DrawScope.drawBezel(art: WatchArt, g: Geometry, c: Offset, s: Float, m: Metal) {
    val ring = Path().apply { op(g.bezelOuter, g.bezelInner, PathOperation.Difference) }
    when (art.bezel) {
        Bezel.NONE -> {
            drawPath(ring, metalBrush(m, g.caseBounds, reverse = true))
        }
        Bezel.DIVER, Bezel.TACHY, Bezel.GMT -> {
            val ro = g.caseBounds.width / 2 * 0.985f
            val ri = g.dialBounds.width / 2 * 1.02f
            drawPath(ring, metalBrush(m, g.caseBounds, reverse = true))
            val inner = ri + (ro - ri) * 0.12f
            val outer = ro - (ro - ri) * 0.12f
            val mid = (inner + outer) / 2
            val bw = outer - inner
            if (art.bezel == Bezel.GMT) {
                drawArc(art.bezelColors.first, 180f, 180f, false, c - Offset(mid, mid), Size(mid * 2, mid * 2), style = Stroke(bw))
                drawArc(art.bezelColors.second, 0f, 180f, false, c - Offset(mid, mid), Size(mid * 2, mid * 2), style = Stroke(bw))
            } else {
                drawCircle(art.bezelColors.first, mid, c, style = Stroke(bw))
            }
            // Brillance de la céramique
            drawCircle(
                Brush.sweepGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.White.copy(alpha = 0.06f), Color.Transparent, Color.White.copy(alpha = 0.10f)), c),
                mid, c, style = Stroke(bw),
            )
            val ink = Color(0xFFE8E2D2)
            val paint = textPaint(ink, bw * 0.48f, bold = false)
            when (art.bezel) {
                Bezel.DIVER -> {
                    for (i in 0 until 60) {
                        val a = angleOf(i / 60f)
                        if (i % 10 == 0 && i != 0) {
                            drawRadialText("${i}", c, mid, a, paint)
                        } else if (i == 0) {
                            val tri = Path().apply {
                                val p1 = polar(c, outer - bw * 0.15f, a - 0.06f)
                                val p2 = polar(c, outer - bw * 0.15f, a + 0.06f)
                                val p3 = polar(c, inner + bw * 0.25f, a)
                                moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
                            }
                            drawPath(tri, ink)
                        } else if (i < 15 || i % 5 == 0) {
                            val len = if (i % 5 == 0) bw * 0.5f else bw * 0.28f
                            drawLine(ink, polar(c, outer - bw * 0.12f, a), polar(c, outer - bw * 0.12f - len, a), s * 0.003f)
                        }
                    }
                }
                Bezel.GMT -> {
                    for (i in 0 until 24) {
                        val a = angleOf(i / 24f)
                        if (i == 0) {
                            val tri = Path().apply {
                                val p1 = polar(c, outer - bw * 0.15f, a - 0.07f)
                                val p2 = polar(c, outer - bw * 0.15f, a + 0.07f)
                                val p3 = polar(c, inner + bw * 0.25f, a)
                                moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
                            }
                            drawPath(tri, ink)
                        } else if (i % 2 == 0) drawRadialText("$i", c, mid, a, paint)
                        else drawRect(ink, polar(c, mid, a) - Offset(s * 0.004f, s * 0.004f), Size(s * 0.008f, s * 0.008f))
                    }
                }
                else -> {
                    val marks = listOf(500, 400, 300, 250, 200, 180, 160, 140, 120, 110, 100, 90, 80, 75, 70, 65, 60)
                    paint.textSize = bw * 0.40f
                    for (v in marks) {
                        val a = angleOf(60f / v)
                        if (v in listOf(500, 300, 200, 160, 120, 100, 90, 80, 70, 60)) drawRadialText("$v", c, mid, a, paint)
                        else drawLine(ink, polar(c, outer - bw * 0.1f, a), polar(c, outer - bw * 0.35f, a), s * 0.0025f)
                    }
                    drawRadialText("TACHYMÈTRE", c, mid, angleOf(0.04f), paint.apply { textSize = bw * 0.30f; letterSpacing = 0.2f })
                }
            }
        }
        Bezel.FLUTED -> {
            drawPath(ring, metalBrush(m, g.caseBounds))
            clipPath(ring) {
                val n = 72
                val ro = g.caseBounds.width
                for (i in 0 until n) {
                    val a = angleOf(i / n.toFloat())
                    drawLine(
                        if (i % 2 == 0) m.dark.copy(alpha = 0.55f) else m.light.copy(alpha = 0.7f),
                        c, polar(c, ro, a), s * 0.012f,
                    )
                }
            }
        }
        Bezel.SCREWS -> {
            drawPath(ring, metalBrush(m, g.caseBounds, reverse = true))
            // Satinage circulaire
            clipPath(ring) {
                var r = g.dialBounds.width * 0.5f
                while (r < g.caseBounds.width * 0.6f) {
                    drawCircle(Color.White.copy(alpha = 0.05f), r, c, style = Stroke(s * 0.002f))
                    r += s * 0.006f
                }
            }
            val n = when (art.shape) { CaseShape.OCTAGON -> 8; CaseShape.SQUARE -> 8; CaseShape.TONNEAU -> 6; else -> 6 }
            for (i in 0 until n) {
                val a = angleOf((i + 0.5f) / n)
                val r = when (art.shape) {
                    CaseShape.OCTAGON -> g.caseBounds.width * 0.5f * 0.81f
                    CaseShape.SQUARE -> min(
                        rectEdge(g.caseBounds.width / 2 * 0.86f, g.caseBounds.height / 2 * 0.86f, a),
                        g.caseBounds.width * 0.62f,
                    )
                    CaseShape.TONNEAU -> rectEdge(g.caseBounds.width / 2 * 0.86f, g.caseBounds.height / 2 * 0.9f, a)
                    else -> (g.caseBounds.width / 2 + g.dialBounds.width / 2) / 2
                }
                val p = polar(c, r, a)
                val sr = s * 0.016f
                if (art.shape == CaseShape.OCTAGON) {
                    drawPath(polygon(p, sr, 6, a), metalBrush(Metal.WHITE_GOLD, Rect(p, sr)))
                } else {
                    drawCircle(metalBrush(Metal.WHITE_GOLD, Rect(p, sr)), sr, p)
                }
                drawLine(Color.Black.copy(alpha = 0.55f), polar(p, sr * 0.7f, a + 0.8f), polar(p, sr * 0.7f, a + 0.8f + PI.toFloat()), s * 0.003f)
            }
        }
        Bezel.DIAMONDS -> {
            drawPath(ring, metalBrush(m, g.caseBounds))
            val rnd = Random(11)
            val step = s * 0.026f
            var t = 0f
            val n = 44
            for (i in 0 until n) {
                val a = angleOf(i / n.toFloat())
                val r = (rectEdge(g.caseBounds.width / 2, g.caseBounds.height / 2, a) + g.edge(a)) / 2
                val p = polar(c, r, a)
                drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFD8DDE0), Color(0xFF9AA0A4)), p + Offset(-step * 0.15f, -step * 0.15f), step * 0.5f), step * 0.42f, p)
                if (rnd.nextFloat() > 0.6f) drawCircle(Color.White, step * 0.08f, p + Offset(-step * 0.12f, -step * 0.12f))
                t += step
            }
        }
    }
}

private fun DrawScope.drawDial(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val b = g.dialBounds
    val d = art.dial
    drawRect(Brush.radialGradient(listOf(d.lighten(0.10f), d, d.darken(0.25f)), c, b.width * 0.75f), b.topLeft, b.size)
    when (art.texture) {
        DialTexture.SUNBURST -> {
            drawCircle(
                Brush.sweepGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.10f), Color.White.copy(alpha = 0.16f),
                        Color.Black.copy(alpha = 0.10f), Color.White.copy(alpha = 0.16f),
                    ), c,
                ),
                b.width, c,
            )
            for (i in 0 until 180) drawLine(Color.White.copy(alpha = 0.025f), c, polar(c, b.width, angleOf(i / 180f)), s * 0.002f)
        }
        DialTexture.GUILLOCHE -> {
            // Clous de Paris et cercles concentriques gravés
            var r = s * 0.004f
            while (r < b.width * 0.6f) {
                drawCircle(Color.Black.copy(alpha = 0.06f), r, c, style = Stroke(s * 0.0015f))
                r += s * 0.0045f
            }
            for (i in 0 until 48) {
                val a = angleOf(i / 48f)
                drawCircle(Color.White.copy(alpha = 0.05f), b.width * 0.22f, polar(c, b.width * 0.12f, a), style = Stroke(s * 0.0015f))
            }
            drawCircle(d.darken(0.05f), b.width * 0.43f, c, style = Stroke(b.width * 0.12f))
        }
        DialTexture.TAPISSERIE -> {
            val step = s * 0.022f
            var y = b.top
            while (y < b.bottom) {
                var x = b.left
                while (x < b.right) {
                    drawRect(d.lighten(0.10f), Offset(x + step * 0.12f, y + step * 0.12f), Size(step * 0.76f, step * 0.76f))
                    drawRect(Color.Black.copy(alpha = 0.25f), Offset(x + step * 0.5f, y + step * 0.5f), Size(step * 0.38f, step * 0.38f))
                    x += step
                }
                y += step
            }
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)), c, b.width * 0.7f), b.topLeft, b.size)
        }
        DialTexture.EMBOSSED_LINES -> {
            var y = b.top
            var i = 0
            while (y < b.bottom) {
                drawLine(if (i % 2 == 0) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.18f), Offset(b.left, y), Offset(b.right, y), s * 0.006f)
                y += s * 0.009f; i++
            }
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.40f)), c, b.width * 0.75f), b.topLeft, b.size)
        }
        DialTexture.SNOWFLAKE -> {
            val rnd = Random(3)
            repeat(900) {
                val p = Offset(b.left + rnd.nextFloat() * b.width, b.top + rnd.nextFloat() * b.height)
                drawCircle(if (rnd.nextBoolean()) Color.White.copy(alpha = 0.9f) else Color(0xFFCFCFCF).copy(alpha = 0.5f), s * (0.002f + rnd.nextFloat() * 0.004f), p)
            }
        }
        DialTexture.PLAIN -> Unit
        DialTexture.SKELETON -> {
            drawRect(Color(0xFF151515), b.topLeft, b.size)
            val rnd = Random(5)
            repeat(9) {
                val p = Offset(b.left + b.width * (0.15f + rnd.nextFloat() * 0.7f), b.top + b.height * (0.15f + rnd.nextFloat() * 0.7f))
                val r = s * (0.03f + rnd.nextFloat() * 0.06f)
                drawGear(p, r, s, if (it % 3 == 0) Color(0xFFB79A6A) else Color(0xFF8E8E8E))
            }
            // Ponts
            for (a in listOf(0.3f, 1.9f, 3.6f, 5.1f)) {
                drawLine(Color(0xFF5A5A5A), polar(c, b.width * 0.05f, a), polar(c, b.width * 0.6f, a), s * 0.035f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.10f), polar(c, b.width * 0.05f, a), polar(c, b.width * 0.6f, a), s * 0.006f, cap = StrokeCap.Round)
            }
        }
    }
    // Rehaut avec minuterie
    if (art.indices != Indices.NONE && art.texture != DialTexture.SKELETON) {
        val ink = if (d.luminance() > 0.45f) Color(0xFF2A2724) else Color(0xFFE9E4D8)
        for (i in 0 until 60) {
            val a = angleOf(i / 60f)
            val e = g.edge(a)
            val len = if (i % 5 == 0) s * 0.016f else s * 0.009f
            drawLine(ink.copy(alpha = 0.75f), polar(c, e * 0.97f, a), polar(c, e * 0.97f - len, a), s * 0.0022f)
        }
    }
}

private fun DrawScope.drawGear(p: Offset, r: Float, s: Float, color: Color) {
    val teeth = (r / s * 220).toInt().coerceIn(10, 30)
    for (i in 0 until teeth) {
        val a = (i * 2 * PI / teeth).toFloat()
        drawLine(color, polar(p, r * 0.85f, a), polar(p, r * 1.05f, a), s * 0.006f)
    }
    drawCircle(color, r * 0.9f, p, style = Stroke(s * 0.008f))
    for (i in 0 until 5) drawLine(color, p, polar(p, r * 0.88f, (i * 2 * PI / 5).toFloat()), s * 0.006f)
    drawCircle(Color(0xFF8A2A2A), r * 0.12f, p)
}

private fun textPaint(color: Color, size: Float, bold: Boolean = false, italic: Boolean = false, serif: Boolean = false) = Paint().apply {
    isAntiAlias = true
    this.color = color.toArgb()
    textSize = size
    textAlign = Paint.Align.CENTER
    val style = when {
        bold && italic -> Typeface.BOLD_ITALIC
        bold -> Typeface.BOLD
        italic -> Typeface.ITALIC
        else -> Typeface.NORMAL
    }
    typeface = Typeface.create(if (serif) Typeface.SERIF else Typeface.SANS_SERIF, style)
}

private fun DrawScope.drawRadialText(text: String, c: Offset, r: Float, a: Float, paint: Paint) {
    val p = polar(c, r, a)
    val deg = Math.toDegrees(a.toDouble()).toFloat() + 90f
    val flip = sin(a) > 0.2f
    rotate(if (flip) deg + 180f else deg, p) {
        drawContext.canvas.nativeCanvas.drawText(text, p.x, p.y - (paint.ascent() + paint.descent()) / 2, paint)
    }
}

private fun DrawScope.drawUprightText(text: String, p: Offset, paint: Paint) {
    drawContext.canvas.nativeCanvas.drawText(text, p.x, p.y - (paint.ascent() + paint.descent()) / 2, paint)
}

/** Positions des compteurs selon leur nombre (angle en fraction de tour). */
private fun subdialPositions(art: WatchArt): List<Float> = when (art.subdials) {
    1 -> if (art.shape == CaseShape.CUSHION) listOf(0.75f) else listOf(0.5f)
    2 -> when {
        art.moonphase -> listOf(0.25f, 0.75f)
        art.indices == Indices.ROMAN -> listOf(0.25f, 0.5f) // Lange 1 : décentré
        art.indices == Indices.ARABIC && art.texture != DialTexture.SKELETON -> listOf(0f, 0.5f)
        else -> listOf(0.25f, 0.75f)
    }
    3 -> listOf(0.25f, 0.5f, 0.75f)
    else -> emptyList()
}

private fun DrawScope.drawIndices(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val dark = art.dial.luminance() < 0.45f
    val applied = when (art.metal) {
        Metal.YELLOW_GOLD, Metal.ROLESOR -> Metal.YELLOW_GOLD
        Metal.ROSE_GOLD -> Metal.ROSE_GOLD
        else -> Metal.WHITE_GOLD
    }
    val lume = Color(0xFFF3EEDC)
    val occupied = subdialPositions(art).map { (it * 12).toInt() % 12 }.toSet() +
        (if (art.date && art.subdials == 0) setOf(3) else emptySet())
    val textInk = if (dark) Color(0xFFEDE7D9) else Color(0xFF1E1B18)

    for (h in 0 until 12) {
        val a = angleOf(h / 12f)
        val e = g.edge(a)
        if (h in occupied && art.indices != Indices.ROMAN) continue
        when (art.indices) {
            Indices.BATON -> {
                val len = e * 0.16f
                val w = if (h == 0) s * 0.011f else s * 0.008f
                val r0 = e * 0.88f
                for (dx in if (h == 0) listOf(-1.4f, 1.4f) else listOf(0f)) {
                    val off = Offset(-sin(a), cos(a)) * (w * dx)
                    drawLine(applied.dark, polar(c, r0, a) + off, polar(c, r0 - len, a) + off, w * 1.35f)
                    drawLine(Brush.linearGradient(listOf(applied.light, applied.mid)), polar(c, r0, a) + off, polar(c, r0 - len, a) + off, w)
                    if (dark && art.texture == DialTexture.PLAIN) drawLine(lume, polar(c, r0 - len * 0.15f, a) + off, polar(c, r0 - len * 0.85f, a) + off, w * 0.45f)
                }
            }
            Indices.DIVER -> {
                val r0 = e * 0.82f
                when (h) {
                    0 -> {
                        val tri = Path().apply {
                            val p1 = polar(c, e * 0.92f, a - 0.09f); val p2 = polar(c, e * 0.92f, a + 0.09f); val p3 = polar(c, e * 0.74f, a)
                            moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
                        }
                        drawPath(tri, applied.mid); drawPath(tri, lume, style = Stroke(s * 0.002f))
                        val inner = Path().apply {
                            val p1 = polar(c, e * 0.895f, a - 0.065f); val p2 = polar(c, e * 0.895f, a + 0.065f); val p3 = polar(c, e * 0.775f, a)
                            moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
                        }
                        drawPath(inner, lume)
                    }
                    3, 6, 9 -> {
                        drawLine(applied.mid, polar(c, e * 0.92f, a), polar(c, e * 0.72f, a), s * 0.026f)
                        drawLine(lume, polar(c, e * 0.91f, a), polar(c, e * 0.73f, a), s * 0.019f)
                    }
                    else -> {
                        drawCircle(applied.mid, s * 0.019f, polar(c, r0 + e * 0.02f, a))
                        drawCircle(lume, s * 0.015f, polar(c, r0 + e * 0.02f, a))
                    }
                }
            }
            Indices.ROMAN -> {
                if (h in occupied && art.subdials > 0) continue
                val numerals = listOf("XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI")
                val paint = textPaint(textInk, s * if (g.round) 0.045f else 0.036f, serif = true)
                paint.textScaleX = if (g.round) 1f else 0.78f
                if (g.round) drawRadialText(numerals[h], c, e * 0.76f, a, paint) else drawRadialText(numerals[h], c, e * 0.84f, a, paint)
            }
            Indices.ARABIC -> {
                val label = if (h == 0) "12" else "$h"
                val big = h % 3 == 0
                if (!big && art.shape != CaseShape.RECTANGLE) {
                    drawLine(applied.mid, polar(c, e * 0.88f, a), polar(c, e * 0.78f, a), s * 0.009f)
                    continue
                }
                val paint = textPaint(if (dark) lume else Color(0xFF1E1B18), s * (if (big) 0.068f else 0.045f), bold = dark, serif = !dark)
                drawUprightText(label, polar(c, e * 0.76f, a), paint)
            }
            Indices.BREGUET -> {
                val paint = textPaint(Color(0xFF2A2C38), s * 0.048f, italic = true, serif = true)
                drawUprightText(if (h == 0) "12" else "$h", polar(c, e * 0.75f, a), paint)
            }
            Indices.NONE -> Unit
        }
    }
}

private fun DrawScope.drawSubdials(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val positions = subdialPositions(art)
    if (positions.isEmpty()) return
    val dark = art.dial.luminance() < 0.45f
    val skeleton = art.texture == DialTexture.SKELETON
    val r = s * when (art.subdials) { 1 -> 0.055f; 2 -> 0.062f; else -> 0.052f }
    positions.forEachIndexed { i, f ->
        val a = angleOf(f)
        val dist = g.edge(a) * when {
            art.indices == Indices.ROMAN && art.subdials == 2 -> 0.45f
            art.subdials == 1 -> 0.52f
            else -> 0.47f
        }
        val p = polar(c, dist, a)
        val face = when {
            skeleton -> Color(0xFF0E0E0E).copy(alpha = 0.85f)
            art.subdials == 3 && !dark && art.indices == Indices.BATON -> Color(0xFF151515) // Daytona panda inversé
            dark -> art.dial.lighten(0.08f)
            else -> art.dial.darken(0.06f)
        }
        val ink = if (face.luminance() < 0.4f) Color(0xFFE6E0D2) else Color(0xFF26231F)
        if (art.moonphase && i == 0 && art.subdials == 2) {
            // Phase de lune à 6 h en plus des deux compteurs
            val mp = polar(c, g.edge(angleOf(0.5f)) * 0.5f, angleOf(0.5f))
            drawArc(Color(0xFF181C24), 180f, 180f, true, mp - Offset(r, r * 0.9f), Size(r * 2, r * 1.8f))
            drawCircle(Color(0xFFE2C27A), r * 0.32f, mp + Offset(-r * 0.15f, -r * 0.4f))
            drawCircle(Color(0xFFE8E0C8), s * 0.003f, mp + Offset(r * 0.45f, -r * 0.55f))
            drawCircle(Color(0xFFE8E0C8), s * 0.003f, mp + Offset(r * 0.5f, -r * 0.25f))
            drawLine(ink, mp + Offset(-r, 0f), mp + Offset(r, 0f), s * 0.003f)
        }
        drawCircle(face, r, p)
        if (!dark || skeleton) drawCircle(Color.Black.copy(alpha = 0.18f), r, p, style = Stroke(s * 0.003f))
        else drawCircle(Color.White.copy(alpha = 0.15f), r, p, style = Stroke(s * 0.002f))
        // Fins cercles concentriques (azurage)
        var rr = r * 0.2f
        while (rr < r) { drawCircle(ink.copy(alpha = 0.07f), rr, p, style = Stroke(s * 0.0012f)); rr += s * 0.004f }
        for (k in 0 until 12) {
            val ka = angleOf(k / 12f)
            drawLine(ink, polar(p, r * 0.92f, ka), polar(p, r * if (k % 3 == 0) 0.70f else 0.80f, ka), s * 0.0025f)
        }
        val handA = angleOf(0.12f + i * 0.31f)
        drawLine(ink, p, polar(p, r * 0.82f, handA), s * 0.004f, cap = StrokeCap.Round)
        drawCircle(ink, s * 0.006f, p)
    }
}

private fun DrawScope.drawDate(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    if (!art.date) return
    val big = art.indices == Indices.ROMAN && art.subdials == 2 // Grande date Lange
    if (big) {
        val p = polar(c, g.edge(angleOf(0.08f)) * 0.45f, angleOf(0.08f))
        val w = s * 0.042f; val h = s * 0.05f
        for ((k, d) in listOf("1", "5").withIndex()) {
            val r = Rect(p.x - w + k * w * 1.06f, p.y - h / 2, p.x + k * w * 1.06f, p.y + h / 2)
            drawRect(Color(0xFF7A6A50), r.topLeft - Offset(s * 0.003f, s * 0.003f), Size(r.width + s * 0.006f, r.height + s * 0.006f))
            drawRect(Color.White, r.topLeft, r.size)
            drawUprightText(d, r.center, textPaint(Color.Black, h * 0.75f, bold = true))
        }
        return
    }
    val f = when {
        art.subdials == 3 -> 0.375f
        art.subdials == 2 && subdialPositions(art).contains(0.25f) -> 0.5f
        else -> 0.25f
    }
    val a = angleOf(f)
    val p = polar(c, g.edge(a) * 0.72f, a)
    val w = s * 0.058f; val h = s * 0.044f
    val bg = if (art.dial.luminance() < 0.3f && art.texture == DialTexture.PLAIN) Color.White else Color(0xFFF7F4EC)
    drawRect(Color.Black.copy(alpha = 0.35f), Offset(p.x - w / 2 - s * 0.003f, p.y - h / 2 - s * 0.003f), Size(w + s * 0.006f, h + s * 0.006f))
    drawRect(bg, Offset(p.x - w / 2, p.y - h / 2), Size(w, h))
    drawUprightText("15", p, textPaint(Color(0xFF111111), h * 0.72f, bold = true))
}

private fun DrawScope.drawHands(art: WatchArt, g: Geometry, c: Offset, s: Float) {
    val e = min(g.dialBounds.width, g.dialBounds.height) / 2
    val dark = art.dial.luminance() < 0.45f
    val handMetal = when (art.metal) {
        Metal.YELLOW_GOLD, Metal.ROLESOR -> Metal.YELLOW_GOLD
        Metal.ROSE_GOLD -> Metal.ROSE_GOLD
        else -> Metal.WHITE_GOLD
    }
    val color = art.hands
    val lume = Color(0xFFF3EEDC)
    val hourA = angleOf((10f + 9f / 60f) / 12f)
    val minA = angleOf(9f / 60f)
    val secA = angleOf(35f / 60f)

    fun handPath(len: Float, width: Float, a: Float, breguet: Boolean): Path = Path().apply {
        val tip = polar(c, len, a)
        val back = polar(c, -len * 0.12f, a)
        val nx = -sin(a); val ny = cos(a)
        if (breguet) {
            moveTo(back.x + nx * width * 0.3f, back.y + ny * width * 0.3f)
            lineTo(tip.x, tip.y)
            lineTo(back.x - nx * width * 0.3f, back.y - ny * width * 0.3f)
            close()
        } else {
            val mid = polar(c, len * 0.18f, a)
            moveTo(back.x + nx * width * 0.35f, back.y + ny * width * 0.35f)
            lineTo(mid.x + nx * width / 2, mid.y + ny * width / 2)
            lineTo(tip.x, tip.y)
            lineTo(mid.x - nx * width / 2, mid.y - ny * width / 2)
            lineTo(back.x - nx * width * 0.35f, back.y - ny * width * 0.35f)
            close()
        }
    }

    val breguet = art.indices == Indices.BREGUET
    for ((len, w, a) in listOf(Triple(e * 0.55f, s * 0.026f, hourA), Triple(e * 0.82f, s * 0.019f, minA))) {
        val path = handPath(len, w, a, breguet)
        // Ombre
        translate(s * 0.006f, s * 0.010f) { drawPath(path, Color.Black.copy(alpha = 0.30f)) }
        if (color != null) drawPath(path, color)
        else drawPath(path, Brush.linearGradient(listOf(handMetal.light, handMetal.mid, handMetal.dark), polar(c, len, a), c))
        if (breguet) {
            val pomme = polar(c, len * 0.78f, a)
            drawCircle(color ?: handMetal.mid, w * 0.42f, pomme, style = Stroke(s * 0.004f))
        } else if (dark && color == null) {
            drawLine(lume, polar(c, len * 0.25f, a), polar(c, len * 0.86f, a), w * 0.38f, cap = StrokeCap.Round)
        }
    }
    val sec = art.seconds ?: color ?: handMetal.mid
    val secLen = e * 0.88f
    if (art.subdials == 0 || art.subdials == 3 || art.texture == DialTexture.SKELETON) {
        translate(s * 0.005f, s * 0.008f) { drawLine(Color.Black.copy(alpha = 0.25f), polar(c, -e * 0.2f, secA), polar(c, secLen, secA), s * 0.004f) }
        drawLine(sec, polar(c, -e * 0.2f, secA), polar(c, secLen, secA), s * 0.0045f, cap = StrokeCap.Round)
        if (art.indices == Indices.DIVER) {
            drawCircle(sec, s * 0.014f, polar(c, secLen * 0.72f, secA))
            drawCircle(lume, s * 0.010f, polar(c, secLen * 0.72f, secA))
        }
    }
    drawCircle(Brush.radialGradient(listOf(handMetal.light, handMetal.dark), c, s * 0.02f), s * 0.016f, c)
    drawCircle(sec, s * 0.006f, c)
}

private fun Color.lighten(f: Float) = Color(red + (1 - red) * f, green + (1 - green) * f, blue + (1 - blue) * f, alpha)
private fun Color.darken(f: Float) = Color(red * (1 - f), green * (1 - f), blue * (1 - f), alpha)
