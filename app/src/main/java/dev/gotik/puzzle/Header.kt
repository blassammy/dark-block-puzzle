package dev.gotik.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

val Blackletter = FontFamily(Font(R.font.manufacturing_consent))
val Gambetta = FontFamily(Font(R.font.gambetta_medium))


@Composable
fun Header(score: Int, best: Int, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val k = maxWidth.value / 556f
        val d = LocalDensity.current
        fun u(v: Float): Dp = (v * k).dp
        fun t(v: Float) = with(d) { u(v).toSp() }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(u(57f), u(54f))) {
                val r = size.height * (30f / 54f)
                val cx = size.width / 2f
                val cy = size.height - r
                val pts = List(5) { i ->
                    val a = (90.0 + 72.0 * i) * PI / 180.0
                    Offset(cx + r * cos(a).toFloat(), cy + r * sin(a).toFloat())
                }
                val order = intArrayOf(0, 2, 4, 1, 3)
                val p = Path()
                p.moveTo(pts[order[0]].x, pts[order[0]].y)
                for (i in 1..4) p.lineTo(pts[order[i]].x, pts[order[i]].y)
                p.close()
                drawPath(p, CurrentTheme.starColor, style = Stroke(width = max(1f, size.width * 0.03f), join = StrokeJoin.Miter))
            }
            Spacer(Modifier.height(u(4f)))
            Text("Kara Katedral", fontFamily = Blackletter, fontSize = t(64f), color = CurrentTheme.titleColor)
            Text("BLOK BULMACASI", fontFamily = Gambetta, fontSize = t(11f), letterSpacing = t(8f), color = CurrentTheme.subColor)
            Spacer(Modifier.height(u(12f)))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
                Text(label("SKOR", score, k, d))
                Text(label("REKOR", best, k, d))
            }
        }
    }
}

private fun label(name: String, v: Int, k: Float, d: androidx.compose.ui.unit.Density) = buildAnnotatedString {
    val sp = with(d) { (12f * k).dp.toSp() }
    val ls = with(d) { (2.4f * k).dp.toSp() }
    withStyle(SpanStyle(fontFamily = Gambetta, fontSize = sp, letterSpacing = ls, color = CurrentTheme.labelColor)) { append(name + " ") }
    withStyle(SpanStyle(fontFamily = Gambetta, fontSize = sp, letterSpacing = ls, color = CurrentTheme.valueColor)) { append(v.toString().padStart(6, '0')) }
}
