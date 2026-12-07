package dev.kevin.palabre.ui.natte

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Une poignée de cauris jetés sur la natte pour une victoire : ils tombent, rebondissent une fois et
 * restent posés, comme après un lancer de devin. Moins de deux secondes ; rien n'est bloqué, les boutons
 * du bilan répondent tout de suite.
 */
@Composable
fun PluieDeCauris(modifier: Modifier = Modifier) {
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(DURATION_MS, easing = LinearEasing)) }
    Canvas(modifier.clearAndSetSemantics { }) {
        val t = time.value
        for (i in 0 until SHELLS) {
            // Positions fixes, pas de hasard à l'écran : chaque cauri a sa colonne, son retard et son point de chute.
            val column = ((i * 37) % SHELLS + 0.5f) / SHELLS
            val delay = ((i * 29) % 10) / 10f * MAX_DELAY
            val local = ((t - delay) / (1f - MAX_DELAY)).coerceIn(0f, 1f)
            if (local <= 0f) continue
            val land = size.height * (LAND_MIN + ((i * 13) % 7) / 7f * LAND_SPAN)
            val fall = (local / FALL_PART).coerceAtMost(1f)
            val bounce = if (local > FALL_PART) abs(sin((local - FALL_PART) / (1 - FALL_PART) * PI.toFloat())) * BOUNCE else 0f
            val y = -size.height * 0.05f + (land + size.height * 0.05f) * fall * fall - bounce * size.height
            val x = column * size.width + sin((i * 1.7f + t * 3f).toDouble()).toFloat() * size.width * DRIFT * (1 - fall)
            val length = size.minDimension * (SIZE_MIN + ((i * 17) % 5) * SIZE_STEP)
            val spin = (i * 47 % 360) + (1 - fall) * SPIN
            drawCauri(Offset(x, y), length, spin)
        }
    }
}

private const val DURATION_MS = 1700
private const val SHELLS = 26
private const val MAX_DELAY = 0.3f
private const val FALL_PART = 0.7f
private const val BOUNCE = 0.025f
private const val LAND_MIN = 0.06f
private const val LAND_SPAN = 0.88f
private const val DRIFT = 0.02f
private const val SIZE_MIN = 0.045f
private const val SIZE_STEP = 0.006f
private const val SPIN = 260f
