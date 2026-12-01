package dev.kevin.palabre.presentation.navigation

import dev.kevin.palabre.domain.game.GameId

/** Comment une partie démarre. */
sealed interface GameLaunch {
    val game: GameId

    /** Contre l'adversaire du téléphone, au niveau choisi (1 à 4). */
    data class Ai(
        override val game: GameId,
        val level: Int,
    ) : GameLaunch

    /** À deux sur le même téléphone. */
    data class Duo(
        override val game: GameId,
    ) : GameLaunch

    /** Reprend la partie enregistrée de ce jeu. */
    data class Resume(
        override val game: GameId,
    ) : GameLaunch

    /** Dans un salon en ligne ; [seat] est le siège de ce téléphone (0 : hôte). */
    data class Online(
        override val game: GameId,
        val code: String,
        val seat: Int,
    ) : GameLaunch
}

/** Les écrans de l'appli. */
sealed interface Route {
    data object Home : Route

    data class Rules(
        val game: GameId,
    ) : Route

    data object Settings : Route

    data class Lobby(
        val game: GameId,
    ) : Route

    data class Game(
        val launch: GameLaunch,
    ) : Route
}

/** Une entrée de la pile : un écran et son identifiant unique (durée de vie de son état). */
data class Entry(
    val id: Long,
    val route: Route,
)
