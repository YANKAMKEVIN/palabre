package dev.kevin.palabre.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
 * Carte d'un jeu à l'accueil : son plateau en miniature, son nom, ce que l'on y a gagné. Le jeu
 * choisi a un liseré safran épais et sa miniature éclairée (pas seulement une couleur : l'autre est estompée).
 */
@Composable
fun GameCard(
    card: GameCardUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feedback = LocalUiFeedback.current
    val shape = RoundedCornerShape(Dimens.cardRadius)
    val line by animateColorAsState(if (card.isSelected) PalabreColors.Saffron else PalabreColors.PanelLine)
    val chosen = stringResource(Res.string.game_chosen)
    val hint = stringResource(if (card.game == GameId.AWALE) Res.string.game_awale_hint else Res.string.game_dames_hint)
    val detail =
        when {
            card.hasSavedMatch -> stringResource(Res.string.game_in_progress)
            card.wins > 0 -> pluralStringResource(Res.plurals.game_wins, card.wins, card.wins)
            else -> hint
        }
    Column(
        modifier =
            modifier
                .heightIn(min = Dimens.gameCardHeight)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        if (card.isSelected) {
                            listOf(PalabreColors.IndigoLight, PalabreColors.Panel)
                        } else {
                            listOf(PalabreColors.Panel, PalabreColors.Indigo)
                        },
                    ),
                ).border(if (card.isSelected) Dimens.ring else Dimens.border, line, shape)
                .selectable(selected = card.isSelected, role = Role.Tab) {
                    if (!card.isSelected) {
                        feedback()
                        onClick()
                    }
                }.semantics { if (card.isSelected) stateDescription = chosen }
                .padding(Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Canvas(Modifier.fillMaxWidth().height(MINIATURE)) {
            val alpha = if (card.isSelected) 1f else DIMMED
            if (card.game == GameId.AWALE) awaleMiniature(alpha) else damesMiniature(alpha)
        }
        Text(gameName(card.game), style = PalabreTheme.type.heading, textAlign = TextAlign.Center)
        Text(
            detail,
            style = PalabreTheme.type.bodySmall.copy(color = if (card.hasSavedMatch) PalabreColors.Saffron else PalabreColors.CreamDim),
            textAlign = TextAlign.Center,
        )
    }
}

/** Un petit plateau d'awalé : deux rangées de trois cases et leurs graines. */
private fun DrawScope.awaleMiniature(alpha: Float) {
    val w = minOf(size.width, size.height * 1.7f)
    val h = w / 1.7f
    val left = (size.width - w) / 2
    val top = (size.height - h) / 2
    drawRoundRect(
        Brush.verticalGradient(listOf(PalabreColors.WoodLight, PalabreColors.Wood), startY = top, endY = top + h),
        Offset(left, top),
        Size(w, h),
        CornerRadius(h * 0.22f),
        alpha = alpha,
    )
    val r = h * 0.19f
    for (row in 0..1) {
        for (col in 0..2) {
            val c = Offset(left + w * (0.2f + col * 0.3f), top + h * (0.29f + row * 0.42f))
            drawCircle(PalabreColors.Pit, r, c, alpha = alpha)
            val seeds = 2 + (row + col) % 3
            for (k in 0 until seeds) {
                val a = k * (2 * PI / seeds) + row
                val p = Offset(c.x + (r * 0.45f * cos(a)).toFloat(), c.y + (r * 0.45f * sin(a)).toFloat())
                drawCircle(PalabreColors.Seed, r * 0.22f, p, alpha = alpha)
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
                if (dark) PalabreColors.SquareDark else PalabreColors.SquareLight,
                Offset(left + col * cell, top + row * cell),
                Size(cell, cell),
                alpha = alpha,
            )
        }
    }
    val r = cell * 0.36f
    val dark = Offset(left + cell * 1.5f, top + cell * 0.5f)
    val light = Offset(left + cell * 2.5f, top + cell * 2.5f)
    drawCircle(PalabreColors.PieceDarkShade, r, Offset(dark.x, dark.y + r * 0.14f), alpha = alpha)
    drawCircle(PalabreColors.PieceDark, r, dark, alpha = alpha)
    drawCircle(PalabreColors.Saffron, r * 0.2f, dark, alpha = alpha)
    drawCircle(PalabreColors.PieceLightShade, r, Offset(light.x, light.y + r * 0.14f), alpha = alpha)
    drawCircle(PalabreColors.PieceLight, r, light, alpha = alpha)
}

private val MINIATURE = 64.dp
private const val DIMMED = 0.55f
