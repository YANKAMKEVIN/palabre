package dev.kevin.palabre.domain.online

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import kotlin.random.Random

/** Un salon privé : deux joueurs, un jeu, et la liste des coups dans l'ordre. L'hôte est au siège 0. */
data class Room(
    val code: String,
    val game: GameId,
    val host: String,
    val guest: String?,
    val starter: Int,
    val moves: List<String>,
    /** Siège qui a abandonné, le cas échéant. */
    val resigned: Int?,
) {
    val isFull: Boolean get() = guest != null

    fun record(): MatchRecord = MatchRecord(game, MatchMode.ONLINE, level = 0, starter = starter, moves = moves)

    fun name(seat: Int): String? = if (seat == 0) host else guest
}

enum class OnlineError {
    /** Aucune adresse de serveur : le jeu en ligne n'est pas ouvert dans cette version. */
    NOT_CONFIGURED,

    /** Pas de réseau, ou serveur injoignable. */
    NETWORK,

    /** Aucun salon ne porte ce code. */
    NOT_FOUND,

    /** Le salon a déjà ses deux joueurs. */
    FULL,

    /** Le serveur a refusé l'écriture (règles, coup déjà joué). */
    REFUSED,
}

sealed interface OnlineResult<out T> {
    data class Ok<T>(
        val value: T,
    ) : OnlineResult<T>

    data class Failure(
        val error: OnlineError,
    ) : OnlineResult<Nothing>
}

/** Codes de salon : six caractères faciles à dicter (ni O ni 0, ni I ni 1). */
object RoomCodes {
    const val LENGTH = 6
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generate(random: Random): String = CharArray(LENGTH) { ALPHABET[random.nextInt(ALPHABET.length)] }.concatToString()

    /** Met en forme ce que le joueur a tapé (majuscules, sans espaces ni tirets) ; null si ce n'est pas un code. */
    fun normalize(input: String): String? {
        val cleaned = input.uppercase().filter { it != ' ' && it != '-' }
        return cleaned.takeIf { it.length == LENGTH && it.all { c -> c in ALPHABET } }
    }
}
