package dev.kevin.palabre.presentation

import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.awale.AwaleState
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.dames.DamesMove
import dev.kevin.palabre.domain.dames.DamesState
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.presentation.board.AwaleBoardAdapter
import dev.kevin.palabre.presentation.board.AwaleBoardUi
import dev.kevin.palabre.presentation.board.DamesBoardAdapter
import dev.kevin.palabre.presentation.board.DamesBoardUi
import dev.kevin.palabre.presentation.match.MatchEvent
import dev.kevin.palabre.presentation.match.MatchPresenter
import dev.kevin.palabre.presentation.match.MatchStatus
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.presentation.match.MatchVerdict
import dev.kevin.palabre.presentation.match.PlayerKind
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.navigation.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private typealias AwalePresenter = MatchPresenter<AwaleState, Int, AwaleBoardUi>
private typealias DamesPresenter = MatchPresenter<DamesState, DamesMove, DamesBoardUi>

class MatchPresenterTest {
    private fun awale(
        world: World,
        launch: GameLaunch,
    ): AwalePresenter = MatchPresenter(AwaleGame, AwaleBoardAdapter, launch, world.deps)

    private fun dames(
        world: World,
        launch: GameLaunch,
    ): DamesPresenter = MatchPresenter(DamesGame, DamesBoardAdapter, launch, world.deps)

    private fun MatchUiState<AwaleBoardUi>.playable() = board.pits.firstOrNull { it.playable }?.index

    private suspend fun AwalePresenter.playToEnd(): MatchUiState<AwaleBoardUi> {
        while (true) {
            val s = state.await { it.result != null || it.playable() != null }
            if (s.result != null) return s
            onEvent(MatchEvent.CellTapped(s.playable()!!))
        }
    }

    private suspend fun DamesPresenter.playDamesToEnd(): MatchUiState<DamesBoardUi> {
        while (true) {
            val s = state.await { it.result != null || it.board.cells.any { c -> c.selectable } }
            if (s.result != null) return s
            val serial = s.board.serial
            onEvent(
                MatchEvent.CellTapped(
                    s.board.cells
                        .first { it.selectable }
                        .index,
                ),
            )
            // On suit les cases proposées jusqu'à ce que le coup parte.
            while (state.value.board.serial == serial && state.value.result == null) {
                val target =
                    state.value.board.cells
                        .firstOrNull { it.target } ?: break
                onEvent(MatchEvent.CellTapped(target.index))
            }
        }
    }

    @Test
    fun `premiere partie d'awale contre le telephone - guidee - jouee jusqu'au bout - bilan enregistre`() =
        presenterTest { scope ->
            val world = World()
            val p = awale(world, GameLaunch.Ai(GameId.AWALE, 1))
            p.start(scope)
            val first = p.state.value
            assertEquals(MatchStatus.YOUR_TURN, first.status, "la première partie commence par le joueur")
            assertEquals(PlayerKind.YOU, first.bottom.kind)
            assertEquals(PlayerKind.AI, first.top.kind)
            assertTrue(first.bottom.isActive)
            assertEquals(0, first.tip)
            assertTrue(first.canHint)
            assertFalse(first.canUndo)
            // Le conseil de la première partie arrive tout seul.
            p.state.await { s -> s.board.pits.any { it.hinted } }

            val end = p.playToEnd()
            val result = assertNotNull(end.result)
            assertEquals(MatchStatus.ENDED, end.status)
            assertFalse(end.bottom.isActive || end.top.isActive)
            assertEquals(1, result.streakDays)
            assertTrue(result.streakAdvanced)
            assertTrue(result.title in 0 until 8)
            assertEquals(result.bottomScore, end.bottom.score)
            val saved = world.repo.progress.value
            assertNull(saved.current[GameId.AWALE])
            assertEquals(1, saved.tally(GameId.AWALE, MatchMode.AI, 1).total)
            assertTrue(GameId.AWALE in saved.learned)
            assertTrue("drop" in world.feedback.calls)
            assertTrue(world.feedback.calls.last() in listOf("victory", "defeat"))
            if (result.verdict == MatchVerdict.WIN) assertEquals(2, result.nextLevel) else assertNull(result.nextLevel)
        }

