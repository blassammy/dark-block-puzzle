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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.max


class BoardGeo(val width: Float) {
    val pad = width * 0.025f
    val gap = width * 0.0054f
    val cell = (width - 2 * pad - 9 * gap) / 10f
    val step = cell + gap
}

fun canPlace(grid: List<Boolean>, p: Piece, r0: Int, c0: Int): Boolean {
    for ((r, c) in p.cells) {
        val rr = r0 + r
        val cc = c0 + c
        if (rr < 0 || rr > 9 || cc < 0 || cc > 9) return false
        if (grid[rr * 10 + cc]) return false
    }
    return true
}

fun fits(grid: List<Boolean>, p: Piece): Boolean {
    for (r0 in 0..(10 - p.rows)) {
        for (c0 in 0..(10 - p.cols)) {
            if (canPlace(grid, p, r0, c0)) return true
        }
    }
    return false
}

@Composable
fun Board(
    filled: List<Boolean>,
    ghost: Set<Int>,
    onPlaced: (Offset, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .onGloballyPositioned { onPlaced(it.positionInRoot(), it.size.width.toFloat()) }
    ) {
        val w = size.width
        val g = BoardGeo(w)
        val fw = max(1f, w * CurrentTheme.frameWidth)
        drawRect(CurrentTheme.frameFill, Offset(0f, 0f), Size(w, w))
        drawRect(
            color = CurrentTheme.frameColor,
            topLeft = Offset(fw / 2, fw / 2),
            size = Size(w - fw, w - fw),
            style = Stroke(width = fw)
        )
        for (r in 0 until 10) {
            for (c in 0 until 10) {
                val x = g.pad + c * g.step
                val y = g.pad + r * g.step
                val idx = r * 10 + c
                if (filled[idx]) drawStone(x, y, g.cell) else drawPit(x, y, g.cell)
                if (ghost.contains(idx)) drawRect(CurrentTheme.ghostColor, Offset(x, y), Size(g.cell, g.cell))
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
    val t = s * CurrentTheme.pitEdge
    drawRect(CurrentTheme.emptyFill, Offset(x, y), Size(s, s))
    val tl = Offset(x, y)
    val tr = Offset(x + s, y)
    val br = Offset(x + s, y + s)
    val bl = Offset(x, y + s)
    val itl = Offset(x + t, y + t)
    val itr = Offset(x + s - t, y + t)
    val ibr = Offset(x + s - t, y + s - t)
    val ibl = Offset(x + t, y + s - t)
    quad(CurrentTheme.pitDark, tl, tr, itr, itl)
    quad(CurrentTheme.pitDark, tl, itl, ibl, bl)
    quad(CurrentTheme.pitRight, tr, br, ibr, itr)
    quad(CurrentTheme.pitBottom, bl, br, ibr, ibl)
}

internal fun DrawScope.drawStone(x: Float, y: Float, s: Float) {
    val l = max(1f, s * CurrentTheme.bevel)
    drawRect(CurrentTheme.stoneFill, Offset(x, y), Size(s, s))
    drawRect(CurrentTheme.stoneLeft, Offset(x, y), Size(l, s))
    drawRect(CurrentTheme.stoneTop, Offset(x, y), Size(s, l))
    drawRect(CurrentTheme.stoneShadow, Offset(x + s - l, y), Size(l, s))
    drawRect(CurrentTheme.stoneShadow, Offset(x, y + s - l), Size(s, l))
}
