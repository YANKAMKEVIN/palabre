package dev.kevin.palabre.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.presentation.match.MatchStatus
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.status_ended
import dev.kevin.palabre.resources.status_offline
import dev.kevin.palabre.resources.status_thinking
import dev.kevin.palabre.resources.status_turn_of
import dev.kevin.palabre.resources.status_waiting_guest
import dev.kevin.palabre.resources.status_your_turn
import dev.kevin.palabre.resources.status_your_turn_awale
import dev.kevin.palabre.resources.tip_awale_0
import dev.kevin.palabre.resources.tip_awale_1
import dev.kevin.palabre.resources.tip_awale_2
import dev.kevin.palabre.resources.tip_dames_0
import dev.kevin.palabre.resources.tip_dames_1
import dev.kevin.palabre.resources.tip_dames_2
import dev.kevin.palabre.ui.text.playerName
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * La consigne, au-dessus du plateau, écrite à même le panneau crème : à qui le tour, en grand et calé à
 * gauche, et pendant la première partie le conseil du moment (c'est la partie elle-même qui sert de
 * tutoriel). Hauteur réservée : le plateau ne bouge jamais. [compact] : téléphone couché, titre plus court.
 */
@Composable
fun <B> StatusBanner(
    state: MatchUiState<B>,
    notice: String?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val headline = headline(state)
    val detail =
        when {
            state.online?.connected == false -> stringResource(Res.string.status_offline)
            state.tip != null -> tipText(state.game, state.tip ?: 0)
            else -> notice
        }
    val warning = state.online?.connected == false
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = if (compact) 0.dp else BANNER_HEIGHT)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .testTag("bandeau"),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.Top),
    ) {
        AnimatedContent(headline, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "etat") { text ->
            Text(text, style = if (compact) PalabreTheme.type.heading else PalabreTheme.type.title)
        }
        if (detail != null) {
            Text(
                detail,
                style =
                    PalabreTheme.type.bodySmall.copy(
                        color = if (warning) PalabreColors.Alerte else PalabreColors.Brun,
                        fontSize = DETAIL,
                        lineHeight = DETAIL_LINE,
                    ),
                modifier = Modifier.testTag("conseil-texte"),
            )
        }
    }
}

@Composable
private fun <B> headline(state: MatchUiState<B>): String =
    when (state.status) {
        MatchStatus.ENDED -> stringResource(Res.string.status_ended)
        MatchStatus.WAITING_GUEST -> stringResource(Res.string.status_waiting_guest)
        MatchStatus.THINKING -> stringResource(Res.string.status_thinking)
        MatchStatus.THEIR_TURN -> stringResource(Res.string.status_turn_of, playerName(state.top, state.level))
        MatchStatus.YOUR_TURN ->
            when {
                state.mode == MatchMode.DUO -> {
                    val active = if (state.top.isActive) state.top else state.bottom
                    stringResource(Res.string.status_turn_of, playerName(active, state.level))
                }
                // À l'awalé, son tour, c'est le moment de semer.
                state.game == GameId.AWALE -> stringResource(Res.string.status_your_turn_awale)
                else -> stringResource(Res.string.status_your_turn)
            }
    }

@Composable
private fun tipText(
    game: GameId,
    tip: Int,
): String =
    stringResource(
        when (game) {
            GameId.AWALE ->
                when (tip) {
                    0 -> Res.string.tip_awale_0
                    1 -> Res.string.tip_awale_1
                    else -> Res.string.tip_awale_2
                }
            GameId.DAMES ->
                when (tip) {
                    0 -> Res.string.tip_dames_0
                    1 -> Res.string.tip_dames_1
                    else -> Res.string.tip_dames_2
                }
        },
    )

private val BANNER_HEIGHT = 84.dp
private val DETAIL = 15.sp
private val DETAIL_LINE = 21.sp
