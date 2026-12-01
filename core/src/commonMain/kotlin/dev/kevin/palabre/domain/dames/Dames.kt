package dev.kevin.palabre.domain.dames

import dev.kevin.palabre.domain.dames.DamesState.Companion.EMPTY
import dev.kevin.palabre.domain.dames.DamesState.Companion.KING_0
import dev.kevin.palabre.domain.dames.DamesState.Companion.KING_1
import dev.kevin.palabre.domain.dames.DamesState.Companion.MAN_0
import dev.kevin.palabre.domain.dames.DamesState.Companion.MAN_1
import kotlin.math.abs

/**
 * Règles des dames telles qu'on les joue le plus souvent en Afrique francophone, sur 8 × 8 :
 *
 * - le pion avance d'une case en diagonale, mais prend en avant comme en arrière ;
 * - la dame « vole » : elle se déplace et prend à distance sur toute la diagonale ;
 * - la prise est obligatoire, et il faut prendre le plus de pièces possible (règle de la majorité) ;
 * - les pièces prises ne sont retirées qu'à la fin du coup et ne peuvent être sautées deux fois ;
 * - un pion qui termine son coup sur la dernière rangée devient dame (pas s'il ne fait qu'y passer) ;
 * - celui qui n'a plus de coup a perdu ; 40 demi-coups de dames sans prise : partie nulle.
 */
object Dames {
    const val SIZE = 8
    const val CELLS = SIZE * SIZE
    const val MEN_ROWS = 3
    const val PIECES = 12

    /** Demi-coups sans prise ni coup de pion avant la nulle. */
    const val QUIET_LIMIT = 40

