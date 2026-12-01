package dev.kevin.palabre.domain.repository

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room

/** Salons de jeu en ligne. Aucune méthode ne lève d'exception : tout échec est un [OnlineResult.Failure]. */
interface OnlineRepository {
    /** Faux si cette version n'a pas d'adresse de serveur : l'appli reste entièrement locale. */
    val isConfigured: Boolean

    suspend fun create(
        game: GameId,
        hostName: String,
        starter: Int,
    ): OnlineResult<Room>

    suspend fun join(
        code: String,
        guestName: String,
    ): OnlineResult<Room>

    suspend fun fetch(code: String): OnlineResult<Room>

    /** Publie le coup numéro [index] (0 pour le premier). Refusé s'il existe déjà. */
    suspend fun sendMove(
        code: String,
        index: Int,
        move: String,
    ): OnlineResult<Unit>

    suspend fun resign(
        code: String,
        seat: Int,
    ): OnlineResult<Unit>
}
