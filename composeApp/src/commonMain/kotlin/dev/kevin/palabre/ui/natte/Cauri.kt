package dev.kevin.palabre.ui.natte

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * Un cauri vu par sa face fendue : la coquille de nacre, son ombre, la fente et ses dents. C'est la
 * monnaie des scores de Palabre. [length] est la longueur de la coquille, [degrees] son orientation.
 */
fun DrawScope.drawCauri(
    center: Offset,
    length: Float,
    degrees: Float = 0f,
    alpha: Float = 1f,
) {
    val width = length * WIDTH_RATIO
    rotate(degrees, center) {
        val topLeft = Offset(center.x - width / 2, center.y - length / 2)
        drawOval(PalabreColors.BoisSombre, Offset(topLeft.x, topLeft.y + length * DROP), Size(width, length), alpha = alpha * SHADOW)
        drawOval(PalabreColors.CauriOmbre, topLeft, Size(width, length), alpha = alpha)
        drawOval(
            PalabreColors.Cauri,
            Offset(topLeft.x + width * RIM, topLeft.y),
            Size(width * (1 - RIM * 2), length * SHELL),
            alpha = alpha,
        )
        val slit = length * SLIT
        val stroke = length * SLIT_WIDTH
        drawLine(
            PalabreColors.CauriFente,
            Offset(center.x, center.y - slit),
            Offset(center.x, center.y + slit),
            stroke,
            StrokeCap.Round,
            alpha = alpha,
        )
        val tooth = width * TOOTH
        for (k in 0 until TEETH) {
            val y = center.y - slit + (k + 0.5f) * (2 * slit / TEETH)
            drawLine(PalabreColors.CauriFente, Offset(center.x - tooth, y), Offset(center.x + tooth, y), stroke * 0.6f, alpha = alpha)
        }
    }
}

/** Un cauri seul, à côté d'un score (décoratif : le nombre est dit par le texte voisin). */
@Composable
fun CauriIcone(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    degrees: Float = -24f,
) {
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        drawCauri(Offset(this.size.width / 2, this.size.height / 2), this.size.minDimension * 0.92f, degrees)
    }
}

private const val WIDTH_RATIO = 0.7f
private const val DROP = 0.06f
private const val SHADOW = 0.3f
private const val RIM = 0.04f
private const val SHELL = 0.94f
private const val SLIT = 0.33f
private const val SLIT_WIDTH = 0.07f
private const val TOOTH = 0.13f
private const val TEETH = 6