    @Test
    fun `chaque coup est sauvegarde - la partie se reprend la ou elle en etait - et s'annule`() =
        presenterTest { scope ->
            val world = World(Progress(learned = setOf(GameId.AWALE)), seed = 4)
            val p = awale(world, GameLaunch.Ai(GameId.AWALE, 2))
            p.start(scope)
            repeat(3) {
                val s = p.state.await { it.playable() != null }
                p.onEvent(MatchEvent.CellTapped(s.playable()!!))
            }
            val ready = p.state.await { it.playable() != null }
            assertNull(ready.tip, "plus de conseil une fois le jeu appris")
            val record = assertNotNull(world.repo.progress.value.current[GameId.AWALE])
            assertTrue(record.moves.size >= 6)
            assertEquals(2, record.level)

            val resumed = awale(world, GameLaunch.Resume(GameId.AWALE))
            resumed.start(scope)
            assertEquals(
                ready.board.pits.map { it.seeds },
                resumed.state.value.board.pits
                    .map { it.seeds },
            )
            assertEquals(ready.bottom.score, resumed.state.value.bottom.score)
            assertEquals(2, resumed.state.value.level)

            assertTrue(resumed.state.value.canUndo)
            resumed.onEvent(MatchEvent.UndoClicked)
            assertEquals(
                record.moves.size - 2,
                world.repo.progress.value.current[GameId.AWALE]
                    ?.moves
                    ?.size,
            )
            assertTrue("tap" in world.feedback.calls)
        }

    @Test
    fun `reprendre sans partie enregistree lance une partie neuve`() =
        presenterTest { scope ->
            val world = World()
            val p = awale(world, GameLaunch.Resume(GameId.AWALE))
            p.start(scope)
            assertEquals(MatchMode.AI, p.state.value.mode)
            assertEquals(
                List(12) { 4 },
                p.state.value.board.pits
                    .map { it.seeds },
            )
        }

    @Test
    fun `dames a deux - les deux cotes jouent - un toucher sans effet est signale`() =
        presenterTest { scope ->
            val world = World()
            val p = dames(world, GameLaunch.Duo(GameId.DAMES))
            p.start(scope)
            assertEquals(PlayerKind.FIRST, p.state.value.bottom.kind)
            assertEquals(PlayerKind.SECOND, p.state.value.top.kind)
            assertFalse(p.state.value.canUndo)
            p.onEvent(MatchEvent.CellTapped(0))
            assertEquals(1, p.state.value.refusals)
            p.onEvent(MatchEvent.CellTapped(40))
            assertTrue(
                p.state.value.board.cells[40]
                    .selected,
            )
            assertTrue("pick" in world.feedback.calls)
            p.onEvent(MatchEvent.CellTapped(0))
            assertFalse(
                p.state.value.board.cells[40]
                    .selected,
            )

            val end = p.playDamesToEnd()
            val result = assertNotNull(end.result)
            assertEquals(result.winnerSeat != null, result.verdict == MatchVerdict.WIN)
            assertEquals(
                1,
                world.repo.progress.value
                    .tally(GameId.DAMES, MatchMode.DUO)
                    .draws,
            )
            assertNull(result.nextLevel)
        }

    @Test
    fun `dames contre le telephone - partie complete`() =
        presenterTest { scope ->
            val world = World(Progress(learned = setOf(GameId.DAMES)), seed = 9)
            val p = dames(world, GameLaunch.Ai(GameId.DAMES, 3))
            p.start(scope)
            val end = p.playDamesToEnd()
            assertNotNull(end.result)
            assertEquals(
                1,
                world.repo.progress.value
                    .tally(GameId.DAMES, MatchMode.AI, 3)
                    .total,
            )
        }

