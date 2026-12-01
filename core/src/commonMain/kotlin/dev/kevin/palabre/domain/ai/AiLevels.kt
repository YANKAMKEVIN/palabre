package dev.kevin.palabre.domain.ai

import dev.kevin.palabre.domain.game.GameId

/** Un niveau d'adversaire : son rang (1 à 4) et son réglage de recherche. */
data class AiLevel(
    val id: Int,
    val settings: SearchSettings,
)

/** Les quatre niveaux de chaque jeu, du plus indulgent au plus fort. */
object AiLevels {
    const val COUNT = 4
    const val DEFAULT = 2

    private val awale =
        listOf(
            AiLevel(1, SearchSettings(depth = 1, blunder = 0.35, tolerance = 4.0)),
            AiLevel(2, SearchSettings(depth = 3, blunder = 0.1, tolerance = 2.0)),
            AiLevel(3, SearchSettings(depth = 6, tolerance = 0.5)),
            AiLevel(4, SearchSettings(depth = 10, maxNodes = 400_000)),
        )

    private val dames =
        listOf(
            AiLevel(1, SearchSettings(depth = 1, blunder = 0.3, tolerance = 12.0)),
            AiLevel(2, SearchSettings(depth = 2, blunder = 0.08, tolerance = 8.0)),
            AiLevel(3, SearchSettings(depth = 4, tolerance = 3.0, maxNodes = 120_000)),
            AiLevel(4, SearchSettings(depth = 7, maxNodes = 200_000)),
        )

    fun of(game: GameId): List<AiLevel> =
        when (game) {
            GameId.AWALE -> awale
            GameId.DAMES -> dames
        }

    fun of(
        game: GameId,
        level: Int,
    ): AiLevel = of(game).let { all -> all.firstOrNull { it.id == level } ?: all[DEFAULT - 1] }

    /** Niveau plafonné pour les parcours automatisés (profondeur [cap], bévues fréquentes). */
    fun capped(
        level: AiLevel,
        cap: Int,
    ): AiLevel =
        if (cap <= 0) {
            level
        } else {
            level.copy(settings = level.settings.copy(depth = minOf(level.settings.depth, cap), blunder = 0.5))
        }
}
