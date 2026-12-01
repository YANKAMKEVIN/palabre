package dev.kevin.palabre.domain.usecase

import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.ai.Search
import dev.kevin.palabre.domain.game.BoardGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Choisit le coup de l'adversaire. Le résultat ne dépend que de la position, du niveau et de la
 * graine de la partie : une partie se rejoue à l'identique, et l'IA ne « triche » jamais avec le hasard.
 */
class ChooseAiMoveUseCase {
    suspend operator fun <S, M> invoke(
        game: BoardGame<S, M>,
        state: S,
        level: Int,
        seed: Long,
        ply: Int,
        cap: Int = 0,
    ): M? =
        withContext(Dispatchers.Default) {
            val settings = AiLevels.capped(AiLevels.of(game.id, level), cap).settings
            Search(game).best(state, settings, seed + ply * PLY_SALT)?.move
        }

    private companion object {
        const val PLY_SALT = 7919L
    }
}

/** Conseil pour le joueur : le meilleur coup trouvé par une recherche courte et sans défaut. */
class GetHintUseCase {
    suspend operator fun <S, M> invoke(
        game: BoardGame<S, M>,
        state: S,
    ): M? =
        withContext(Dispatchers.Default) {
            val settings = AiLevels.of(game.id, AiLevels.COUNT - 1).settings.copy(blunder = 0.0, tolerance = 0.0)
            Search(game).best(state, settings, 0)?.move
        }
}
