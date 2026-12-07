package dev.kevin.palabre.ui.wax

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Une poignée de graines et de ronds de wax jetés pour une victoire : ils tombent, rebondissent une fois
 * et restent posés. Moins de deux secondes ; rien n'est bloqué, les boutons du bilan répondent tout de suite.
 */
@Composable
fun PluieDeGraines(modifier: Modifier = Modifier) {
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(DURATION_MS, easing = LinearEasing)) }
    Spacer(
        modifier.clearAndSetSemantics { }.drawWithCache {
            val ring = Stroke(size.minDimension * RING_WIDTH)
            onDrawBehind { drawPieces(time.value, ring) }
        },
    )
}

private fun DrawScope.drawPieces(
    t: Float,
    ring: Stroke,
) {
    for (i in 0 until PIECES) {
        // Positions fixes, pas de hasard à l'écran : chaque pièce a sa colonne, son retard et son point de chute.
        val column = ((i * 37) % PIECES + 0.5f) / PIECES
        val delay = ((i * 29) % 10) / 10f * MAX_DELAY
        val local = ((t - delay) / (1f - MAX_DELAY)).coerceIn(0f, 1f)
        if (local <= 0f) continue
        val land = size.height * (LAND_MIN + ((i * 13) % 7) / 7f * LAND_SPAN)
        val fall = (local / FALL_PART).coerceAtMost(1f)
        val bounce = if (local > FALL_PART) abs(sin((local - FALL_PART) / (1 - FALL_PART) * PI.toFloat())) * BOUNCE else 0f
        val y = -size.height * 0.05f + (land + size.height * 0.05f) * fall * fall - bounce * size.height
        val x = column * size.width + sin((i * 1.7f + t * 3f).toDouble()).toFloat() * size.width * DRIFT * (1 - fall)
        val r = size.minDimension * (SIZE_MIN + ((i * 17) % 5) * SIZE_STEP)
        val at = Offset(x, y)
        if (i % 3 == 0) {
            // Un rond du pagne : safran cerclé de rouge.
            drawCircle(PalabreColors.Rouge, r * RING_RADIUS, at, style = ring)
            drawCircle(PalabreColors.Safran, r, at)
        } else {
            drawCircle(PalabreColors.GraineOmbre, r * SEED, Offset(at.x, at.y + r * SEED * SHADOW))
            drawCircle(PalabreColors.Graine, r * SEED, at)
        }
    }
}

private const val DURATION_MS = 1700
private const val PIECES = 26
private const val MAX_DELAY = 0.3f
private const val FALL_PART = 0.7f
private const val BOUNCE = 0.025f
private const val LAND_MIN = 0.06f
private const val LAND_SPAN = 0.88f
private const val DRIFT = 0.02f
private const val SIZE_MIN = 0.018f
private const val SIZE_STEP = 0.003f
private const val RING_RADIUS = 1.9f
private const val RING_WIDTH = 0.008f
private const val SEED = 0.8f
private const val SHADOW = 0.3f
