package dev.kevin.palabre.ui.natte

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * L'ombre du feuillage de l'arbre à palabre, posée sur la natte : des taches plus denses en haut (le
 * tronc est au-dessus de l'écran), qui se balancent lentement avec le vent. C'est le mouvement signature
 * au repos ; il se tait quand le système demande moins d'animations. Les taches sont dessinées une fois
 * par taille ; pendant le mouvement, seul le calque glisse et tourne d'un rien (aucune allocation).
 */
@Composable
fun OmbreDesFeuilles(modifier: Modifier = Modifier) {
    val sway = idlePhase(SWAY_MS, rest = REST)
    Box(
        modifier
            .graphicsLayer {
                val t = sway.value * 2f - 1f
                translationX = t * DRIFT.toPx()
                translationY = -t * DRIFT.toPx() * LIFT
                rotationZ = t * TILT
                transformOrigin = TransformOrigin(0.5f, 0f)
            }.drawWithCache {
                val leaves = Path()
                val unit = LEAF.toPx()
                for (i in 0 until CLUSTERS) {
                    // Positions fixes (pas de hasard à l'écran) : plus de feuillage en haut.
                    val fx = frac(i * GOLDEN + SEED)
                    val fy = frac(i * STEP_Y + SEED_Y)
                    val cx = fx * size.width
                    val cy = fy * fy * size.height * REACH
                    val r = unit * (1f + frac(i * STEP_R) * 1.6f) * (1.25f - fy * 0.5f)
                    for (k in 0 until LOBES) {
                        val a = (k * 2 * PI / LOBES + i).toFloat()
                        val d = r * LOBE_DISTANCE
                        leaves.addOval(
                            Rect(
                                center = Offset(cx + d * cos(a), cy + d * sin(a)),
                                radius = r * (LOBE_MIN + frac(i * 0.37f + k * 0.21f) * LOBE_SPAN),
                            ),
                        )
                    }
                }
                onDrawBehind { drawPath(leaves, PalabreColors.VioletNuit, alpha = SHADOW_ALPHA) }
            },
    )
}

private fun frac(v: Float): Float = v - v.toInt()

private const val SWAY_MS = 6_500
private const val REST = 0.5f
private val DRIFT = 7.dp
private const val LIFT = 0.4f
private const val TILT = 0.8f
private val LEAF = 22.dp
private const val CLUSTERS = 15
private const val LOBES = 5
private const val LOBE_DISTANCE = 0.55f
private const val LOBE_MIN = 0.45f
private const val LOBE_SPAN = 0.3f
private const val GOLDEN = 0.618034f
private const val SEED = 0.11f
private const val STEP_Y = 0.4142f
private const val SEED_Y = 0.07f
private const val STEP_R = 0.2718f
private const val REACH = 0.95f
private const val SHADOW_ALPHA = 0.075f
