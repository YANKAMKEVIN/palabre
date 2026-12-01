package dev.kevin.palabre.domain.game

import dev.kevin.kit.random.Mulberry32
import dev.kevin.palabre.domain.awale.Awale
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.dames.DamesGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Ce que tout jeu de Palabre doit garantir à l'IA, aux sauvegardes et au jeu en ligne. */
class BoardGameContractTest {
    private fun <S, M> playout(
        game: BoardGame<S, M>,
        seed: Long,
        starter: Int,
    ): Pair<S, List<String>> {
        val rng = Mulberry32(seed)
        var s = game.initial(starter)
        val notations = ArrayList<String>()
        assertEquals(starter, game.turn(s))
        while (true) {
            val moves = game.moves(s)
            if (game.end(s, moves) != null) break
            assertTrue(moves.isNotEmpty(), "pas de fin mais aucun coup")
            assertEquals(moves.size, moves.map(game::notation).toSet().size, "notations en double")
            val m = moves[rng.nextInt(moves.size)]
            assertEquals(m, game.parse(s, game.notation(m)))
            notations.add(game.notation(m))
            s = game.play(s, m)
            assertTrue(notations.size < 3000)
        }
        return s to notations
    }

    private fun <S, M> check(game: BoardGame<S, M>) {
        repeat(25) { i ->
            val (final, notations) = playout(game, 77L + i, i % 2)
            val end = assertNotNull(game.end(final))
            assertTrue(end.winner == null || end.winner in 0..1)
            assertTrue(end.reason.isNotEmpty())
            assertTrue(game.moves(final).isEmpty() || game.end(final) != null)
            // La même liste de notations redonne la même position finale.
            var s = game.initial(i % 2)
            for (n in notations) s = game.play(s, assertNotNull(game.parse(s, n)))
            assertEquals(final, s)
            assertEquals(-game.evaluate(final, 0), game.evaluate(final, 1), 1e-9)
        }
        assertNull(game.parse(game.initial(0), "n'importe quoi"))
    }

    @Test
    fun `awale respecte le contrat`() = check(AwaleGame)

    @Test
    fun `dames respecte le contrat`() = check(DamesGame)

    @Test
    fun `registre des jeux et codes stables`() {
        assertSame(AwaleGame, Games.of(GameId.AWALE))
        assertSame(DamesGame, Games.of(GameId.DAMES))
        assertEquals(GameId.AWALE, GameId.fromCode("awale"))
        assertEquals(GameId.DAMES, GameId.fromCode("dames"))
        assertNull(GameId.fromCode("echecs"))
        GameId.entries.forEach { assertEquals(it, Games.of(it).id) }
    }

    @Test
    fun `awale - score - fin et coups`() {
        val s = AwaleGame.initial(1)
        assertEquals(1, AwaleGame.turn(s))
        assertEquals(listOf(6, 7, 8, 9, 10, 11), AwaleGame.moves(s))
        assertEquals(0, AwaleGame.score(s, 0))
        assertNull(AwaleGame.end(s))
        val won = s.copy(scores = listOf(Awale.WIN_SCORE, 3), pits = List(12) { if (it < 5) 4 else 0 })
        assertEquals(0, AwaleGame.end(won)?.winner)
        assertTrue(AwaleGame.moves(won).isEmpty())
        assertTrue(AwaleGame.evaluate(won, 0) > 0)
    }
}
