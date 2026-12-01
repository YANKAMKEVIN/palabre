package dev.kevin.palabre.domain.ai

import dev.kevin.palabre.domain.awale.Awale
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.awale.AwaleState
import dev.kevin.palabre.domain.awale.Player
import dev.kevin.palabre.domain.dames.Dames
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.dames.DamesState
import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.domain.game.GameId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchTest {
    private val strong = SearchSettings(depth = 6)

    @Test
    fun `prend la capture gagnante a l'awale`() {
        // Sud à 23 : la case 5 capture 2 graines en 6 et gagne.
        val s = AwaleState(listOf(0, 0, 0, 0, 3, 1, 1, 4, 4, 4, 4, 4), listOf(23, 0), Player.SOUTH, 0, 0)
        val r = assertNotNull(Search(AwaleGame).best(s, strong, 1))
        assertEquals(5, r.move)
        assertTrue(r.score > Search.WIN / 2)
        assertEquals(r.ranked.first().first, r.move)
    }

    @Test
    fun `meme position - meme reglage - meme graine - meme coup et meme nombre de positions`() {
        val s = Awale.initialState()
        val a = assertNotNull(Search(AwaleGame).best(s, strong, 42))
        val b = assertNotNull(Search(AwaleGame).best(s, strong, 42))
        assertEquals(a, b)
        assertEquals(6, a.depth)
        assertEquals(6, a.ranked.size)
        assertTrue(a.ranked.zipWithNext().all { (x, y) -> x.second >= y.second })
    }

    @Test
    fun `le budget de positions arrete la recherche sans la casser`() {
        val r = assertNotNull(Search(DamesGame).best(Dames.initialState(), SearchSettings(depth = 12, maxNodes = 300), 3))
        assertTrue(r.depth < 12)
        assertTrue(r.move in Dames.legalMoves(Dames.initialState()))
        val tiny = assertNotNull(Search(DamesGame).best(Dames.initialState(), SearchSettings(depth = 12, maxNodes = 1), 3))
        assertEquals(0, tiny.depth)
        assertTrue(tiny.move in Dames.legalMoves(Dames.initialState()))
    }

    @Test
    fun `aux dames - evite de donner une piece et prend ce qui se donne`() {
        val cells = MutableList(64) { DamesState.EMPTY }
        cells[5 * 8 + 2] = DamesState.MAN_0
        cells[7 * 8 + 6] = DamesState.MAN_0
        cells[2 * 8 + 3] = DamesState.MAN_1
        cells[1 * 8 + 4] = DamesState.MAN_1
        val s = DamesState(cells, 0, 0, 0)
        val r = assertNotNull(Search(DamesGame).best(s, SearchSettings(depth = 4), 0))
        // Avancer en (4,3) offrirait le pion : le coup choisi ne le fait pas.
        assertTrue(r.move.to != 4 * 8 + 3 || r.score > -50)
        assertTrue(r.ranked.size > 1)
    }

    @Test
    fun `partie finie - pas de coup`() {
        val over = AwaleState(List(12) { 0 }, listOf(30, 18), Player.SOUTH, 0, 40)
        assertNull(Search(AwaleGame).best(over, strong, 0))
    }

    @Test
    fun `la bevue joue un autre coup que le meilleur`() {
        val s = Awale.initialState()
        val best = assertNotNull(Search(AwaleGame).best(s, SearchSettings(depth = 3), 5)).ranked.first().first
        val clumsy = SearchSettings(depth = 3, blunder = 1.0)
        val picks = (0 until 12).map { assertNotNull(Search(AwaleGame).best(s, clumsy, it.toLong())).move }
        assertTrue(picks.none { it == best })
        assertTrue(picks.toSet().size > 1)
    }

    private fun <S, M> duel(
        game: BoardGame<S, M>,
        strongSeat: Int,
        seed: Long,
    ): Int? {
        var s = game.initial(seed.toInt() % 2)
        var ply = 0
        while (game.end(s) == null && ply < 400) {
            val level = if (game.turn(s) == strongSeat) 3 else 1
            val m = assertNotNull(Search(game).best(s, AiLevels.of(game.id, level).settings, seed * 31 + ply)).move
            s = game.play(s, m)
            ply++
        }
        return game.end(s)?.winner
    }

    @Test
    fun `le niveau 3 domine le niveau 1 dans les deux jeux`() {
        for (game in listOf<BoardGame<*, *>>(AwaleGame, DamesGame)) {
            var wins = 0
            repeat(6) { i -> if (duel(game, i % 2, 10L + i) == i % 2) wins++ }
            assertTrue(wins >= 5, "${game.id} : $wins victoires sur 6")
        }
    }

    @Test
    fun `niveaux - quatre par jeu - plafond des parcours automatises`() {
        for (id in GameId.entries) {
            val levels = AiLevels.of(id)
            assertEquals(AiLevels.COUNT, levels.size)
            assertEquals(listOf(1, 2, 3, 4), levels.map { it.id })
            assertTrue(levels.zipWithNext().all { (a, b) -> a.settings.depth <= b.settings.depth })
            assertEquals(AiLevels.DEFAULT, AiLevels.of(id, 99).id)
            val capped = AiLevels.capped(levels.last(), 1)
            assertEquals(1, capped.settings.depth)
            assertEquals(levels.last(), AiLevels.capped(levels.last(), 0))
        }
    }
}