    private val DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)

    fun row(cell: Int): Int = cell / SIZE

    fun col(cell: Int): Int = cell % SIZE

    fun isDark(cell: Int): Boolean = (row(cell) + col(cell)) % 2 == 1

    fun owner(piece: Int): Int? =
        when {
            piece > 0 -> 0
            piece < 0 -> 1
            else -> null
        }

    fun isKing(piece: Int): Boolean = abs(piece) == 2

    fun initialState(starter: Int = 0): DamesState {
        val cells =
            List(CELLS) { c ->
                when {
                    !isDark(c) -> EMPTY
                    row(c) < MEN_ROWS -> MAN_1
                    row(c) >= SIZE - MEN_ROWS -> MAN_0
                    else -> EMPTY
                }
            }
        return DamesState(cells, starter, 0, 0)
    }

    fun count(
        state: DamesState,
        seat: Int,
    ): Int = state.cells.count { owner(it) == seat }

    /** Coups légaux du joueur au trait : les prises les plus longues s'il y en a, sinon les déplacements. */
    fun legalMoves(state: DamesState): List<DamesMove> {
        val cells = state.cells.toIntArray()
        val captures = ArrayList<DamesMove>()
        for (c in 0 until CELLS) {
            if (owner(cells[c]) == state.turn) collectCaptures(cells, c, cells[c], c, listOf(c), emptyList(), captures)
        }
        if (captures.isNotEmpty()) {
            val best = captures.maxOf { it.captured.size }
            return captures.filter { it.captured.size == best }
        }
        val moves = ArrayList<DamesMove>()
        for (c in 0 until CELLS) {
            if (owner(cells[c]) == state.turn) collectSteps(cells, c, moves)
        }
        return moves
    }

    private fun inside(
        r: Int,
        c: Int,
    ): Boolean = r in 0 until SIZE && c in 0 until SIZE

    private fun collectSteps(
        cells: IntArray,
        from: Int,
        out: MutableList<DamesMove>,
    ) {
        val piece = cells[from]
        val forward = if (piece > 0) -1 else 1
        for ((dr, dc) in DIRS) {
            if (!isKing(piece) && dr != forward) continue
            var r = row(from) + dr
            var c = col(from) + dc
            while (inside(r, c) && cells[r * SIZE + c] == EMPTY) {
                out.add(DamesMove(listOf(from, r * SIZE + c), emptyList()))
                if (!isKing(piece)) break
                r += dr
                c += dc
            }
        }
    }

    /**
     * Explore les prises en profondeur depuis [at]. La case d'origine compte comme vide (la pièce est
     * en main) ; une pièce déjà prise bloque le passage tant que le coup n'est pas fini.
     */
    @Suppress("LongParameterList")
    private fun collectCaptures(
        cells: IntArray,
        origin: Int,
        piece: Int,
        at: Int,
        path: List<Int>,
        taken: List<Int>,
        out: MutableList<DamesMove>,
    ) {
        var extended = false
        for ((dr, dc) in DIRS) {
            for ((victim, landing) in jumps(cells, origin, piece, at, dr, dc, taken)) {
                extended = true
                collectCaptures(cells, origin, piece, landing, path + landing, taken + victim, out)
            }
        }
        if (!extended && taken.isNotEmpty()) out.add(DamesMove(path, taken))
    }

    /** Prises possibles depuis [at] dans une direction : (pièce prise, case d'arrivée). */
    @Suppress("LongParameterList")
    private fun jumps(
        cells: IntArray,
        origin: Int,
        piece: Int,
        at: Int,
        dr: Int,
        dc: Int,
        taken: List<Int>,
    ): List<Pair<Int, Int>> {
        fun free(cell: Int) = cells[cell] == EMPTY || cell == origin
        val me = owner(piece)
        var r = row(at) + dr
        var c = col(at) + dc
        if (isKing(piece)) {
            while (inside(r, c) && free(r * SIZE + c)) {
                r += dr
                c += dc
            }
        }
        if (!inside(r, c)) return emptyList()
        val victim = r * SIZE + c
        val other = owner(cells[victim])
        if (free(victim) || other == me || victim in taken) return emptyList()
        val out = ArrayList<Pair<Int, Int>>()
        r += dr
        c += dc
        while (inside(r, c) && free(r * SIZE + c)) {
            out.add(victim to r * SIZE + c)
            if (!isKing(piece)) break
            r += dr
            c += dc
        }
        return out
    }

    fun play(
        state: DamesState,
        move: DamesMove,
    ): DamesState {
        require(move in legalMoves(state)) { "Coup illégal : ${notation(move)}" }
        return apply(state, move)
    }

    /** Applique un coup supposé légal (utilisé par l'IA, qui vient de le générer). */
    fun apply(
        state: DamesState,
        move: DamesMove,
    ): DamesState {
        val cells = state.cells.toMutableList()
        val piece = cells[move.from]
        cells[move.from] = EMPTY
        for (v in move.captured) cells[v] = EMPTY
        val crowned = !isKing(piece) && row(move.to) == if (piece > 0) 0 else SIZE - 1
        cells[move.to] = if (crowned) piece * 2 else piece
        val quiet = if (move.isCapture || !isKing(piece)) 0 else state.quiet + 1
        return DamesState(cells, 1 - state.turn, quiet, state.ply + 1)
    }

    /** Vrai si le pion du coup est devenu dame à l'arrivée. */
    fun crowns(
        state: DamesState,
        move: DamesMove,
    ): Boolean {
        val piece = state.cells[move.from]
        return !isKing(piece) && row(move.to) == if (piece > 0) 0 else SIZE - 1
    }

    fun notation(move: DamesMove): String = move.path.joinToString(if (move.isCapture) "x" else "-")

    fun isValidState(state: DamesState): Boolean =
        state.cells.size == CELLS &&
            state.turn in 0..1 &&
            state.quiet >= 0 &&
            state.ply >= 0 &&
            state.cells.withIndex().all { (i, p) -> p in KING_1..KING_0 && (p == EMPTY || isDark(i)) } &&
            count(state, 0) <= PIECES &&
            count(state, 1) <= PIECES &&
            state.cells.withIndex().none { (i, p) -> (p == MAN_0 && row(i) == 0) || (p == MAN_1 && row(i) == SIZE - 1) }
}
