package dev.kevin.palabre.presentation

import dev.kevin.palabre.domain.awale.Awale
import dev.kevin.palabre.domain.dames.Dames
import dev.kevin.palabre.domain.dames.DamesState
import dev.kevin.palabre.presentation.board.AwaleBoardAdapter
import dev.kevin.palabre.presentation.board.BoardInput
import dev.kevin.palabre.presentation.board.DamesBoardAdapter
import dev.kevin.palabre.presentation.board.TapResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BoardAdaptersTest {
    @Test
    fun `awale - cases jouables - conseil - et semis rejoue graine par graine`() {
        val start = Awale.initialState()
        val first = AwaleBoardAdapter.project(BoardInput(start, null, null, Awale.legalMoves(start), emptyList(), 3, true, 0, 0))
        assertEquals(12, first.pits.size)
        assertEquals(listOf(0, 1, 2, 3, 4, 5), first.pits.filter { it.playable }.map { it.index })
        assertEquals(listOf(3), first.pits.filter { it.hinted }.map { it.index })
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1), first.pits.map { it.owner })
        assertNull(first.before)
        assertEquals(first.pits.map { it.seeds }, first.seedsDuring(0))

        val after = Awale.play(start, 2).state
        val shown = AwaleBoardAdapter.project(BoardInput(after, start, 2, emptyList(), emptyList(), null, false, 0, 1))
        assertEquals(listOf(3, 4, 5, 6), shown.path)
        assertEquals(2, shown.from)
        assertTrue(shown.pits.none { it.playable })
        assertEquals(listOf(4, 4, 0, 4, 4, 4, 4, 4, 4, 4, 4, 4), shown.seedsDuring(0))
        assertEquals(listOf(4, 4, 0, 5, 5, 4, 4, 4, 4, 4, 4, 4), shown.seedsDuring(2))
        assertEquals(after.pits, shown.seedsDuring(4))
        assertEquals(after.pits, shown.seedsDuring(99))
    }

    @Test
    fun `awale - toucher - effets et duree`() {
        val s = Awale.initialState()
        assertEquals(TapResult.Play(4), AwaleBoardAdapter.tap(s, Awale.legalMoves(s), emptyList(), 4))
        assertEquals(TapResult.Ignore, AwaleBoardAdapter.tap(s, Awale.legalMoves(s), emptyList(), 9))
        val quiet = AwaleBoardAdapter.effect(s, 0)
        assertEquals(4, quiet.steps)
        assertEquals(0, quiet.captured)
        val capture = s.copy(pits = listOf(0, 0, 0, 0, 0, 1, 1, 4, 4, 4, 4, 4), scores = listOf(13, 13))
        val taken = AwaleBoardAdapter.effect(capture, 5)
        assertEquals(2, taken.captured)
        assertTrue(AwaleBoardAdapter.animationMs(taken) > AwaleBoardAdapter.animationMs(taken.copy(captured = 0)))
        val board =
            AwaleBoardAdapter.project(
                BoardInput(Awale.play(capture, 5).state, capture, 5, emptyList(), emptyList(), null, false, 1, 2),
            )
        assertEquals(listOf(6), board.captured)
        assertEquals(1, board.perspective)
    }

    private fun dames(
        turn: Int,
        vararg pieces: Pair<Int, Int>,
    ): DamesState = DamesState(MutableList(64) { DamesState.EMPTY }.also { c -> pieces.forEach { (i, p) -> c[i] = p } }, turn, 0, 0)

    @Test
    fun `dames - on touche une piece puis sa case d'arrivee`() {
        val s = Dames.initialState()
        val legal = Dames.legalMoves(s)
        assertEquals(TapResult.Ignore, DamesBoardAdapter.tap(s, legal, emptyList(), 0))
        assertEquals(TapResult.Select(listOf(40)), DamesBoardAdapter.tap(s, legal, emptyList(), 40))
        val picked = DamesBoardAdapter.project(BoardInput(s, null, null, legal, listOf(40), null, true, 0, 0))
        assertEquals(listOf(33), picked.cells.filter { it.target }.map { it.index })
        assertTrue(picked.cells[40].selected)
        assertEquals(4, picked.cells.count { it.selectable })
        assertFalse(picked.mustCapture)
        val play = assertIs<TapResult.Play<*>>(DamesBoardAdapter.tap(s, legal, listOf(40), 33))
        assertEquals(legal.first { it.from == 40 && it.to == 33 }, play.move)
        // Toucher une autre pièce la prend en main ; toucher ailleurs repose la pièce.
        assertEquals(TapResult.Select(listOf(42)), DamesBoardAdapter.tap(s, legal, listOf(40), 42))
        assertEquals(TapResult.Select(emptyList()), DamesBoardAdapter.tap(s, legal, listOf(40), 0))
    }

    @Test
    fun `dames - une rafle se joue case par case ou en touchant directement l'arrivee`() {
        val s = dames(0, 42 to DamesState.MAN_0, 35 to DamesState.MAN_1, 21 to DamesState.MAN_1)
        val legal = Dames.legalMoves(s)
        assertEquals(listOf(42, 28, 14), legal.single().path)
        val board = DamesBoardAdapter.project(BoardInput(s, null, null, legal, emptyList(), legal.single(), true, 0, 0))
        assertTrue(board.mustCapture)
        assertEquals(listOf(14, 42), board.cells.filter { it.hinted }.map { it.index })
        assertEquals(TapResult.Select(listOf(42, 28)), DamesBoardAdapter.tap(s, legal, listOf(42), 28))
        assertEquals(TapResult.Play(legal.single()), DamesBoardAdapter.tap(s, legal, listOf(42, 28), 14))
        assertEquals(TapResult.Play(legal.single()), DamesBoardAdapter.tap(s, legal, listOf(42), 14))
        val effect = DamesBoardAdapter.effect(s, legal.single())
        assertEquals(2, effect.steps)
        assertEquals(2, effect.captured)
        assertFalse(effect.crowned)
        assertTrue(DamesBoardAdapter.animationMs(effect) > 0)
        val after = Dames.play(s, legal.single())
        val shown = DamesBoardAdapter.project(BoardInput(after, s, legal.single(), emptyList(), emptyList(), null, false, 1, 1))
        assertEquals(listOf(42, 28, 14), shown.path)
        assertEquals(listOf(35 to DamesState.MAN_1, 21 to DamesState.MAN_1), shown.captured)
        assertEquals(DamesState.MAN_0, shown.moved)
        assertFalse(shown.crowned)
        assertEquals(1, shown.perspective)
    }

    @Test
    fun `dames - couronnement signale`() {
        val s = dames(0, 10 to DamesState.MAN_0)
        val move = Dames.legalMoves(s).first()
        assertTrue(DamesBoardAdapter.effect(s, move).crowned)
        val shown = DamesBoardAdapter.project(BoardInput(Dames.play(s, move), s, move, emptyList(), emptyList(), null, false, 0, 1))
        assertTrue(shown.crowned)
        assertEquals(DamesState.KING_0, shown.cells[move.to].piece)
    }
}
