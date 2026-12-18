package dev.gotik.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private class Drop(val origin: Offset, val r: Int, val c: Int, val valid: Boolean)

@Composable
fun GameScreen(initialBest: Int, onBest: (Int) -> Unit, onTheme: (String) -> Unit) {
    val grid = remember { mutableStateListOf<Boolean>().apply { repeat(100) { add(false) } } }
    val tray = remember { mutableStateListOf<Piece?>(randomPiece(), randomPiece(), randomPiece()) }
    var score by remember { mutableStateOf(0) }
    var best by remember { mutableStateOf(initialBest) }
    var over by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableStateOf(-1) }
    var finger by remember { mutableStateOf(Offset.Zero) }
    var boardPos by remember { mutableStateOf(Offset.Zero) }
    var boardW by remember { mutableStateOf(0f) }

    fun computeDrop(): Drop? {
        val idx = dragIndex
        if (idx < 0 || boardW <= 0f) return null
        val pc = tray[idx] ?: return null
        val g = BoardGeo(boardW)
        val pw = (pc.cols - 1) * g.step + g.cell
        val ph = (pc.rows - 1) * g.step + g.cell
        val o = Offset(finger.x - pw / 2f, finger.y - ph - g.cell * 1.2f)
        val c0 = ((o.x - boardPos.x - g.pad) / g.step).roundToInt()
        val r0 = ((o.y - boardPos.y - g.pad) / g.step).roundToInt()
        return Drop(o, r0, c0, canPlace(grid, pc, r0, c0))
    }

    fun place(idx: Int, pc: Piece, r0: Int, c0: Int) {
        for ((r, c) in pc.cells) grid[(r0 + r) * 10 + c0 + c] = true
        val rowsFull = (0 until 10).filter { r -> (0 until 10).all { c -> grid[r * 10 + c] } }
        val colsFull = (0 until 10).filter { c -> (0 until 10).all { r -> grid[r * 10 + c] } }
        for (r in rowsFull) for (c in 0 until 10) grid[r * 10 + c] = false
        for (c in colsFull) for (r in 0 until 10) grid[r * 10 + c] = false
        val n = rowsFull.size + colsFull.size
        score += pc.cells.size + 10 * n * n
        if (score > best) {
            best = score
            onBest(best)
        }
        tray[idx] = randomPiece()
        if (tray.none { p -> p != null && fits(grid, p) }) over = true
    }

    fun endDrag() {
        val idx = dragIndex
        val d = computeDrop()
        val pc = if (idx >= 0) tray[idx] else null
        if (pc != null && d != null && d.valid) place(idx, pc, d.r, d.c)
        dragIndex = -1
    }

    fun restart() {
        for (i in 0 until 100) grid[i] = false
        for (i in 0 until 3) tray[i] = randomPiece()
        score = 0
        over = false
    }

    val drop = computeDrop()
    val dragged = if (dragIndex >= 0) tray[dragIndex] else null
    val ghost: Set<Int> =
        if (dragged != null && drop != null && drop.valid) {
            dragged.cells.map { (r, c) -> (drop.r + r) * 10 + drop.c + c }.toSet()
        } else {
            emptySet()
        }

    Box(Modifier.fillMaxSize().background(CurrentTheme.bg)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().weight(24f), contentAlignment = Alignment.BottomCenter) {
                Header(score, best, Modifier.padding(bottom = 12.dp))
            }
            Board(grid, ghost, { pos, w ->
                boardPos = pos
                boardW = w
            })
            Column(Modifier.fillMaxWidth().weight(34f)) {
                Spacer(Modifier.weight(3f))
                Box(
                    Modifier.fillMaxWidth().weight(15f).background(CurrentTheme.trayPanel).border(2.dp, CurrentTheme.trayBorder),
                    contentAlignment = Alignment.Center
                ) {
                    Tray(
                        tray,
                        dragIndex,
                        { i, p ->
                            if (tray[i] != null && over == false) {
                                dragIndex = i
                                finger = p
                            }
                        },
                        { p -> finger = p },
                        { endDrag() }
                    )
                }
                Spacer(Modifier.weight(16f))
            }
        }
        Text(
            "TEMA: " + CurrentTheme.label,
            fontFamily = Gambetta,
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            color = CurrentTheme.subColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .clickable {
                    val next = if (CurrentTheme === GotikTheme) AhsapTheme else GotikTheme
                    CurrentTheme = next
                    onTheme(next.name)
                }
                .padding(12.dp)
        )
        Canvas(Modifier.fillMaxSize()) {
            if (dragged != null && drop != null && boardW > 0f) {
                val g = BoardGeo(boardW)
                for ((r, c) in dragged.cells) {
                    drawStone(drop.origin.x + c * g.step, drop.origin.y + r * g.step, g.cell)
                }
            }
        }
        if (over) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(CurrentTheme.overlayBg)
                    .pointerInput(Unit) { detectTapGestures { restart() } },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sona Erdi", fontFamily = Blackletter, fontSize = 48.sp, color = CurrentTheme.titleColor)
                    Spacer(Modifier.padding(top = 12.dp))
                    Text(
                        "YENİDEN BAŞLAMAK İÇİN DOKUN",
                        fontFamily = Gambetta,
                        fontSize = 12.sp,
                        letterSpacing = 3.sp,
                        color = CurrentTheme.subColor
                    )
                }
            }
        }
    }
}
