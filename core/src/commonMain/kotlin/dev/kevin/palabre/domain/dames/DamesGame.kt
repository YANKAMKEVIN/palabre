package dev.kevin.palabre.domain.dames

import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.domain.game.GameEnd
import dev.kevin.palabre.domain.game.GameId

/** Les dames vues comme un jeu de Palabre : un coup se note « 52-43 » ou « 52x34x16 ». */
object DamesGame : BoardGame<DamesState, DamesMove> {
    const val REASON_BLOCKED = "bloque"
    const val REASON_DRAW = "nulle"
    private const val MAN = 100.0
    private const val KING = 320.0
    private const val ADVANCE = 4.0
    private const val CENTER = 3.0

    override val id = GameId.DAMES

    override fun initial(starter: Int): DamesState = Dames.initialState(starter)

    override fun turn(state: DamesState): Int = state.turn

    override fun moves(state: DamesState): List<DamesMove> = if (state.quiet >= Dames.QUIET_LIMIT) emptyList() else Dames.legalMoves(state)

    override fun play(
        state: DamesState,
        move: DamesMove,
    ): DamesState = Dames.apply(state, move)

    override fun end(
        state: DamesState,
        legal: List<DamesMove>,
    ): GameEnd? =
        when {
            state.quiet >= Dames.QUIET_LIMIT -> GameEnd(null, REASON_DRAW)
            legal.isEmpty() -> GameEnd(1 - state.turn, REASON_BLOCKED)
            else -> null
        }

    override fun score(
        state: DamesState,
        seat: Int,
    ): Int = Dames.PIECES - Dames.count(state, 1 - seat)

    /** Matériel (une dame vaut un peu plus de trois pions), avancée des pions et tenue du centre. */
    override fun evaluate(
        state: DamesState,
        seat: Int,
    ): Double {
        var v = 0.0
        for (c in 0 until Dames.CELLS) {
            val p = state.cells[c]
            val owner = Dames.owner(p) ?: continue
            var w =
                if (Dames.isKing(p)) {
                    KING
                } else {
                    val advanced = if (owner == 0) Dames.SIZE - 1 - Dames.row(c) else Dames.row(c)
                    MAN + advanced * ADVANCE
                }
            if (Dames.col(c) in 2..5 && Dames.row(c) in 2..5) w += CENTER
            v += if (owner == seat) w else -w
        }
        return v
    }

    override fun notation(move: DamesMove): String = Dames.notation(move)
}
