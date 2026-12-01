package dev.kevin.palabre.domain.model

import dev.kevin.palabre.domain.game.GameId

/** Comment une partie se joue. Le code sert aux sauvegardes : ne jamais le changer. */
enum class MatchMode(
    val code: String,
) {
    AI("ia"),
    DUO("duo"),
    ONLINE("ligne"),
    ;

    companion object {
        fun fromCode(code: String?): MatchMode? = entries.firstOrNull { it.code == code }
    }
}

/** Une partie telle qu'on l'enregistre : de quoi la rejouer coup par coup, à l'identique. */
data class MatchRecord(
    val game: GameId,
    val mode: MatchMode,
    /** Niveau de l'adversaire (1 à 4) en mode [MatchMode.AI]. */
    val level: Int,
    /** Siège qui joue le premier coup. */
    val starter: Int,
    /** Coups joués, en notation du jeu. */
    val moves: List<String> = emptyList(),
    /** Graine de la partie : les choix de l'adversaire en découlent (partie rejouable et vérifiable). */
    val seed: Long = 0,
)

data class GameSettings(
    val music: Double = 0.4,
    val sfx: Double = 0.8,
    val haptics: Boolean = true,
)

data class Tally(
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
) {
    val total: Int get() = wins + losses + draws
}

/** Série de jours joués d'affilée. Les jours sont comptés depuis le 1er janvier 1970 (UTC). */
data class Streak(
    val lastDay: Long = 0,
    val days: Int = 0,
    val best: Int = 0,
)

/** Tout ce que le joueur garde d'une session à l'autre. */
data class Progress(
    val playerName: String = "",
    /** Bilans par jeu et par mode, clé [statKey]. */
    val stats: Map<String, Tally> = emptyMap(),
    /** Partie en cours de chaque jeu (une par jeu). */
    val current: Map<GameId, MatchRecord> = emptyMap(),
    val settings: GameSettings = GameSettings(),
    /** Jeux dont la première partie guidée a été terminée. */
    val learned: Set<GameId> = emptySet(),
    val streak: Streak = Streak(),
    val lastGame: GameId? = null,
    val writes: Long = 0,
) {
    fun tally(
        game: GameId,
        mode: MatchMode,
        level: Int = 0,
    ): Tally = stats[statKey(game, mode, level)] ?: Tally()

    /** Victoires du joueur dans un jeu, tous modes confondus. */
    fun wins(game: GameId): Int = stats.filterKeys { it.startsWith(game.code + ".") }.values.sumOf { it.wins }

    companion object {
        const val MAX_NAME = 16

        fun statKey(
            game: GameId,
            mode: MatchMode,
            level: Int = 0,
        ): String = if (mode == MatchMode.AI) "${game.code}.${mode.code}.$level" else "${game.code}.${mode.code}"
    }
}
