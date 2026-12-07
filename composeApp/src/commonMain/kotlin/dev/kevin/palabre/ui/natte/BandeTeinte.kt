package dev.kevin.palabre.ui.natte

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * La bande de natte teinte à l'orange : la forme du bouton principal. Tressée en chevrons, bordée en haut
 * et en bas d'un galon violet cousu, effrangée aux deux bouts, posée sur la natte avec son ombre.
 */
fun Modifier.bandeTeinte(): Modifier =
    drawWithCache {
        val fringe = FRINGE.toPx()
        val drop = DROP.toPx()
        val band = Rect(fringe, 0f, size.width - fringe, size.height - drop)
        val galon = GALON.toPx()
        val weave = Rect(band.left, band.top + galon, band.right, band.bottom - galon)
        val tissage = tisser(weave, STRAND.toPx(), ROW.toPx(), band = 2)
        val weft = Stroke(WEFT.toPx())
        val stitch = coutureStroke(STITCH_WIDTH.toPx(), STITCH.toPx())
        val threads = Path()
        val pitch = THREAD_PITCH.toPx()
        var y = band.top + pitch / 2
        var k = 0
        while (y < band.bottom) {
            val len = fringe * (FRINGE_MIN + (k % 3) * FRINGE_STEP)
            threads.moveTo(band.left, y)
            threads.lineTo(band.left - len, y + pitch * 0.2f)
            threads.moveTo(band.right, y)
            threads.lineTo(band.right + len, y - pitch * 0.2f)
            y += pitch
            k++
        }
        val threadStroke = Stroke(THREAD_WIDTH.toPx())
        val top = Rect(band.left, band.top, band.right, band.top + galon)
        val bottom = Rect(band.left, band.bottom - galon, band.right, band.bottom)
        onDrawBehind {
            drawRect(PalabreColors.BoisSombre, Offset(band.left + drop, band.top + drop), band.size, alpha = SHADOW_ALPHA)
            drawPath(threads, PalabreColors.OrangeBrule, style = threadStroke)
            drawRect(PalabreColors.Orange, band.topLeft, band.size)
            clipRect(weave.left, weave.top, weave.right, weave.bottom) {
                drawTissage(
                    tissage,
                    PalabreColors.Orange,
                    PalabreColors.OrangeBrule.copy(alpha = SHADE_ALPHA),
                    PalabreColors.OrangeBrule.copy(alpha = WEFT_ALPHA),
                    weft,
                )
            }
            drawGalon(top, galon, stitch)
            drawGalon(bottom, galon, stitch)
            drawRect(PalabreColors.PailleClaire, Offset(band.left, top.bottom), Size(band.width, HIGHLIGHT), alpha = HIGHLIGHT_ALPHA)
        }
    }

/** Le galon violet cousu au fil de paille, en haut ou en bas de la bande. */
private fun DrawScope.drawGalon(
    g: Rect,
    galon: Float,
    stitch: Stroke,
) {
    drawRect(PalabreColors.Violet, g.topLeft, g.size)
    drawLine(
        PalabreColors.Paille,
        Offset(g.left + galon, g.center.y),
        Offset(g.right - galon, g.center.y),
        stitch.width,
        pathEffect = stitch.pathEffect,
    )
}

private val FRINGE = 7.dp
private val DROP = 3.dp
private val GALON = 6.dp
private val STRAND = 13.dp
private val ROW = 8.dp
private val WEFT = 0.8.dp
private val STITCH = 4.dp
private val STITCH_WIDTH = 1.4.dp
private val THREAD_PITCH = 4.dp
private val THREAD_WIDTH = 1.5.dp
private const val FRINGE_MIN = 0.55f
private const val FRINGE_STEP = 0.2f
private const val SHADOW_ALPHA = 0.3f
private const val SHADE_ALPHA = 0.22f
private const val WEFT_ALPHA = 0.3f
private const val HIGHLIGHT = 2f
private const val HIGHLIGHT_ALPHA = 0.35f
