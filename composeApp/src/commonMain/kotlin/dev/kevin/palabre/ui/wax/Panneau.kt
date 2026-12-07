package dev.kevin.palabre.ui.wax

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.Spacing

/**
 * Le grand panneau crème posé sur le pagne, son [bord] coupé aux ciseaux cranteurs. Le contenu doit
 * laisser la place des dents ([Crans.profondeur]) de ce côté-là.
 */
fun Modifier.panneauCreme(bord: Bord = Bord.HAUT): Modifier = clip(CranteShape(bord)).background(PalabreColors.Creme)

/**
 * Un bord en pointillés, comme une couture à grands points ou un patron de couturière : la forme des
 * boutons secondaires et des cartes posées sur la crème. Le trait est préparé une fois par taille.
 */
fun Modifier.pointilles(
    color: Color = PalabreColors.Indigo,
    width: Dp = 2.dp,
    dash: Dp = 6.dp,
): Modifier =
    drawWithCache {
        val w = width.toPx()
        val stroke = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), dash.toPx() * GAP)))
        val topLeft = Offset(w / 2, w / 2)
        val box = Size(size.width - w, size.height - w)
        onDrawBehind { drawRect(color, topLeft, box, style = stroke) }
    }

/** Une étiquette crème cousue sur le pagne (nom d'un joueur, série de jours) : rectangle franc, sans arrondi. */
fun Modifier.etiquette(fill: Color = PalabreColors.Creme): Modifier = background(fill, RectangleShape)

/**
 * Un coupon de pagne pour les fenêtres (pause, confirmation, bilan, code du salon) : une bande de wax
 * en haut, puis le panneau crème cranté qui porte le contenu, centré en colonne. Ni flou ni ombre douce.
 */
@Composable
fun CouponDePagne(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier) {
        Pagne(Modifier.matchParentSize()) {}
        Column(
            Modifier
                .padding(top = STRIP)
                .fillMaxWidth()
                .panneauCreme()
                .padding(start = Spacing.l, end = Spacing.l, top = Crans.profondeur + Spacing.l, bottom = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
            content = content,
        )
    }
}

private const val GAP = 0.7f
private val STRIP = 30.dp
