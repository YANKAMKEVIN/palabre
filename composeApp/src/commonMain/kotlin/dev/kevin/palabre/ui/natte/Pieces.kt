package dev.kevin.palabre.ui.natte

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.Spacing

/**
 * Un carré de natte fine, plus clair que le tapis, ourlé d'un point de couture : il regroupe un contenu
 * (une règle, un réglage, un champ du salon).
 */
fun Modifier.carreDeNatte(
    corner: Dp = CORNER,
    fill: Color = PalabreColors.PailleClaire,
    thread: Color = PalabreColors.Violet,
): Modifier =
    clip(RoundedCornerShape(corner))
        .drawWithCache {
            val inset = HEM.toPx()
            val r = corner.toPx()
            val hem = Rect(inset, inset, size.width - inset, size.height - inset)
            val stroke = coutureStroke(THREAD.toPx(), STITCH.toPx())
            onDrawBehind {
                drawRect(fill)
                drawCouture(hem, maxOf(0f, r - inset), thread, stroke)
            }
        }

/**
 * Un plateau de bois posé sur la natte, garni d'un carré de natte cousu : la forme de toutes les fenêtres
 * (pause, confirmation, bilan, code du salon). Le contenu est centré, en colonne.
 */
@Composable
fun PlateauDeBois(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.bois(RoundedCornerShape(FRAME_CORNER), elevation = 14.dp, seed = 1).padding(FRAME)) {
        Column(
            Modifier.fillMaxWidth().carreDeNatte().padding(horizontal = Spacing.l, vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
            content = content,
        )
    }
}

private val CORNER = 10.dp
private val HEM = 5.dp
private val THREAD = 1.5.dp
private val STITCH = 5.dp
private val FRAME = 10.dp
private val FRAME_CORNER = 16.dp
