package dev.kevin.palabre.domain.match

import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MatchControllerTest {
    private val base = MatchRecord(GameId.AWALE, MatchMode.AI, level = 2, starter = 0, seed = 9)

    @Test
    fun `joue - enregistre et annule`() {
        val c = MatchController(AwaleGame, base)
        assertEquals(0, c.turn)
        assertTrue(c.play(2))
        assertFalse(c.play(2), "ce n'est plus à Sud")
        assertTrue(c.playNotation("8"))
        assertFalse(c.playNotation("zz"))
        assertEquals(listOf("2", "8"), c.record.moves)
        assertEquals(2, c.plies)
        assertEquals(base.copy(moves = listOf("2", "8")), c.record)
        assertEquals(2, c.undo(5))
        assertEquals(AwaleGame.initial(0), c.state)
        assertEquals(0, c.undo(1))
        assertNull(c.end)
        assertEquals(6, c.legal.size)
    }

    @Test
    fun `une partie enregistree se rejoue a l'identique`() {
        val c = MatchController(DamesGame, base.copy(game = GameId.DAMES, starter = 1))
        repeat(12) { assertTrue(c.play(c.legal.first())) }
        val again = assertNotNull(MatchController.replay(DamesGame, c.record))
        assertEquals(c.state, again.state)
        assertEquals(c.record, again.record)
    }

    @Test
    fun `un enregistrement incoherent est refuse`() {
        assertNull(MatchController.replay(AwaleGame, base.copy(moves = listOf("2", "2"))))
        assertNull(MatchController.replay(AwaleGame, base.copy(game = GameId.DAMES)))
        assertNull(MatchController.replay(AwaleGame, base.copy(starter = 3)))
        assertNull(MatchController.replay(AwaleGame, base.copy(moves = List(MatchController.MAX_MOVES + 1) { "0" })))
        assertNotNull(MatchController.replay(AwaleGame, base))
    }

    @Test
    fun `plus aucun coup une fois la partie finie`() {
        val c = MatchController(DamesGame, base.copy(game = GameId.DAMES))
        var guard = 0
        while (c.end == null && guard++ < 3000) c.play(c.legal.first())
        assertNotNull(c.end)
        val plies = c.plies
        c.legal.firstOrNull()?.let { assertFalse(c.play(it)) }
        assertEquals(plies, c.plies)
    }
}
