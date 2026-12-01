package dev.kevin.palabre.domain.dames

import dev.kevin.kit.random.Mulberry32
import dev.kevin.palabre.domain.dames.DamesState.Companion.EMPTY
import dev.kevin.palabre.domain.dames.DamesState.Companion.KING_0
import dev.kevin.palabre.domain.dames.DamesState.Companion.KING_1
import dev.kevin.palabre.domain.dames.DamesState.Companion.MAN_0
import dev.kevin.palabre.domain.dames.DamesState.Companion.MAN_1
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DamesTest {
    private fun cell(
        row: Int,
        col: Int,
    ) = row * 8 + col

    /** Position posée à la main : liste de (rangée, colonne, pièce). */
    private fun position(
        turn: Int,
        vararg pieces: Triple<Int, Int, Int>,
        quiet: Int = 0,
    ): DamesState {
        val cells = MutableList(64) { EMPTY }
        for ((r, c, p) in pieces) cells[cell(r, c)] = p
        return DamesState(cells, turn, quiet, 0)
    }

    @Test
    fun `position initiale - douze pions par camp sur les cases sombres`() {
        val s = Dames.initialState()
        assertEquals(12, Dames.count(s, 0))
        assertEquals(12, Dames.count(s, 1))
        assertTrue(s.cells.withIndex().all { (i, p) -> p == EMPTY || Dames.isDark(i) })
        assertTrue(Dames.isValidState(s))
        assertEquals(7, Dames.legalMoves(s).size)
        assertEquals(7, Dames.legalMoves(Dames.initialState(starter = 1)).size)
        assertEquals(MAN_0, s.cells[cell(7, 0)])
        assertEquals(MAN_1, s.cells[cell(0, 1)])
    }

    @Test
    fun `le pion avance d'une case vers l'avant seulement`() {
        val s = position(0, Triple(4, 3, MAN_0))
        assertEquals(setOf(cell(3, 2), cell(3, 4)), Dames.legalMoves(s).map { it.to }.toSet())
        val t = position(1, Triple(4, 3, MAN_1))
        assertEquals(setOf(cell(5, 2), cell(5, 4)), Dames.legalMoves(t).map { it.to }.toSet())
    }

    @Test
    fun `la prise est obligatoire et le pion prend aussi en arriere`() {
        val s = position(0, Triple(4, 3, MAN_0), Triple(5, 4, MAN_1), Triple(6, 1, MAN_0))
        val moves = Dames.legalMoves(s)
        assertEquals(1, moves.size)
        assertEquals(listOf(cell(4, 3), cell(6, 5)), moves[0].path)
        assertEquals(listOf(cell(5, 4)), moves[0].captured)
        val next = Dames.play(s, moves[0])
        assertEquals(EMPTY, next.cells[cell(5, 4)])
        assertEquals(MAN_0, next.cells[cell(6, 5)])
        assertEquals(1, next.turn)
    }

    @Test
    fun `il faut prendre le plus de pieces possible`() {
        // Deux prises possibles : une simple à gauche, une double à droite. Seule la double est légale.
        val s =
            position(
                0,
                Triple(5, 2, MAN_0),
                Triple(4, 1, MAN_1),
                Triple(4, 3, MAN_1),
                Triple(2, 5, MAN_1),
            )
        val moves = Dames.legalMoves(s)
        assertEquals(1, moves.size)
        assertEquals(listOf(cell(5, 2), cell(3, 4), cell(1, 6)), moves[0].path)
        assertEquals(2, moves[0].captured.size)
        assertEquals("42x28x14", Dames.notation(moves[0]))
    }

    @Test
    fun `la dame vole - deplacement et prise a distance`() {
        val s = position(0, Triple(7, 0, KING_0))
        assertEquals(7, Dames.legalMoves(s).size)
        val t = position(0, Triple(7, 0, KING_0), Triple(4, 3, MAN_1))
        val captures = Dames.legalMoves(t)
        assertTrue(captures.all { it.captured == listOf(cell(4, 3)) })
        assertEquals(setOf(cell(3, 4), cell(2, 5), cell(1, 6), cell(0, 7)), captures.map { it.to }.toSet())
    }

    @Test
    fun `deux pieces collees ne se prennent pas - et on ne saute pas ses propres pieces`() {
        val s = position(0, Triple(7, 0, KING_0), Triple(5, 2, MAN_1), Triple(4, 3, MAN_1))
        assertTrue(Dames.legalMoves(s).none { it.isCapture })
        val t = position(0, Triple(5, 2, MAN_0), Triple(4, 3, MAN_0), Triple(4, 1, MAN_1), Triple(3, 0, MAN_1))
        assertTrue(Dames.legalMoves(t).none { it.isCapture })
    }

    @Test
    fun `une piece prise ne se saute pas deux fois et bloque le passage jusqu'a la fin du coup`() {
        // La dame prend en (5,2) puis pourrait revenir sur la même diagonale : la pièce déjà prise l'arrête.
        val s = position(0, Triple(7, 0, KING_0), Triple(5, 2, MAN_1), Triple(2, 3, MAN_1))
        val moves = Dames.legalMoves(s)
        assertTrue(moves.all { it.captured.toSet().size == it.captured.size })
        assertEquals(2, moves.maxOf { it.captured.size })
        assertTrue(moves.all { it.captured.size == 2 })
    }

    @Test
    fun `le pion devient dame en finissant sur la derniere rangee - pas en y passant`() {
        val s = position(0, Triple(1, 2, MAN_0))
        val move = Dames.legalMoves(s).first()
        assertTrue(Dames.crowns(s, move))
        assertEquals(KING_0, Dames.play(s, move).cells[move.to])
        // Prise qui passe par la dernière rangée puis repart : le pion reste pion.
        val t = position(0, Triple(2, 1, MAN_0), Triple(1, 2, MAN_1), Triple(1, 4, MAN_1))
        val through = Dames.legalMoves(t).single()
        assertEquals(listOf(cell(2, 1), cell(0, 3), cell(2, 5)), through.path)
        assertFalse(Dames.crowns(t, through))
        assertEquals(MAN_0, Dames.play(t, through).cells[cell(2, 5)])
        val u = position(1, Triple(6, 1, MAN_1))
        assertEquals(KING_1, Dames.play(u, Dames.legalMoves(u).first()).cells[cell(7, 0)])
    }

    @Test
    fun `la case de depart compte comme vide pendant une rafle`() {
        // Rafle en boucle : le pion repasse par sa case de départ.
        val s =
            position(
                0,
                Triple(5, 2, MAN_0),
                Triple(4, 3, MAN_1),
                Triple(2, 3, MAN_1),
                Triple(2, 1, MAN_1),
                Triple(4, 1, MAN_1),
            )
        val best = Dames.legalMoves(s)
        assertEquals(4, best.first().captured.size)
        assertTrue(best.all { it.to == cell(5, 2) })
    }

    @Test
    fun `sans coup on a perdu - bloque ou sans piece`() {
        val blocked = position(0, Triple(7, 0, MAN_0), Triple(6, 1, MAN_1), Triple(5, 2, MAN_1))
        assertTrue(Dames.legalMoves(blocked).isEmpty())
        assertEquals(1, DamesGame.end(blocked)?.winner)
        assertEquals(DamesGame.REASON_BLOCKED, DamesGame.end(blocked)?.reason)
        val wiped = position(1, Triple(7, 0, MAN_0))
        assertEquals(0, DamesGame.end(wiped)?.winner)
        assertNull(DamesGame.end(Dames.initialState()))
    }

    @Test
    fun `quarante demi-coups de dames sans prise font une nulle`() {
        val s = position(0, Triple(7, 0, KING_0), Triple(0, 7, KING_1), quiet = Dames.QUIET_LIMIT - 1)
        assertNull(DamesGame.end(s))
        val next = Dames.play(s, Dames.legalMoves(s).first())
        assertEquals(Dames.QUIET_LIMIT, next.quiet)
        val end = assertNotNull(DamesGame.end(next))
        assertNull(end.winner)
        assertTrue(DamesGame.moves(next).isEmpty())
        // Un coup de pion remet le compteur à zéro.
        val man = position(0, Triple(7, 0, KING_0), Triple(6, 5, MAN_0), Triple(0, 7, KING_1), quiet = 30)
        assertEquals(0, Dames.play(man, Dames.legalMoves(man).first { it.from == cell(6, 5) }).quiet)
    }

    @Test
    fun `un coup illegal est refuse`() {
        val s = Dames.initialState()
        assertFailsWith<IllegalArgumentException> { Dames.play(s, DamesMove(listOf(cell(5, 0), cell(3, 2)), emptyList())) }
        assertNull(DamesGame.parse(s, "40-10"))
        assertNotNull(DamesGame.parse(s, "40-33"))
    }

    @Test
    fun `score - pieces prises a l'adversaire`() {
        val s = position(0, Triple(7, 0, MAN_0), Triple(0, 1, MAN_1), Triple(0, 3, MAN_1))
        assertEquals(10, DamesGame.score(s, 0))
        assertEquals(11, DamesGame.score(s, 1))
        assertTrue(DamesGame.evaluate(s, 1) > 0)
        assertEquals(-DamesGame.evaluate(s, 1), DamesGame.evaluate(s, 0))
    }

    @Test
    fun `des parties au hasard restent toujours valides et se terminent`() {
        repeat(40) { game ->
            val rng = Mulberry32(1000L + game)
            var s = Dames.initialState(game % 2)
            var plies = 0
            while (DamesGame.end(s) == null) {
                val moves = DamesGame.moves(s)
                val best = moves.maxOf { it.captured.size }
                assertTrue(moves.all { it.captured.size == best })
                val before = Dames.count(s, 0) + Dames.count(s, 1)
                val m = moves[rng.nextInt(moves.size)]
                s = Dames.play(s, m)
                assertTrue(Dames.isValidState(s), "position invalide après ${Dames.notation(m)}")
                assertEquals(before - m.captured.size, Dames.count(s, 0) + Dames.count(s, 1))
                plies++
                assertTrue(plies < 2000, "partie interminable")
            }
        }
    }

    @Test
    fun `etats invalides reconnus`() {
        val s = Dames.initialState()
        assertFalse(Dames.isValidState(s.copy(cells = s.cells.dropLast(1))))
        assertFalse(Dames.isValidState(s.copy(turn = 2)))
        assertFalse(Dames.isValidState(s.copy(cells = s.cells.toMutableList().also { it[0] = MAN_0 })))
        assertFalse(Dames.isValidState(position(0, Triple(0, 1, MAN_0))))
        assertEquals(0, Dames.owner(KING_0))
        assertEquals(1, Dames.owner(KING_1))
        assertNull(Dames.owner(EMPTY))
    }
}
