package dev.kevin.palabre.presentation

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.model.Streak
import dev.kevin.palabre.domain.model.Tally
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.usecase.ClearCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.CreateRoomUseCase
import dev.kevin.palabre.domain.usecase.IsOnlineAvailableUseCase
import dev.kevin.palabre.domain.usecase.JoinRoomUseCase
import dev.kevin.palabre.domain.usecase.ResetProgressUseCase
import dev.kevin.palabre.domain.usecase.SetPlayerNameUseCase
import dev.kevin.palabre.domain.usecase.UpdateSettingsUseCase
import dev.kevin.palabre.presentation.home.HomeEvent
import dev.kevin.palabre.presentation.home.HomePresenter
import dev.kevin.palabre.presentation.navigation.AppNavigator
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.navigation.Route
import dev.kevin.palabre.presentation.online.LobbyEvent
import dev.kevin.palabre.presentation.online.LobbyPhase
import dev.kevin.palabre.presentation.online.LobbyPresenter
import dev.kevin.palabre.presentation.settings.SettingsEvent
import dev.kevin.palabre.presentation.settings.SettingsPresenter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MenuPresentersTest {
    private fun home(world: World) =
        HomePresenter(
            world.observe,
            ClearCurrentMatchUseCase(world.repo),
            IsOnlineAvailableUseCase(world.online),
            world.navigator,
            world.clock,
        )

    private fun lobby(
        world: World,
        game: GameId = GameId.AWALE,
    ) = LobbyPresenter(
        game,
        world.observe,
        SetPlayerNameUseCase(world.repo),
        CreateRoomUseCase(world.online),
        JoinRoomUseCase(world.online),
        IsOnlineAvailableUseCase(world.online),
        world.navigator,
    )

    @Test
    fun `navigation - pile d'ecrans`() {
        val nav = AppNavigator()
        assertEquals(Route.Home, nav.current)
        assertFalse(nav.canGoBack)
        assertFalse(nav.back())
        nav.open(Route.Settings)
        nav.open(Route.Rules(GameId.DAMES))
        assertFalse(nav.lastWasPop)
        assertTrue(nav.back())
        assertTrue(nav.lastWasPop)
        assertEquals(Route.Settings, nav.current)
        nav.replace(Route.Lobby(GameId.AWALE))
        assertEquals(2, nav.entries.value.size)
        nav.home(Route.Game(GameLaunch.Duo(GameId.AWALE)))
        assertEquals(listOf(Route.Home, Route.Game(GameLaunch.Duo(GameId.AWALE))), nav.entries.value.map { it.route })
        assertEquals(
            nav.entries.value.size,
            nav.entries.value
                .map { it.id }
                .toSet()
                .size,
        )
        nav.home()
        assertEquals(Route.Home, nav.current)
    }

    @Test
    fun `accueil - un bouton lance la partie au premier niveau pas encore battu`() =
        presenterTest { scope ->
            val world = World(Progress(stats = mapOf("dames.ia.1" to Tally(wins = 2)), streak = Streak(99, 3, 5), lastGame = GameId.DAMES))
            val p = home(world)
            p.start(scope)
            val s = p.state.value
            assertEquals(GameId.DAMES, s.selected)
            assertEquals(2, s.level)
            assertEquals(3, s.streakDays)
            assertFalse(s.canResume)
            assertTrue(s.isOnlineAvailable)
            assertEquals(listOf(0, 2), s.games.map { it.wins })
            p.onEvent(HomeEvent.PlayClicked)
            assertEquals(Route.Game(GameLaunch.Ai(GameId.DAMES, 2)), world.navigator.current)
            world.navigator.back()

            p.onEvent(HomeEvent.GameSelected(GameId.AWALE))
            assertEquals(1, p.state.value.level)
            p.onEvent(HomeEvent.LevelSelected(4))
            p.onEvent(HomeEvent.LevelSelected(9))
            assertEquals(4, p.state.value.level)
            p.onEvent(HomeEvent.PlayClicked)
            assertEquals(Route.Game(GameLaunch.Ai(GameId.AWALE, 4)), world.navigator.current)
            world.navigator.back()
            p.onEvent(HomeEvent.RulesClicked)
            assertEquals(Route.Rules(GameId.AWALE), world.navigator.current)
            world.navigator.back()
            p.onEvent(HomeEvent.SettingsClicked)
            assertEquals(Route.Settings, world.navigator.current)
            world.navigator.back()
            p.onEvent(HomeEvent.OnlineClicked)
            assertEquals(Route.Lobby(GameId.AWALE), world.navigator.current)
            world.navigator.back()
            p.onEvent(HomeEvent.DuoClicked)
            assertEquals(Route.Game(GameLaunch.Duo(GameId.AWALE)), world.navigator.current)
            // La série s'éteint si l'on a sauté un jour.
            world.today = 102
            world.repo.update { it.copy(playerName = "x") }
            p.state.await { it.streakDays == 0 }
        }

    @Test
    fun `accueil - une partie en cours se reprend - et n'est jamais ecrasee sans demander`() =
        presenterTest { scope ->
            val saved = MatchRecord(GameId.AWALE, MatchMode.AI, 3, 0, listOf("2"))
            val world = World(Progress(current = mapOf(GameId.AWALE to saved)))
            val p = home(world)
            p.start(scope)
            assertTrue(p.state.value.canResume)
            assertTrue(
                p.state.value.games
                    .first()
                    .hasSavedMatch,
            )
            p.onEvent(HomeEvent.PlayClicked)
            assertEquals(Route.Game(GameLaunch.Resume(GameId.AWALE)), world.navigator.current)
            world.navigator.back()

            p.onEvent(HomeEvent.DuoClicked)
            assertTrue(p.state.value.isConfirmingReplace)
            assertEquals(Route.Home, world.navigator.current)
            p.onEvent(HomeEvent.ReplaceDismissed)
            assertFalse(p.state.value.isConfirmingReplace)
            assertEquals(saved, world.repo.progress.value.current[GameId.AWALE])

            p.onEvent(HomeEvent.NewGameClicked)
            p.onEvent(HomeEvent.ReplaceConfirmed)
            assertEquals(Route.Game(GameLaunch.Ai(GameId.AWALE, 1)), world.navigator.current)
            assertNull(world.repo.progress.value.current[GameId.AWALE])
            p.state.await { !it.canResume }
            p.onEvent(HomeEvent.ReplaceConfirmed)
            assertEquals(
                4,
                HomePresenter.suggestedLevel(Progress(stats = (1..4).associate { "awale.ia.$it" to Tally(wins = 1) }), GameId.AWALE),
            )
        }

    @Test
    fun `salon - ouvrir avec son prenom mene a la partie comme hote`() =
        presenterTest { scope ->
            val world = World()
            world.navigator.open(Route.Lobby(GameId.AWALE))
            val p = lobby(world)
            p.start(scope)
            assertFalse(p.state.value.canCreate, "il faut un prénom")
            p.onEvent(LobbyEvent.CreateClicked)
            assertEquals(LobbyPhase.CHOOSING, p.state.value.phase)
            p.onEvent(LobbyEvent.NameChanged("  Kevin  "))
            assertTrue(p.state.value.canCreate)
            assertFalse(p.state.value.canJoin)
            p.onEvent(LobbyEvent.CreateClicked)
            p.state.await { it.code != null }
            assertEquals("Kevin", world.repo.progress.value.playerName)
            assertEquals(Route.Game(GameLaunch.Online(GameId.AWALE, "ABCDEF", 0)), world.navigator.current)
            assertEquals(
                "Kevin",
                world.online.rooms
                    .getValue("ABCDEF")
                    .host,
            )
        }

    @Test
    fun `salon - rejoindre avec un code - le jeu est celui du salon`() =
        presenterTest { scope ->
            val world = World(Progress(playerName = "Awa"))
            world.online.create(GameId.DAMES, "Kevin", 0)
            world.navigator.open(Route.Lobby(GameId.AWALE))
            val p = lobby(world)
            p.start(scope)
            assertEquals("Awa", p.state.value.name)
            p.onEvent(LobbyEvent.CodeChanged("abc-de0f!"))
            assertEquals("ABCDEF", p.state.value.codeInput)
            assertTrue(p.state.value.canJoin)
            p.onEvent(LobbyEvent.JoinClicked)
            world.navigator.entries.await { it.last().route is Route.Game }
            assertEquals(Route.Game(GameLaunch.Online(GameId.DAMES, "ABCDEF", 1)), world.navigator.current)
            assertEquals(
                "Awa",
                world.online.rooms
                    .getValue("ABCDEF")
                    .guest,
            )
        }

    @Test
    fun `salon - erreurs dites clairement - retour`() =
        presenterTest { scope ->
            val world = World(Progress(playerName = "Awa"))
            world.navigator.open(Route.Lobby(GameId.AWALE))
            val p = lobby(world)
            p.start(scope)
            p.onEvent(LobbyEvent.CodeChanged("ZZZZZZ"))
            p.onEvent(LobbyEvent.JoinClicked)
            assertEquals(OnlineError.NOT_FOUND, p.state.await { it.error != null }.error)
            assertEquals(LobbyPhase.CHOOSING, p.state.value.phase)
            p.onEvent(LobbyEvent.CodeChanged("ZZZZZY"))
            assertNull(p.state.value.error, "l'erreur s'efface dès qu'on corrige")
            world.online.offline = true
            p.onEvent(LobbyEvent.CreateClicked)
            assertEquals(OnlineError.NETWORK, p.state.await { it.error != null }.error)
            p.onEvent(LobbyEvent.BackClicked)
            assertEquals(Route.Home, world.navigator.current)

            val closed = World(online = FakeOnlineRepository().apply { configured = false })
            val q = lobby(closed)
            assertFalse(q.state.value.isAvailable)
            q.onEvent(LobbyEvent.NameChanged("Kevin"))
            assertFalse(q.state.value.canCreate)
        }

    @Test
    fun `reglages - volumes en pour cent - vibrations - remise a zero confirmee`() {
        val world = World(Progress(settings = GameSettings(music = 0.4, sfx = 0.8, haptics = true)))
        world.navigator.open(Route.Settings)
        val p =
            SettingsPresenter(
                world.observe,
                UpdateSettingsUseCase(world.repo),
                ResetProgressUseCase(world.repo),
                world.navigator,
                world.feedback,
                world.config,
            )
        assertEquals(40, p.state.value.musicPercent)
        assertEquals(80, p.state.value.sfxPercent)
        assertEquals("test", p.state.value.version)
        p.onEvent(SettingsEvent.MusicChanged(0))
        p.onEvent(SettingsEvent.SfxChanged(150))
        p.onEvent(SettingsEvent.HapticsToggled(false))
        assertEquals(GameSettings(0.0, 1.0, false), world.repo.progress.value.settings)
        assertEquals(100, p.state.value.sfxPercent)
        assertFalse(p.state.value.isHapticsOn)
        assertEquals(listOf("tap", "tap"), world.feedback.calls)
        p.onEvent(SettingsEvent.ResetClicked)
        assertTrue(p.state.value.isConfirmingReset)
        p.onEvent(SettingsEvent.ResetDismissed)
        assertFalse(p.state.value.isConfirmingReset)
        assertEquals(0, world.repo.resets)
        p.onEvent(SettingsEvent.ResetClicked)
        p.onEvent(SettingsEvent.ResetConfirmed)
        assertEquals(1, world.repo.resets)
        assertEquals(40, p.state.value.musicPercent)
        assertFalse(p.state.value.isConfirmingReset)
        p.onEvent(SettingsEvent.BackClicked)
        assertEquals(Route.Home, world.navigator.current)
    }
}
