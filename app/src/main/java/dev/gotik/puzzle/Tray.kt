package dev.gotik.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp

data class Piece(val cells: List<Pair<Int, Int>>) {
    val rows: Int get() = cells.maxOf { it.first } + 1
    val cols: Int get() = cells.maxOf { it.second } + 1
}

private val BASE = listOf(
    "X", "XX", "XXX", "XXXX", "XXXXX",
    "XX/XX", "XXX/XXX/XXX", "XXX/XXX",
    "X./XX", "X../X../XXX",
    "X./X./XX", ".X/.X/XX",
    "XXX/.X.", ".XX/XX.", "XX./.XX"
)

private fun parse(s: String): List<Pair<Int, Int>> {
    val out = ArrayList<Pair<Int, Int>>()
    s.split("/").forEachIndexed { r, line ->
        line.forEachIndexed { c, ch -> if (ch == 'X') out.add(r to c) }
    }
    return out
}

private fun rotate(cells: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
    val maxR = cells.maxOf { it.first }
    return cells.map { (r, c) -> c to (maxR - r) }
}

private fun norm(cells: List<Pair<Int, Int>>): List<Pair<Int, Int>> =
    cells.sortedWith(compareBy({ it.first }, { it.second }))

val ALL_PIECES: List<Piece> = run {
    val seen = LinkedHashSet<List<Pair<Int, Int>>>()
    for (b in BASE) {
        var cur = norm(parse(b))
        repeat(4) {
            seen.add(cur)
            cur = norm(rotate(cur))
        }
    }
    seen.map { Piece(it) }
}

fun randomPiece(): Piece = ALL_PIECES.random()

@Composable
fun Tray(
    pieces: List<Piece?>,
    hiddenIndex: Int,
    onDragStart: (Int, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ds by rememberUpdatedState(onDragStart)
    val dm by rememberUpdatedState(onDrag)
    val de by rememberUpdatedState(onDragEnd)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val k = maxWidth.value / 556f
        val slotPos = remember { Array(3) { Offset.Zero } }
        Row(Modifier.fillMaxWidth().height((5 * 32f * k + 16f * k).dp)) {
            for (i in 0 until 3) {
                Canvas(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onGloballyPositioned { slotPos[i] = it.positionInRoot() }
                        .pointerInput(i) {
                            detectDragGestures(
                                onDragStart = { off -> ds(i, slotPos[i] + off) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    dm(slotPos[i] + change.position)
                                },
                                onDragEnd = { de() },
                                onDragCancel = { de() }
                            )
                        }
                ) {
                    val p = pieces[i]
                    if (p != null && i != hiddenIndex) {
                        val cell = (29f * k).dp.toPx()
                        val step = (32f * k).dp.toPx()
                        val w = (p.cols - 1) * step + cell
                        val h = (p.rows - 1) * step + cell
                        val ox = (size.width - w) / 2f
                        val oy = (size.height - h) / 2f
                        for ((r, c) in p.cells) drawStone(ox + c * step, oy + r * step, cell)
                    }
                }
            }
        }
    }
}
