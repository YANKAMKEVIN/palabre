package dev.kevin.palabre.presentation.home

import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.game.GameId

data class GameCardUiState(
    val game: GameId,
    val isSelected: Boolean,
    val wins: Int,
    /** Une partie de ce jeu attend d'être reprise. */
    val hasSavedMatch: Boolean,
)

data class HomeUiState(
    val games: List<GameCardUiState> = emptyList(),
    val selected: GameId = GameId.AWALE,
    val level: Int = AiLevels.DEFAULT,
    /** Le bouton principal reprend la partie en cours du jeu choisi au lieu d'en lancer une. */
    val canResume: Boolean = false,
    /** Jours joués d'affilée, zéro si la série est rompue. */
    val streakDays: Int = 0,
    val isOnlineAvailable: Boolean = false,
    /** Une partie en cours serait écrasée : on demande avant. */
    val isConfirmingReplace: Boolean = false,
)

sealed interface HomeEvent {
    data class GameSelected(
        val game: GameId,
    ) : HomeEvent

    data class LevelSelected(
        val level: Int,
    ) : HomeEvent

    /** Bouton principal : reprend la partie en cours, sinon en lance une contre le téléphone. */
    data object PlayClicked : HomeEvent

    data object NewGameClicked : HomeEvent

    data object DuoClicked : HomeEvent

    data object OnlineClicked : HomeEvent

    data object RulesClicked : HomeEvent

    data object SettingsClicked : HomeEvent

    data object ReplaceConfirmed : HomeEvent

    data object ReplaceDismissed : HomeEvent
}
