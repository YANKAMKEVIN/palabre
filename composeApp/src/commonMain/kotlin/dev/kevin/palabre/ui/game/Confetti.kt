package dev.kevin.palabre.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.sin

/**
 * Pluie de losanges (le motif des étoffes) pour une victoire : moins de deux secondes, et elle ne
 * bloque rien, les boutons de l'écran de fin répondent tout de suite.
 */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(DURATION_MS, easing = LinearEasing)) }
    val colors = remember { listOf(PalabreColors.Saffron, PalabreColors.Orange, PalabreColors.Cream, PalabreColors.Jade) }
    Canvas(modifier.clearAndSetSemantics { }) {
        val t = time.value
        if (t >= 1f) return@Canvas
        val path = Path()
        for (i in 0 until PIECES) {
            // Positions pseudo-aléatoires mais fixes : chaque losange a sa colonne, sa vitesse et son retard.
            val column = ((i * 37) % PIECES + 0.5f) / PIECES
            val speed = 0.9f + ((i * 53) % 10) / 10f * 0.7f
            val delay = ((i * 29) % 10) / 10f * 0.25f
            val fall = ((t - delay) * speed).coerceAtLeast(0f)
            val x = column * size.width + sin((t * 6f + i).toDouble()).toFloat() * size.width * 0.02f
            val y = -size.height * 0.05f + fall * size.height * 1.15f
            val r = size.minDimension * (0.012f + ((i * 17) % 5) * 0.002f)
            path.reset()
            path.moveTo(x, y - r * 1.4f)
            path.lineTo(x + r, y)
            path.lineTo(x, y + r * 1.4f)
            path.lineTo(x - r, y)
            path.close()
            drawPath(path, colors[i % colors.size], alpha = (1f - t).coerceIn(0f, 1f) * 0.9f + 0.1f)
        }
    }
}

private const val DURATION_MS = 1800
private const val PIECES = 42
