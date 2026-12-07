package dev.kevin.palabre.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.presentation.home.GameCardUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.game_awale_hint
import dev.kevin.palabre.resources.game_chosen
import dev.kevin.palabre.resources.game_dames_hint
import dev.kevin.palabre.resources.game_in_progress
import dev.kevin.palabre.resources.game_wins
import dev.kevin.palabre.ui.components.LocalUiFeedback
import dev.kevin.palabre.ui.natte.bois
import dev.kevin.palabre.ui.natte.coutureStroke
import dev.kevin.palabre.ui.natte.drawCouture
import dev.kevin.palabre.ui.text.gameName
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Un jeu à l'accueil : son plateau de bois posé sur la natte, sa miniature gravée, son nom, ce que l'on
 * y a gagné. Le jeu choisi est soulevé (ombre plus longue), cousu d'un fil orange et sa miniature éclairée ;
 * l'autre reste à plat, plus sombre (pas seulement une couleur).
 */
@Composable
fun GameCard(
    card: GameCardUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feedback = LocalUiFeedback.current
    val shape = RoundedCornerShape(Dimens.cardRadius)
    val chosen = stringResource(Res.string.game_chosen)
    val hint = stringResource(if (card.game == GameId.AWALE) Res.string.game_awale_hint else Res.string.game_dames_hint)
    val detail =
        when {
            card.hasSavedMatch -> stringResource(Res.string.game_in_progress)
            card.wins > 0 -> pluralStringResource(Res.plurals.game_wins, card.wins, card.wins)
            else -> hint
        }
    val selected = card.isSelected
    Column(
        modifier =
            modifier
                .heightIn(min = Dimens.gameCardHeight)
                .bois(
                    shape,
                    elevation = if (selected) RAISED else FLAT,
                    light = if (selected) PalabreColors.BoisClair else PalabreColors.Bois,
                    base = if (selected) PalabreColors.Bois else PalabreColors.BoisSombre,
                    seed = card.game.ordinal,
                ).drawWithCache {
                    val inset = HEM.toPx()
                    val hem = Rect(inset, inset, size.width - inset, size.height - inset)
                    val stroke = coutureStroke((if (selected) THREAD_ON else THREAD_OFF).toPx(), STITCH.toPx())
                    val corner = Dimens.cardRadius.toPx() - inset
                    onDrawBehind {
                        drawCouture(hem, corner, if (selected) PalabreColors.Orange else PalabreColors.BoisClair, stroke)
                    }
                }.selectable(selected = selected, role = Role.Tab) {
                    if (!selected) {
                        feedback()
                        onClick()
                    }
                }.semantics { if (selected) stateDescription = chosen }
                .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Canvas(Modifier.fillMaxWidth().height(MINIATURE)) {
            val alpha = if (selected) 1f else DIMMED
            if (card.game == GameId.AWALE) awaleMiniature(alpha) else damesMiniature(alpha)
        }
        Text(gameName(card.game), style = PalabreTheme.type.heading.copy(color = PalabreColors.PailleClaire), textAlign = TextAlign.Center)
        Text(
            detail,
            style =
                PalabreTheme.type.bodySmall.copy(
                    color = if (card.hasSavedMatch) PalabreColors.Cauri else PalabreColors.PailleDouce,
                    fontWeight = if (card.hasSavedMatch) FontWeight.ExtraBold else FontWeight.Normal,
                ),
            textAlign = TextAlign.Center,
        )
    }
}

/** Les cases d'un awalé creusées dans le bois : deux rangées de trois, et leurs graines. */
private fun DrawScope.awaleMiniature(alpha: Float) {
    val w = minOf(size.width, size.height * 1.7f)
    val h = w / 1.7f
    val left = (size.width - w) / 2
    val top = (size.height - h) / 2
    val r = h * 0.21f
    for (row in 0..1) {
        for (col in 0..2) {
            val c = Offset(left + w * (0.2f + col * 0.3f), top + h * (0.27f + row * 0.46f))
            drawCircle(PalabreColors.BoisClair, r, Offset(c.x, c.y + r * 0.12f), alpha = alpha)
            drawCircle(PalabreColors.Creux, r, c, alpha = alpha)
            val seeds = 2 + (row + col) % 3
            for (k in 0 until seeds) {
                val a = k * (2 * PI / seeds) + row
                val p = Offset(c.x + (r * 0.45f * cos(a)).toFloat(), c.y + (r * 0.45f * sin(a)).toFloat())
                drawCircle(PalabreColors.Graine, r * 0.22f, p, alpha = alpha)
            }
        }
    }
}

/** Un coin de damier : seize cases, un pion clair et un pion sombre. */
private fun DrawScope.damesMiniature(alpha: Float) {
    val side = minOf(size.width, size.height)
    val left = (size.width - side) / 2
    val top = (size.height - side) / 2
    val cell = side / 4
    for (row in 0..3) {
        for (col in 0..3) {
            val dark = (row + col) % 2 == 1
            drawRect(
                if (dark) PalabreColors.CaseSombre else PalabreColors.CaseClaire,
                Offset(left + col * cell, top + row * cell),
                Size(cell, cell),
                alpha = alpha,
            )
        }
    }
    val r = cell * 0.36f
    val dark = Offset(left + cell * 1.5f, top + cell * 0.5f)
    val light = Offset(left + cell * 2.5f, top + cell * 2.5f)
    drawCircle(PalabreColors.PionSombreOmbre, r, Offset(dark.x, dark.y + r * 0.14f), alpha = alpha)
    drawCircle(PalabreColors.PionSombre, r, dark, alpha = alpha)
    drawCircle(PalabreColors.Orange, r * 0.2f, dark, alpha = alpha)
    drawCircle(PalabreColors.PionClairOmbre, r, Offset(light.x, light.y + r * 0.14f), alpha = alpha)
    drawCircle(PalabreColors.PionClair, r, light, alpha = alpha)
}

private val MINIATURE = 64.dp
private const val DIMMED = 0.6f
private val RAISED = 10.dp
private val FLAT = 2.dp
private val HEM = 5.dp
private val THREAD_ON = 2.5.dp
private val THREAD_OFF = 1.2.dp
private val STITCH = 5.dp
