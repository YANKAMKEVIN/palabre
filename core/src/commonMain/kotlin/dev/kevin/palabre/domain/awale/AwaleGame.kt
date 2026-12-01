package dev.kevin.palabre.domain.awale

import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.domain.game.GameEnd
import dev.kevin.palabre.domain.game.GameId

/** L'awalé vu comme un jeu de Palabre : un coup est le numéro de la case semée (0 à 11). */
object AwaleGame : BoardGame<AwaleState, Int> {
    private const val HOARD = 0.6
    private const val WEAK = 1.2

    override val id = GameId.AWALE

    override fun initial(starter: Int): AwaleState = Awale.initialState(Player.of(starter))

    override fun turn(state: AwaleState): Int = state.turn.index

    override fun moves(state: AwaleState): List<Int> = if (isOver(state)) emptyList() else Awale.legalMoves(state)

    override fun play(
        state: AwaleState,
        move: Int,
    ): AwaleState = Awale.play(state, move).state

    override fun end(
        state: AwaleState,
        legal: List<Int>,
    ): GameEnd? = Awale.evaluateEnd(state)?.first?.let { GameEnd(it.winner?.index, it.reason.code) }

    override fun score(
        state: AwaleState,
        seat: Int,
    ): Int = state.scores[seat]

    /** Graines capturées d'abord, puis graines gardées chez soi et cases adverses fragiles (1 ou 2 graines). */
    override fun evaluate(
        state: AwaleState,
        seat: Int,
    ): Double {
        val me = Player.of(seat)
        val them = me.other
        var v = (state.scores[seat] - state.scores[them.index]) * 10.0
        v += (Awale.seedsOnSide(state.pits, me) - Awale.seedsOnSide(state.pits, them)) * HOARD
        for (i in Awale.sideOf(them)) if (state.pits[i] == 1 || state.pits[i] == 2) v += WEAK
        for (i in Awale.sideOf(me)) if (state.pits[i] == 1 || state.pits[i] == 2) v -= WEAK
        return v
    }

    override fun notation(move: Int): String = move.toString()

    private fun isOver(state: AwaleState): Boolean =
        state.scores[0] >= Awale.WIN_SCORE || state.scores[1] >= Awale.WIN_SCORE || state.quiet >= Awale.STALL_LIMIT
}
