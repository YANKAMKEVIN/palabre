package dev.kevin.palabre.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
import dev.kevin.palabre.ui.wax.pointilles
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Un jeu à l'accueil, taillé dans le tissu : le jeu choisi est un coupon rouge plein, texte crème ;
 * l'autre un patron en pointillés indigo, encore à découper (une forme, pas seulement une couleur).
 * Dessous, ce que l'on y a gagné, ou la partie qui attend.
 */
@Composable
fun GameCard(
    card: GameCardUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val feedback = LocalUiFeedback.current
    val chosen = stringResource(Res.string.game_chosen)
    val hint = stringResource(if (card.game == GameId.AWALE) Res.string.game_awale_hint else Res.string.game_dames_hint)
    val detail =
        when {
            card.hasSavedMatch -> stringResource(Res.string.game_in_progress)
            card.wins > 0 -> pluralStringResource(Res.plurals.game_wins, card.wins, card.wins)
            else -> hint
        }
    val selected = card.isSelected
    val ink = if (selected) PalabreColors.Creme else PalabreColors.Indigo
    Column(
        modifier =
            modifier
                .heightIn(min = Dimens.gameCardHeight)
                .then(if (selected) Modifier.background(PalabreColors.RougeTeint) else Modifier.pointilles())
                .selectable(selected = selected, role = Role.Tab) {
                    if (!selected) {
                        feedback()
                        onClick()
                    }
                }.semantics { if (selected) stateDescription = chosen }
                .padding(Spacing.m + Spacing.xxs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(gameName(card.game), style = PalabreTheme.type.heading.copy(color = ink, fontSize = NAME))
        Text(
            detail,
            style =
                PalabreTheme.type.bodySmall.copy(
                    color = ink,
                    fontSize = DETAIL,
                    lineHeight = DETAIL_LINE,
                    fontWeight = if (card.hasSavedMatch) FontWeight.Bold else FontWeight.Normal,
                ),
        )
    }
}

private val NAME = 22.sp
private val DETAIL = 13.sp
private val DETAIL_LINE = 17.sp
