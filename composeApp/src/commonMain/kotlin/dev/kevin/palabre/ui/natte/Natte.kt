package dev.kevin.palabre.ui.natte

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * Le tapis commun à tous les jeux : une natte de paille tressée en chevrons, bordée d'une bande violette
 * cousue au fil de paille, à l'ombre de l'arbre à palabre (ses feuilles bougent doucement, voir
 * [OmbreDesFeuilles]). La natte est tressée une fois par taille d'écran, puis seulement redessinée.
 */
@Composable
fun Natte(
    modifier: Modifier = Modifier,
    shade: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(PalabreColors.Paille)
            .drawWithCache {
                val edge = BORDER.toPx()
                val tissage = tisser(Rect(Offset.Zero, size), STRAND.toPx(), ROW.toPx(), band = BAND)
                val weft = Stroke(WEFT.toPx())
                val inner = Rect(edge, edge, size.width - edge, size.height - edge)
                val stitchInset = edge / 2
                val stitchRect = Rect(stitchInset, stitchInset, size.width - stitchInset, size.height - stitchInset)
                val stitch = coutureStroke(STITCH_WIDTH.toPx(), STITCH.toPx())
                val border = Stroke(edge)
                val hairline = Stroke(1f)
                val half = edge / 2
                val borderRect = Rect(half, half, size.width - half, size.height - half)
                onDrawBehind {
                    drawTissage(
                        tissage,
                        PalabreColors.PailleClaire,
                        PalabreColors.PailleOmbre.copy(alpha = SHADE_ALPHA),
                        PalabreColors.Trame.copy(alpha = WEFT_ALPHA),
                        weft,
                    )
                    drawRect(PalabreColors.Violet, borderRect.topLeft, borderRect.size, style = border)
                    drawCouture(stitchRect, 0f, PalabreColors.Paille, stitch)
                    drawRect(PalabreColors.VioletNuit, inner.topLeft, inner.size, alpha = INNER_ALPHA, style = hairline)
                }
            },
    ) {
        if (shade) OmbreDesFeuilles(Modifier.matchParentSize().clipToBounds())
        content()
    }
}

private val BORDER = 9.dp
private val STRAND = 15.dp
private val ROW = 9.dp
private const val BAND = 3
private val WEFT = 0.8.dp
private val STITCH = 5.dp
private val STITCH_WIDTH = 1.6.dp
private const val INNER_ALPHA = 0.35f
private const val SHADE_ALPHA = 0.5f
private const val WEFT_ALPHA = 0.3f