    @Test
    fun `pause - regles - recommencer - quitter en gardant la partie`() =
        presenterTest { scope ->
            val world = World(Progress(learned = setOf(GameId.AWALE)))
            world.navigator.open(Route.Game(GameLaunch.Ai(GameId.AWALE, 1)))
            val p = awale(world, GameLaunch.Ai(GameId.AWALE, 1))
            p.start(scope)
            val s = p.state.await { it.playable() != null }
            p.onEvent(MatchEvent.MenuClicked)
            assertTrue(p.state.value.isPaused)
            p.onEvent(MatchEvent.CellTapped(s.playable()!!))
            assertEquals(0, p.state.value.board.serial, "le plateau ne répond pas pendant la pause")
            p.onEvent(MatchEvent.RulesClicked)
            assertEquals(Route.Rules(GameId.AWALE), world.navigator.current)
            world.navigator.back()
            p.onEvent(MatchEvent.ResumeClicked)
            assertFalse(p.state.value.isPaused)
            p.onEvent(MatchEvent.MenuClicked)
            p.onEvent(MatchEvent.MenuClicked)
            assertFalse(p.state.value.isPaused)

            p.onEvent(MatchEvent.CellTapped(s.playable()!!))
            p.state.await { it.playable() != null }
            p.onEvent(MatchEvent.QuitClicked)
            assertEquals(Route.Home, world.navigator.current)
            assertNotNull(world.repo.progress.value.current[GameId.AWALE], "quitter garde la partie")

            world.navigator.open(Route.Game(GameLaunch.Resume(GameId.AWALE)))
            p.onEvent(MatchEvent.RestartClicked)
            assertEquals(Route.Game(GameLaunch.Ai(GameId.AWALE, 1)), world.navigator.current)
            assertNull(world.repo.progress.value.current[GameId.AWALE])
            p.onEvent(MatchEvent.HomeClicked)
            assertEquals(Route.Home, world.navigator.current)
        }

    @Test
    fun `fin de partie - rejouer et niveau suivant`() =
        presenterTest { scope ->
            // Sud à 24 : n'importe quelle prise gagne. Partie reprise d'une position presque finie.
            val world = World(Progress(learned = setOf(GameId.AWALE)), seed = 2)
            world.navigator.open(Route.Game(GameLaunch.Ai(GameId.AWALE, 1)))
            val p = awale(world, GameLaunch.Ai(GameId.AWALE, 1))
            p.start(scope)
            val end = p.playToEnd()
            p.onEvent(MatchEvent.MenuClicked)
            assertFalse(p.state.value.isPaused, "pas de pause sur l'écran de fin")
            p.onEvent(MatchEvent.ReplayClicked)
            assertEquals(Route.Game(GameLaunch.Ai(GameId.AWALE, 1)), world.navigator.current)
            p.onEvent(MatchEvent.NextLevelClicked)
            val expected = end.result?.nextLevel ?: 1
            assertEquals(Route.Game(GameLaunch.Ai(GameId.AWALE, expected)), world.navigator.current)
        }

