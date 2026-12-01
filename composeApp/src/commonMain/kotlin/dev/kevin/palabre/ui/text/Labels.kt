package dev.kevin.palabre.ui.text

import androidx.compose.runtime.Composable
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.presentation.match.PlayerKind
import dev.kevin.palabre.presentation.match.PlayerUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.game_awale
import dev.kevin.palabre.resources.game_dames
import dev.kevin.palabre.resources.level_1
import dev.kevin.palabre.resources.level_2
import dev.kevin.palabre.resources.level_3
import dev.kevin.palabre.resources.level_4
import dev.kevin.palabre.resources.online_error_full
import dev.kevin.palabre.resources.online_error_network
import dev.kevin.palabre.resources.online_error_not_configured
import dev.kevin.palabre.resources.online_error_not_found
import dev.kevin.palabre.resources.online_error_refused
import dev.kevin.palabre.resources.player_ai_level
import dev.kevin.palabre.resources.player_first
import dev.kevin.palabre.resources.player_friend
import dev.kevin.palabre.resources.player_second
import dev.kevin.palabre.resources.player_you
import dev.kevin.palabre.resources.reason_blocked_awale
import dev.kevin.palabre.resources.reason_blocked_dames
import dev.kevin.palabre.resources.reason_draw
import dev.kevin.palabre.resources.reason_famine
import dev.kevin.palabre.resources.reason_resign
import dev.kevin.palabre.resources.reason_score
import dev.kevin.palabre.resources.score_pieces
import dev.kevin.palabre.resources.score_seeds
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Nom d'un jeu. */
@Composable
fun gameName(game: GameId): String =
    stringResource(
        when (game) {
            GameId.AWALE -> Res.string.game_awale
            GameId.DAMES -> Res.string.game_dames
        },
    )

/** Nom d'un niveau de l'adversaire du téléphone (1 à 4). */
@Composable
fun levelName(level: Int): String =
    stringResource(
        when (level) {
            1 -> Res.string.level_1
            2 -> Res.string.level_2
            3 -> Res.string.level_3
            else -> Res.string.level_4
        },
    )

/** Nom affiché d'un joueur : son prénom en ligne, sinon un libellé selon son rôle. */
@Composable
fun playerName(
    player: PlayerUi,
    level: Int,
): String =
    when (player.kind) {
        PlayerKind.YOU -> player.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.player_you)
        PlayerKind.AI -> stringResource(Res.string.player_ai_level, levelName(level))
        PlayerKind.FIRST -> stringResource(Res.string.player_first)
        PlayerKind.SECOND -> stringResource(Res.string.player_second)
        PlayerKind.REMOTE -> player.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.player_friend)
    }

/** Score d'un joueur en toutes lettres : graines récoltées à l'awalé, pièces prises aux dames. */
@Composable
fun scoreText(
    game: GameId,
    score: Int,
): String =
    when (game) {
        GameId.AWALE -> pluralStringResource(Res.plurals.score_seeds, score, score)
        GameId.DAMES -> pluralStringResource(Res.plurals.score_pieces, score, score)
    }

/** Pourquoi la partie s'est arrêtée (codes des moteurs) ; null si la raison est inconnue. */
@Composable
fun reasonText(
    game: GameId,
    reason: String,
): String? =
    when (reason) {
        "score" -> stringResource(Res.string.reason_score)
        "famine" -> stringResource(Res.string.reason_famine)
        "bloque" -> stringResource(if (game == GameId.AWALE) Res.string.reason_blocked_awale else Res.string.reason_blocked_dames)
        "nulle" -> stringResource(Res.string.reason_draw)
        "abandon" -> stringResource(Res.string.reason_resign)
        else -> null
    }

@Composable
fun onlineErrorText(error: OnlineError): String =
    stringResource(
        when (error) {
            OnlineError.NOT_CONFIGURED -> Res.string.online_error_not_configured
            OnlineError.NETWORK -> Res.string.online_error_network
            OnlineError.NOT_FOUND -> Res.string.online_error_not_found
            OnlineError.FULL -> Res.string.online_error_full
            OnlineError.REFUSED -> Res.string.online_error_refused
        },
    )
