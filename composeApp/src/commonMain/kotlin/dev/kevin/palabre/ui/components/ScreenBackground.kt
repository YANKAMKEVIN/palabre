package dev.kevin.palabre.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * Fond commun : nuit indigo en dégradé, lueur chaude derrière le contenu et semis de losanges
 * (trame des étoffes ndop), calculé une seule fois par taille d'écran.
 */
@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(PalabreColors.Night)
                .drawWithCache {
                    val sky = Brush.verticalGradient(listOf(PalabreColors.IndigoLight, PalabreColors.Indigo, PalabreColors.Night))
                    val glow =
                        Brush.radialGradient(
                            listOf(Color(0x40F06A25), Color.Transparent),
                            center = Offset(size.width / 2, size.height * GLOW_Y),
                            radius = size.maxDimension * GLOW_RADIUS,
                        )
                    val step = 44.dp.toPx()
                    val r = step * DIAMOND
                    val diamonds = Path()
                    var row = 0
                    var y = 0f
                    while (y < size.height + step) {
                        var x = if (row % 2 == 0) 0f else step / 2
                        while (x < size.width + step) {
                            diamonds.moveTo(x, y - r)
                            diamonds.lineTo(x + r, y)
                            diamonds.lineTo(x, y + r)
                            diamonds.lineTo(x - r, y)
                            diamonds.close()
                            x += step
                        }
                        y += step
                        row++
                    }
                    onDrawBehind {
                        drawRect(sky)
                        drawRect(glow)
                        drawPath(diamonds, PalabreColors.Cream.copy(alpha = PATTERN_ALPHA))
                    }
                },
        content = content,
    )
}

private const val GLOW_Y = 0.42f
private const val GLOW_RADIUS = 0.6f
private const val DIAMOND = 0.09f
private const val PATTERN_ALPHA = 0.07f
