package dev.kevin.palabre.domain.game

import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.dames.DamesGame

/** Registre des jeux. */
object Games {
    fun of(id: GameId): BoardGame<*, *> =
        when (id) {
            GameId.AWALE -> AwaleGame
            GameId.DAMES -> DamesGame
        }
}
