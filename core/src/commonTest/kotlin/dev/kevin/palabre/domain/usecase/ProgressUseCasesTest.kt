package dev.kevin.palabre.domain.usecase

import dev.kevin.palabre.FakeProgressRepository
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.dames.Dames
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.model.Streak
import dev.kevin.palabre.domain.model.Tally
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressUseCasesTest {
    private val repo = FakeProgressRepository()
    private val awale = MatchRecord(GameId.AWALE, MatchMode.AI, level = 2, starter = 0, moves = listOf("2"), seed = 4)
    private val dames = MatchRecord(GameId.DAMES, MatchMode.DUO, level = 1, starter = 1)

    @Test
    fun `une partie en cours par jeu - gardee puis effacee`() {
        SaveCurrentMatchUseCase(repo)(awale)
        SaveCurrentMatchUseCase(repo)(dames)
        val p = ObserveProgressUseCase(repo)().value
        assertEquals(awale, p.current[GameId.AWALE])
        assertEquals(dames, p.current[GameId.DAMES])
        assertEquals(GameId.DAMES, p.lastGame)
        ClearCurrentMatchUseCase(repo)(GameId.AWALE)
        assertNull(repo.progress.value.current[GameId.AWALE])
        assertNotNull(repo.progress.value.current[GameId.DAMES])
    }

    @Test
    fun `fin de partie - bilan par jeu - mode et niveau - partie en cours effacee`() {
        SaveCurrentMatchUseCase(repo)(awale)
        val record = RecordMatchResultUseCase(repo)
        val first = record(awale, MatchResult.WIN, today = 100)
        assertEquals(Tally(wins = 1), first.tally)
        assertTrue(first.streakAdvanced)
        record(awale, MatchResult.LOSS, today = 100)
        record(awale.copy(level = 3), MatchResult.DRAW, today = 100)
        record(dames, duoResult(), today = 100)
        val p = repo.progress.value
        assertEquals(Tally(1, 1, 0), p.tally(GameId.AWALE, MatchMode.AI, 2))
        assertEquals(Tally(draws = 1), p.tally(GameId.AWALE, MatchMode.AI, 3))
        assertEquals(Tally(draws = 1), p.tally(GameId.DAMES, MatchMode.DUO))
        assertEquals(Tally(), p.tally(GameId.DAMES, MatchMode.ONLINE))
        assertEquals(1, p.wins(GameId.AWALE))
        assertEquals(0, p.wins(GameId.DAMES))
        assertEquals(2, p.tally(GameId.AWALE, MatchMode.AI, 2).total)
        assertNull(p.current[GameId.AWALE])
        assertEquals(setOf(GameId.AWALE, GameId.DAMES), p.learned)
        assertEquals("awale.ia.2", Progress.statKey(GameId.AWALE, MatchMode.AI, 2))
        assertEquals("dames.ligne", Progress.statKey(GameId.DAMES, MatchMode.ONLINE, 3))
    }

    @Test
    fun `serie quotidienne - le lendemain la prolonge - un trou la relance`() {
        val record = RecordMatchResultUseCase(repo)
        assertEquals(Streak(10, 1, 1), record(awale, MatchResult.WIN, 10).streak)
        val same = record(awale, MatchResult.WIN, 10)
        assertFalse(same.streakAdvanced)
        assertEquals(Streak(11, 2, 2), record(awale, MatchResult.LOSS, 11).streak)
        assertEquals(Streak(12, 3, 3), record(awale, MatchResult.LOSS, 12).streak)
        assertEquals(Streak(20, 1, 3), record(awale, MatchResult.LOSS, 20).streak)
        assertEquals(1, RecordMatchResultUseCase.alive(repo.progress.value.streak, 21))
        assertEquals(0, RecordMatchResultUseCase.alive(repo.progress.value.streak, 22))
    }

    @Test
    fun `reglages - nom et remise a zero`() {
        UpdateSettingsUseCase(repo)() { it.copy(music = 0.0, haptics = false) }
        assertEquals(0.0, repo.progress.value.settings.music)
        assertFalse(repo.progress.value.settings.haptics)
        assertEquals("Kevin le Grand", SetPlayerNameUseCase(repo)("  Kevin   le Grand!!  "))
        assertEquals("Kevin le Grand", repo.progress.value.playerName)
        assertEquals(Progress.MAX_NAME, SetPlayerNameUseCase.clean("a".repeat(40)).length)
        assertEquals("", SetPlayerNameUseCase.clean("<>/\\"))
        ResetProgressUseCase(repo)()
        assertEquals(1, repo.resets)
        assertEquals(Progress(), repo.progress.value)
    }

    @Test
    fun `resultat vu d'un siege`() {
        assertEquals(MatchResult.WIN, resultFor(0, 0))
        assertEquals(MatchResult.LOSS, resultFor(1, 0))
        assertEquals(MatchResult.DRAW, resultFor(null, 1))
        assertTrue(MatchMode.AI.hasOpponent())
        assertTrue(MatchMode.ONLINE.hasOpponent())
        assertFalse(MatchMode.DUO.hasOpponent())
        assertEquals(MatchMode.DUO, MatchMode.fromCode("duo"))
        assertNull(MatchMode.fromCode("?"))
    }

    @Test
    fun `l'adversaire et le conseil choisissent un coup legal - toujours le meme pour une meme graine`() =
        runTest {
            val choose = ChooseAiMoveUseCase()
            val s = AwaleGame.initial(0)
            val a = choose(AwaleGame, s, level = 3, seed = 5, ply = 0)
            assertEquals(a, choose(AwaleGame, s, level = 3, seed = 5, ply = 0))
            assertTrue(a in AwaleGame.moves(s))
            val d = Dames.initialState()
            assertTrue(choose(DamesGame, d, level = 4, seed = 1, ply = 0, cap = 1) in Dames.legalMoves(d))
            assertTrue(GetHintUseCase()(DamesGame, d) in Dames.legalMoves(d))
            val over = s.copy(scores = listOf(40, 0), pits = List(12) { 0 })
            assertNull(choose(AwaleGame, over, 1, 0, 0))
            assertNull(GetHintUseCase()(AwaleGame, over))
        }
}
