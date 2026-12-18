package dev.gotik.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.max

private val EmptyFill = Color(0xFF060606)
private val PitDark = Color(0xFF000000)
private val PitRight = Color(0xFF2E2E2E)
private val PitBottom = Color(0xFF3A3A3A)
private val StoneFill = Color(0xFF222222)
private val StoneLeft = Color(0xFF323232)
private val StoneTop = Color(0xFF3D3D3D)
private val StoneShadow = Color(0xFF020202)
private val FrameColor = Color(0xFF4A4A4A)

val DemoFilled: Set<Int> = setOf(
    33, 34, 43, 44, 50, 60, 66, 67, 70, 71, 75, 76, 77,
    80, 81, 82, 84, 85, 86, 87, 89,
    90, 91, 92, 93, 94, 96, 97, 98, 99
)

@Composable
fun Board(filled: Set<Int>, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().aspectRatio(1f)) {
        val w = size.width
        val pad = w * 0.025f
        val gap = w * 0.0054f
        val cell = (w - 2 * pad - 9 * gap) / 10f
        val fw = max(1f, w * 0.003f)
        drawRect(
            color = FrameColor,
            topLeft = Offset(fw / 2, fw / 2),
            size = Size(w - fw, w - fw),
            style = Stroke(width = fw)
        )
        for (r in 0 until 10) {
            for (c in 0 until 10) {
                val x = pad + c * (cell + gap)
                val y = pad + r * (cell + gap)
                if (filled.contains(r * 10 + c)) drawStone(x, y, cell) else drawPit(x, y, cell)
            }
        }
    }
}

private fun DrawScope.quad(color: Color, a: Offset, b: Offset, c: Offset, d: Offset) {
    val p = Path()
    p.moveTo(a.x, a.y)
    p.lineTo(b.x, b.y)
    p.lineTo(c.x, c.y)
    p.lineTo(d.x, d.y)
    p.close()
    drawPath(p, color)
}

private fun DrawScope.drawPit(x: Float, y: Float, s: Float) {
    val t = s * 0.09f
    drawRect(EmptyFill, Offset(x, y), Size(s, s))
    val tl = Offset(x, y)
    val tr = Offset(x + s, y)
    val br = Offset(x + s, y + s)
    val bl = Offset(x, y + s)
    val itl = Offset(x + t, y + t)
    val itr = Offset(x + s - t, y + t)
    val ibr = Offset(x + s - t, y + s - t)
    val ibl = Offset(x + t, y + s - t)
    quad(PitDark, tl, tr, itr, itl)
    quad(PitDark, tl, itl, ibl, bl)
    quad(PitRight, tr, br, ibr, itr)
    quad(PitBottom, bl, br, ibr, ibl)
}

private fun DrawScope.drawStone(x: Float, y: Float, s: Float) {
    val l = max(1f, s * 0.025f)
    drawRect(StoneFill, Offset(x, y), Size(s, s))
    drawRect(StoneLeft, Offset(x, y), Size(l, s))
    drawRect(StoneTop, Offset(x, y), Size(s, l))
    drawRect(StoneShadow, Offset(x + s - l, y), Size(l, s))
    drawRect(StoneShadow, Offset(x, y + s - l), Size(s, l))
}
