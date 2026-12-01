package dev.kevin.palabre.presentation.match

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode

/** Qui est assis à un siège, du point de vue de ce téléphone. */
enum class PlayerKind {
    /** Le joueur de ce téléphone. */
    YOU,

    /** L'adversaire du téléphone. */
    AI,

    /** En duo : le joueur du bas, puis celui du haut. */
    FIRST,
    SECOND,

    /** L'adversaire en ligne. */
    REMOTE,
}

data class PlayerUi(
    val seat: Int,
    val kind: PlayerKind,
    /** Nom en ligne ; null quand un libellé générique suffit (ou que l'invité n'est pas arrivé). */
    val name: String?,
    val score: Int,
    val isActive: Boolean,
)

/** Où en est la partie, pour le bandeau d'état. */
enum class MatchStatus {
    /** Au joueur de ce téléphone (ou, en duo, au joueur dont c'est le tour). */
    YOUR_TURN,

    /** L'adversaire du téléphone réfléchit. */
    THINKING,

    /** En ligne : c'est à l'autre. */
    THEIR_TURN,

    /** En ligne : personne n'a encore rejoint le salon. */
    WAITING_GUEST,
    ENDED,
}

enum class MatchVerdict { WIN, LOSS, DRAW }

/** L'écran de fin. */
data class ResultUi(
    val verdict: MatchVerdict,
    /** En duo : le siège gagnant (null pour une nulle). */
    val winnerSeat: Int?,
    /** Numéro du titre à afficher (les titres varient d'une partie à l'autre). */
    val title: Int,
    val reason: String,
    val bottomScore: Int,
    val topScore: Int,
    val plies: Int,
    /** Jours joués d'affilée, et si cette partie vient de faire avancer la série. */
    val streakDays: Int,
    val streakAdvanced: Boolean,
    /** Victoires contre ce niveau, celle-ci comprise. */
    val wins: Int,
    /** Niveau suivant à proposer après une victoire (null s'il n'y en a pas). */
    val nextLevel: Int?,
) {
    companion object {
        const val TITLES = 8
    }
}

data class OnlineUi(
    val code: String,
    val connected: Boolean,
    /** Le salon n'est plus lisible (coup incohérent) : on ne peut que quitter. */
    val broken: Boolean = false,
)

/** État de l'écran de partie, commun à tous les jeux ; [board] est le plateau propre au jeu. */
data class MatchUiState<B>(
    val game: GameId,
    val mode: MatchMode,
    val level: Int,
    val board: B,
    val bottom: PlayerUi,
    val top: PlayerUi,
    val status: MatchStatus,
    val canUndo: Boolean = false,
    val canHint: Boolean = false,
    val isPaused: Boolean = false,
    /** Demande de confirmation avant d'abandonner une partie en ligne. */
    val isConfirmingQuit: Boolean = false,
    /** Conseil d'apprentissage affiché pendant la première partie (numéro du conseil). */
    val tip: Int? = null,
    /** Change à chaque toucher sans effet : le plateau se secoue pour le signaler. */
    val refusals: Int = 0,
    val online: OnlineUi? = null,
    val result: ResultUi? = null,
)

sealed interface MatchEvent {
    data class CellTapped(
        val cell: Int,
    ) : MatchEvent

    data object UndoClicked : MatchEvent

    data object HintClicked : MatchEvent

    /** Bouton menu ou retour du système : ouvre ou ferme la pause. */
    data object MenuClicked : MatchEvent

    data object ResumeClicked : MatchEvent

    data object RestartClicked : MatchEvent

    data object RulesClicked : MatchEvent

    data object QuitClicked : MatchEvent

    data object QuitConfirmed : MatchEvent

    data object QuitDismissed : MatchEvent

    data object ReplayClicked : MatchEvent

    data object NextLevelClicked : MatchEvent

    data object HomeClicked : MatchEvent
}