    @Test
    fun `en ligne - deux telephones dans le meme salon jouent une partie complete`() =
        presenterTest { scope ->
            val net = FakeOnlineRepository()
            val hostWorld = World(online = net)
            val guestWorld = World(online = net)
            net.create(GameId.AWALE, "Kevin", starter = 1)
            val host = awale(hostWorld, GameLaunch.Online(GameId.AWALE, "ABCDEF", seat = 0))
            host.start(scope)
            val waiting = host.state.await { it.online?.connected == true && it.bottom.name == "Kevin" }
            assertEquals(MatchStatus.WAITING_GUEST, waiting.status)
            assertEquals("ABCDEF", waiting.online?.code)
            assertNull(waiting.top.name)
            assertNull(waiting.playable(), "on n'attaque pas sans adversaire")
            assertFalse(waiting.canHint)

            net.join("ABCDEF", "Awa")
            val guest = awale(guestWorld, GameLaunch.Online(GameId.AWALE, "ABCDEF", seat = 1))
            guest.start(scope)
            // L'invitée commence (premier = siège 1) et se voit en bas.
            val g = guest.state.await { it.status == MatchStatus.YOUR_TURN }
            assertEquals(PlayerKind.YOU, g.bottom.kind)
            assertEquals("Awa", g.bottom.name)
            assertEquals("Kevin", g.top.name)
            assertEquals(1, g.board.perspective)
            assertEquals(MatchStatus.THEIR_TURN, host.state.await { it.top.name == "Awa" }.status)

            while (host.state.value.result == null || guest.state.value.result == null) {
                for (p in listOf(guest, host)) {
                    val pit = p.state.value.playable()
                    if (pit != null) p.onEvent(MatchEvent.CellTapped(pit))
                }
                kotlinx.coroutines.delay(5)
            }
            val h = assertNotNull(host.state.value.result)
            val gr = assertNotNull(guest.state.value.result)
            assertEquals(h.winnerSeat, gr.winnerSeat)
            assertEquals(h.bottomScore, gr.topScore)
            if (h.winnerSeat != null) assertTrue(h.verdict != gr.verdict)
            assertEquals(
                1,
                hostWorld.repo.progress.value
                    .tally(GameId.AWALE, MatchMode.ONLINE)
                    .total,
            )
            assertNull(hostWorld.repo.progress.value.current[GameId.AWALE], "une partie en ligne ne se garde pas en local")
            host.onEvent(MatchEvent.ReplayClicked)
            assertEquals(Route.Lobby(GameId.AWALE), hostWorld.navigator.current)
        }

    @Test
    fun `en ligne - l'ami publie ses coups directement dans le salon - la partie va au bilan quel que soit le premier`() =
        presenterTest { scope ->
            for (starter in 0..1) {
                val net = FakeOnlineRepository()
                val world = World(online = net)
                net.create(GameId.AWALE, "Kevin", starter = starter)
                val host = awale(world, GameLaunch.Online(GameId.AWALE, "ABCDEF", seat = 0))
                host.start(scope)
                net.join("ABCDEF", "Awa")
                var idle = 0
                while (host.state.value.result == null) {
                    val pit = host.state.value.playable()
                    val room = net.rooms.getValue("ABCDEF")
                    val match =
                        assertNotNull(
                            dev.kevin.palabre.domain.match.MatchController
                                .replay(AwaleGame, room.record()),
                        )
                    val moved =
                        when {
                            pit != null -> true.also { host.onEvent(MatchEvent.CellTapped(pit)) }
                            match.end == null && match.turn == 1 ->
                                true.also { net.sendMove("ABCDEF", room.moves.size, AwaleGame.notation(match.legal.first())) }
                            else -> false
                        }
                    idle = if (moved) 0 else idle + 1
                    assertTrue(idle < 400, "bloquée (premier = $starter) après ${room.moves.size} coups, fin = ${match.end}")
                    kotlinx.coroutines.delay(3)
                }
            }
        }

