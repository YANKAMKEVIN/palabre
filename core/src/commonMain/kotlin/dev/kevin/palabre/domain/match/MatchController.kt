package dev.kevin.palabre.domain.match

import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.domain.game.GameEnd
import dev.kevin.palabre.domain.model.MatchRecord

/**
 * Une partie en cours, quel que soit le jeu : position, coups joués, annulation.
 * Tout passe par les notations de [MatchRecord], si bien qu'une partie sauvegardée ou reçue du
 * réseau se rejoue à l'identique.
 */
class MatchController<S, M>(
    val game: BoardGame<S, M>,
    base: MatchRecord,
) {
    private val history = ArrayList<S>().apply { add(game.initial(base.starter)) }
    private val notations = ArrayList<String>()
    private val header = base.copy(moves = emptyList())

    val state: S get() = history.last()

    val record: MatchRecord get() = header.copy(moves = notations.toList())

    val plies: Int get() = notations.size

    val turn: Int get() = game.turn(state)

    val legal: List<M> get() = game.moves(state)

    val end: GameEnd? get() = game.end(state)

    /** Joue un coup légal ; faux (et rien ne change) s'il ne l'est pas ou si la partie est finie. */
    fun play(move: M): Boolean {
        val moves = legal
        if (game.end(state, moves) != null || move !in moves) return false
        history.add(game.play(state, move))
        notations.add(game.notation(move))
        return true
    }

    fun playNotation(text: String): Boolean = game.parse(state, text)?.let(::play) ?: false

    /** Annule jusqu'à [plies] demi-coups ; renvoie le nombre réellement annulé. */
    fun undo(plies: Int): Int {
        val n = minOf(plies, notations.size)
        repeat(n) {
            history.removeAt(history.lastIndex)
            notations.removeAt(notations.lastIndex)
        }
        return n
    }

    companion object {
        /** Coups au-delà desquels un enregistrement est jugé abîmé. */
        const val MAX_MOVES = 2000

        /** Rejoue un enregistrement ; null si un coup est illégal (sauvegarde abîmée, salon incohérent). */
        fun <S, M> replay(
            game: BoardGame<S, M>,
            record: MatchRecord,
        ): MatchController<S, M>? {
            if (record.game != game.id || record.starter !in 0..1 || record.moves.size > MAX_MOVES) return null
            val c = MatchController(game, record)
            for (m in record.moves) if (!c.playNotation(m)) return null
            return c
        }
    }
}
