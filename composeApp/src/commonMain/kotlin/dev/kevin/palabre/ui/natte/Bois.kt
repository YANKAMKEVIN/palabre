package dev.kevin.palabre.ui.natte

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * Une pièce de bois posée sur la natte (plateau, plaquette, cadre) : ombre portée, veinage ondulé, arête
 * éclairée en haut et chant sombre en bas. Le veinage est tracé une fois par taille.
 */
fun Modifier.bois(
    shape: Shape,
    elevation: Dp = 3.dp,
    light: Color = PalabreColors.BoisClair,
    base: Color = PalabreColors.Bois,
    seed: Int = 0,
): Modifier =
    shadow(elevation, shape, clip = false, ambientColor = PalabreColors.BoisSombre, spotColor = PalabreColors.BoisSombre)
        .clip(shape)
        .drawWithCache {
            val fill = Brush.verticalGradient(listOf(light, base, base), startY = 0f, endY = size.height)
            val grain = Path()
            val gap = GRAIN_GAP.toPx()
            var y = gap * (0.4f + (seed % 3) * 0.2f)
            var line = seed
            while (y < size.height) {
                val wave = gap * WAVE * (1 + line % 2)
                val step = size.width / WAVES
                grain.moveTo(0f, y)
                var x = 0f
                var k = line
                while (x < size.width) {
                    val dy = if (k % 2 == 0) wave else -wave
                    grain.quadraticTo(x + step / 2, y + dy, x + step, y)
                    x += step
                    k++
                }
                y += gap * (0.7f + (line * GOLDEN) % 1f * 0.8f)
                line++
            }
            val grainStroke = Stroke(GRAIN_WIDTH.toPx())
            val edge = EDGE.toPx()
            onDrawBehind {
                drawRect(fill)
                drawPath(grain, PalabreColors.BoisSombre, alpha = GRAIN_ALPHA, style = grainStroke)
                drawRect(PalabreColors.PailleClaire, Offset.Zero, size.copy(height = edge), alpha = HIGHLIGHT_ALPHA)
                drawRect(PalabreColors.BoisSombre, Offset(0f, size.height - edge * 2), size.copy(height = edge * 2), alpha = EDGE_ALPHA)
            }
        }

private val GRAIN_GAP = 7.dp
private const val WAVE = 0.18f
private const val WAVES = 3
private const val GOLDEN = 0.618f
private val GRAIN_WIDTH = 1.dp
private const val GRAIN_ALPHA = 0.28f
private val EDGE = 1.5.dp
private const val HIGHLIGHT_ALPHA = 0.3f
private const val EDGE_ALPHA = 0.45f