    @Test
    fun `en ligne - quitter une partie engagee demande confirmation et donne la victoire a l'autre`() =
        presenterTest { scope ->
            val net = FakeOnlineRepository()
            val hostWorld = World(online = net)
            val guestWorld = World(online = net)
            net.create(GameId.DAMES, "Kevin", starter = 0)
            net.join("ABCDEF", "Awa")
            val host = dames(hostWorld, GameLaunch.Online(GameId.DAMES, "ABCDEF", 0))
            val guest = dames(guestWorld, GameLaunch.Online(GameId.DAMES, "ABCDEF", 1))
            host.start(scope)
            guest.start(scope)
            host.state.await { it.status == MatchStatus.YOUR_TURN }
            guest.state.await { it.status == MatchStatus.THEIR_TURN }

            guest.onEvent(MatchEvent.QuitClicked)
            assertTrue(guest.state.value.isConfirmingQuit)
            guest.onEvent(MatchEvent.QuitDismissed)
            assertFalse(guest.state.value.isConfirmingQuit)
            guest.onEvent(MatchEvent.QuitClicked)
            guest.onEvent(MatchEvent.QuitConfirmed)
            assertEquals(Route.Home, guestWorld.navigator.current)

            val won = host.state.await { it.result != null }
            assertEquals(MatchVerdict.WIN, won.result?.verdict)
            assertEquals(MatchPresenter.REASON_RESIGN, won.result?.reason)
            assertEquals(
                1,
                hostWorld.repo.progress.value
                    .tally(GameId.DAMES, MatchMode.ONLINE)
                    .wins,
            )
        }

    @Test
    fun `en ligne - reseau coupe puis revenu - le coup finit par partir`() =
        presenterTest { scope ->
            val net = FakeOnlineRepository()
            val world = World(online = net)
            net.create(GameId.AWALE, "Kevin", starter = 0)
            net.join("ABCDEF", "Awa")
            val host = awale(world, GameLaunch.Online(GameId.AWALE, "ABCDEF", 0))
            host.start(scope)
            val s = host.state.await { it.playable() != null }
            net.offline = true
            host.onEvent(MatchEvent.CellTapped(s.playable()!!))
            host.state.await { it.online?.connected == false }
            assertTrue(
                net.rooms
                    .getValue("ABCDEF")
                    .moves
                    .isEmpty(),
            )
            net.offline = false
            host.state.await { it.online?.connected == true }
            kotlinx.coroutines.withTimeout(10_000) {
                while (net.rooms
                        .getValue("ABCDEF")
                        .moves
                        .isEmpty()
                ) {
                    kotlinx.coroutines.delay(20)
                }
            }
            assertEquals(
                1,
                net.rooms
                    .getValue("ABCDEF")
                    .moves.size,
            )
        }

    @Test
    fun `en ligne - un salon incoherent est signale - un coup refuse realigne sur le salon`() =
        presenterTest { scope ->
            val net = FakeOnlineRepository()
            net.create(GameId.AWALE, "Kevin", starter = 0)
            net.join("ABCDEF", "Awa")
            val world = World(online = net)
            val host = awale(world, GameLaunch.Online(GameId.AWALE, "ABCDEF", 0))
            host.start(scope)
            val s = host.state.await { it.playable() != null }
            // Pendant que l'hôte réfléchit, le salon reçoit un autre premier coup (double connexion).
            net.rooms["ABCDEF"] = net.rooms.getValue("ABCDEF").copy(moves = listOf("5"))
            val other = (0..4).first { it != 5 }
            host.onEvent(MatchEvent.CellTapped(if (s.playable() == 5) other else s.playable()!!))
            val aligned = host.state.await { it.board.pits[5].seeds == 0 && it.status == MatchStatus.THEIR_TURN }
            assertEquals(false, aligned.online?.broken)

            net.rooms["ABCDEF"] = net.rooms.getValue("ABCDEF").copy(moves = listOf("5", "triche"))
            val broken = host.state.await { it.online?.broken == true }
            assertNull(broken.playable())
            host.onEvent(MatchEvent.QuitClicked)
            assertEquals(Route.Home, world.navigator.current)
        }

    @Test
    fun `une partie enregistree abimee ne bloque pas - on repart d'une partie neuve`() =
        presenterTest { scope ->
            val bad = MatchRecord(GameId.AWALE, MatchMode.AI, 2, 0, listOf("9"))
            val world = World(Progress(current = mapOf(GameId.AWALE to bad)))
            val p = awale(world, GameLaunch.Resume(GameId.AWALE))
            p.start(scope)
            assertEquals(
                List(12) { 4 },
                p.state.value.board.pits
                    .map { it.seeds },
            )
        }
}
