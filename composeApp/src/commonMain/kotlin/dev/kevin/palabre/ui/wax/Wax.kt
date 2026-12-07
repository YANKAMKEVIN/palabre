package dev.kevin.palabre.ui.wax

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

/**
 * Le pagne wax sur lequel tout est posé : un fond indigo imprimé de ronds safran cerclés de rouge et
 * semé de petits points crème, comme le tissu de la planche. Le motif ondule doucement, colonne après
 * colonne, comme un tissu au vent (voir [idlePhase] : immobile si le système demande moins d'animations
 * et pendant les parcours automatisés). Le contenu se pose par-dessus.
 */
@Composable
fun Pagne(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val wind = idlePhase(WAVE_MS, backAndForth = false)
    Box(modifier.fillMaxSize().clipToBounds().wax(wind), content = content)
}

/**
 * Imprime le pagne sur la surface. Le motif est découpé en colonnes une fois par taille (dans un
 * `drawWithCache`) ; pendant l'ondulation, chaque colonne est seulement décalée : aucune allocation par image.
 */
fun Modifier.wax(wind: State<Float>): Modifier =
    drawWithCache {
        val half = TILE.toPx() / 2
        val columns = ceil(size.width / half).toInt() + 2
        val rows = ceil(size.height / half).toInt() + 2
        val disc = DISC.toPx()
        val ring = RING.toPx()
        val dot = DOT.toPx()
        val ronds = Array(columns) { Path() }
        val cercles = Array(columns) { Path() }
        val points = Array(columns) { Path() }
        for (j in 0 until columns) {
            val x = (j - 1) * half
            for (i in -1 until rows) {
                val y = i * half
                // Un rond tous les deux pas, en quinconce comme sur la planche ; un point crème à chaque pas.
                if (j % 2 == 0 && i % 2 != 0) {
                    ronds[j].addOval(Rect(Offset(x, y), disc))
                    cercles[j].addOval(Rect(Offset(x, y), ring))
                }
                points[j].moveTo(x, y)
                points[j].arcTo(Rect(Offset(x, y), dot), 0f, QUARTER, forceMoveTo = false)
                points[j].close()
            }
        }
        val ringStroke = Stroke(RING_WIDTH.toPx())
        val amplitude = AMPLITUDE.toPx()
        onDrawBehind {
            drawRect(PalabreColors.Indigo)
            val t = wind.value * 2 * PI.toFloat()
            for (j in 0 until columns) {
                val dy = amplitude * sin(t + j * WAVE_STEP)
                translate(left = 0f, top = dy) {
                    drawPath(points[j], PalabreColors.Creme)
                    drawPath(cercles[j], PalabreColors.Rouge, style = ringStroke)
                    drawPath(ronds[j], PalabreColors.Safran)
                }
            }
        }
    }

private val TILE = 56.dp
private val DISC = 9.5.dp
private val RING = 20.dp
private val RING_WIDTH = 4.5.dp
private val DOT = 5.5.dp
private val AMPLITUDE = 2.5.dp
private const val QUARTER = 90f
private const val WAVE_MS = 7_000
private const val WAVE_STEP = 0.55f
